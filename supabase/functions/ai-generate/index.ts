import "jsr:@supabase/functions-js/edge-runtime.d.ts";

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Content-Type": "application/json",
};

function json(status: number, body: Record<string, unknown>) {
  return new Response(JSON.stringify(body), { status, headers: cors });
}
function decodePayload(token: string): Record<string, unknown> | null {
  try {
    const part = token.split(".")[1];
    if (!part) return null;
    const normalized = part.replace(/-/g, "+").replace(/_/g, "/");
    return JSON.parse(atob(normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=")));
  } catch { return null; }
}
async function rest(url: string, key: string, path: string, init: RequestInit = {}) {
  return await fetch(url + path, {
    ...init,
    headers: {
      apikey: key,
      Authorization: `Bearer ${key}`,
      ...(init.headers ?? {}),
    },
  });
}
function safeFalUrl(value: unknown): string {
  if (typeof value !== "string") return "";
  try {
    const u = new URL(value);
    return u.protocol === "https:" && u.hostname === "queue.fal.run" ? value : "";
  } catch { return ""; }
}
Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return json(405, { error: "method_not_allowed" });

  const auth = req.headers.get("Authorization") ?? "";
  const token = auth.startsWith("Bearer ") ? auth.slice(7) : "";
  const claims = token ? decodePayload(token) : null;
  const uid = typeof claims?.sub === "string" ? claims.sub : "";
  if (!uid || claims?.role !== "authenticated") {
    return json(401, { error: "unauthorized", message: "Valid Firebase sign-in token with Supabase role claim is required." });
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  const falKey = Deno.env.get("FAL_KEY");
  if (!supabaseUrl || !serviceKey) return json(503, { error: "backend_not_configured" });
  if (!falKey) return json(503, { error: "provider_not_configured", message: "Add FAL_KEY in Supabase Edge Function secrets to enable AI generation." });

  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return json(400, { error: "invalid_json" }); }

  const action = typeof body.action === "string" ? body.action : "submit";
  if (action === "status") {
    const id = typeof body.id === "string" ? body.id : "";
    if (!/^[0-9a-f-]{36}$/i.test(id)) return json(400, { error: "invalid_generation_id" });
    const find = await rest(supabaseUrl, serviceKey,
      `/rest/v1/firebase_generations?id=eq.${id}&user_uid=eq.${encodeURIComponent(uid)}&select=*`);
    if (!find.ok) return json(502, { error: "generation_lookup_failed" });
    const rows = await find.json();
    const row = Array.isArray(rows) ? rows[0] : null;
    if (!row) return json(404, { error: "generation_not_found" });
    if (row.status === "completed" && row.result_storage_path) {
      const signed = await rest(supabaseUrl, serviceKey,
        `/storage/v1/object/sign/user-media/${row.result_storage_path.split("/").map(encodeURIComponent).join("/")}`,
        { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ expiresIn: 86400 }) });
      const signedData = signed.ok ? await signed.json() : {};
      const signedPath = typeof signedData.signedURL === "string" ? signedData.signedURL : "";
      return json(200, { id, status: "completed", generated: true,
        result_url: signedPath.startsWith("http") ? signedPath : signedPath ? supabaseUrl + "/storage/v1" + signedPath : null });
    }
    if (row.status === "failed") return json(200, { id, status: "failed", generated: false, message: row.error_message ?? "Generation failed" });

    const statusUrl = safeFalUrl(row.provider_status_url);
    const responseUrl = safeFalUrl(row.provider_response_url);
    if (!statusUrl || !responseUrl) return json(409, { error: "provider_request_missing" });
    const poll = await fetch(statusUrl, { headers: { Authorization: `Key ${falKey}` } });
    if (!poll.ok) return json(502, { error: "provider_status_failed", detail: (await poll.text()).slice(0, 200) });
    const state = await poll.json();
    if (state.status !== "COMPLETED") {
      const next = state.status === "IN_PROGRESS" ? "processing" : "queued";
      await rest(supabaseUrl, serviceKey,
        `/rest/v1/firebase_generations?id=eq.${id}&user_uid=eq.${encodeURIComponent(uid)}`,
        { method: "PATCH", headers: { "Content-Type": "application/json", Prefer: "return=minimal" }, body: JSON.stringify({ status: next }) });
      return json(200, { id, status: next, generated: false, queue_position: state.queue_position ?? null });
    }
    if (state.error) {
      await rest(supabaseUrl, serviceKey,
        `/rest/v1/firebase_generations?id=eq.${id}&user_uid=eq.${encodeURIComponent(uid)}`,
        { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ status: "failed", error_message: String(state.error).slice(0, 500) }) });
      return json(200, { id, status: "failed", generated: false, message: String(state.error).slice(0, 300) });
    }

    const result = await fetch(responseUrl, { headers: { Authorization: `Key ${falKey}` } });
    if (!result.ok) return json(502, { error: "provider_result_failed", detail: (await result.text()).slice(0, 200) });
    const data = await result.json();
    const file = row.generation_type === "AI Video" ? data.video :
      row.generation_type === "AI Photo" ? (Array.isArray(data.images) ? data.images[0] : null) : data.audio;
    const mediaUrl = typeof file?.url === "string" ? file.url : "";
    if (!mediaUrl || !mediaUrl.startsWith("https://")) return json(502, { error: "provider_output_missing" });
    const media = await fetch(mediaUrl);
    if (!media.ok) return json(502, { error: "provider_media_download_failed" });
    const bytes = await media.arrayBuffer();
    if (bytes.byteLength > 100 * 1024 * 1024) return json(413, { error: "generated_media_too_large" });
    const mime = media.headers.get("content-type") ?? (row.generation_type === "AI Video" ? "video/mp4" : row.generation_type === "AI Photo" ? "image/jpeg" : "audio/mpeg");
    const ext = mime.includes("video") ? "mp4" : mime.includes("png") ? "png" : mime.includes("wav") ? "wav" : mime.includes("jpeg") ? "jpg" : "mp3";
    const objectPath = `${uid}/generated/${id}.${ext}`;
    const upload = await rest(supabaseUrl, serviceKey,
      `/storage/v1/object/user-media/${objectPath.split("/").map(encodeURIComponent).join("/")}`,
      { method: "POST", headers: { "Content-Type": mime, "x-upsert": "true" }, body: bytes });
    if (!upload.ok) return json(502, { error: "private_storage_upload_failed", detail: (await upload.text()).slice(0, 200) });
    await rest(supabaseUrl, serviceKey,
      `/rest/v1/firebase_generations?id=eq.${id}&user_uid=eq.${encodeURIComponent(uid)}`,
      { method: "PATCH", headers: { "Content-Type": "application/json", Prefer: "return=minimal" },
        body: JSON.stringify({ status: "completed", result_storage_path: objectPath, result_url: objectPath, error_message: null }) });
    const signed = await rest(supabaseUrl, serviceKey,
      `/storage/v1/object/sign/user-media/${objectPath.split("/").map(encodeURIComponent).join("/")}`,
      { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ expiresIn: 86400 }) });
    const signedData = signed.ok ? await signed.json() : {};
    const signedPath = typeof signedData.signedURL === "string" ? signedData.signedURL : "";
    return json(200, { id, status: "completed", generated: true,
      result_url: signedPath.startsWith("http") ? signedPath : signedPath ? supabaseUrl + "/storage/v1" + signedPath : null });
  }

  const allowedTypes = ["AI Video", "AI Photo", "AI Voice"];
  const type = typeof body.type === "string" ? body.type : "";
  const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
  const quality = typeof body.quality === "string" ? body.quality : "1080p";
  const language = typeof body.language === "string" ? body.language : "Hindi";
  const duration = Number.isFinite(Number(body.duration_seconds)) ? Number(body.duration_seconds) : (type === "AI Video" ? 5 : null);
  if (!allowedTypes.includes(type)) return json(400, { error: "invalid_generation_type" });
  if (!prompt || prompt.length > 3000) return json(400, { error: "prompt_must_be_1_to_3000_characters" });
  if (!["720p", "1080p", "4K"].includes(quality)) return json(400, { error: "invalid_quality" });
  if (!["Hindi", "Hinglish", "English", "Bhojpuri", "Urdu"].includes(language)) return json(400, { error: "invalid_language" });
  if (type === "AI Video" && quality === "4K") return json(400, { error: "selected_video_model_supports_up_to_1080p", message: "This video model currently supports up to 1080p. 4K video is not enabled." });
  if (type === "AI Video" && (duration < 2 || duration > 10)) return json(400, { error: "video_duration_must_be_2_to_10_seconds" });
  if (type === "AI Voice" && prompt.length > 2500) return json(400, { error: "voice_text_limit_2500_characters" });

  const imageModel = Deno.env.get("FAL_IMAGE_MODEL") ?? "fal-ai/flux/schnell";
  const videoModel = Deno.env.get("FAL_VIDEO_MODEL") ?? "minimax/h3-max-turbo/text-to-video";
  const voiceModel = Deno.env.get("FAL_VOICE_MODEL") ?? "fal-ai/elevenlabs/tts/turbo-v2.5";
  const model = type === "AI Video" ? videoModel : type === "AI Photo" ? imageModel : voiceModel;
  const input = type === "AI Video" ? {
    prompt, duration, resolution: quality === "720p" ? "768P" : quality === "1080p" ? "1080P" : "1080P",
    prompt_expansion_mode: "balanced", enable_safety_checker: true,
    aspect_ratio: "16:9",
  } : type === "AI Photo" ? {
    prompt, image_size: quality === "720p" ? { width: 1280, height: 720 } :
      quality === "1080p" ? { width: 1920, height: 1080 } : { width: 3840, height: 2160 },
    num_images: 1, enable_safety_checker: true, output_format: "jpeg",
  } : {
    text: prompt, voice: Deno.env.get("FAL_TTS_VOICE") ?? "Rachel",
    enable_safety_checker: true, stability: 0.5, similarity_boost: 0.75,
  };

  const segments = model.split("/");
  if (segments.length < 2 || segments.some((s) => !/^[a-zA-Z0-9._-]+$/.test(s))) return json(500, { error: "invalid_provider_model_config" });
  const queueUrl = `https://queue.fal.run/${model}`;
  const provider = await fetch(queueUrl, {
    method: "POST",
    headers: { Authorization: `Key ${falKey}`, "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
  if (!provider.ok) return json(502, { error: "provider_submit_failed", detail: (await provider.text()).slice(0, 300) });
  const queued = await provider.json();
  if (typeof queued.request_id !== "string" || !safeFalUrl(queued.status_url) || !safeFalUrl(queued.response_url)) {
    return json(502, { error: "provider_queue_response_invalid" });
  }

  const inserted = await rest(supabaseUrl, serviceKey, "/rest/v1/firebase_generations", {
    method: "POST",
    headers: { "Content-Type": "application/json", Prefer: "return=representation" },
    body: JSON.stringify({
      user_uid: uid, generation_type: type, prompt, quality, language,
      duration_seconds: duration, status: "queued", provider: "fal",
      provider_model: model, provider_request_id: queued.request_id,
      provider_status_url: queued.status_url, provider_response_url: queued.response_url,
      error_message: null,
    }),
  });
  if (!inserted.ok) return json(502, { error: "generation_record_save_failed", detail: (await inserted.text()).slice(0, 200) });
  const rows = await inserted.json();
  const row = Array.isArray(rows) ? rows[0] : null;
  return json(202, { id: row?.id ?? null, status: "queued", generated: false,
    provider: "fal", model, request_id: queued.request_id, message: "AI generation queued. Use Check Status to retrieve the completed file." });
});