import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createRemoteJWKSet, jwtVerify } from "npm:jose@5.9.6";

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Content-Type": "application/json",
};
const FIREBASE_PROJECT_ID = "billa-3e016";
const FIREBASE_ISSUER = `https://securetoken.google.com/${FIREBASE_PROJECT_ID}`;
const firebaseJwks = createRemoteJWKSet(
  new URL("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com"),
);

function cleanScreenplayText(value: string): string {
  const fence = String.fromCharCode(96).repeat(3);
  return value
    .replace(new RegExp(fence + "[\\s\\S]*?" + fence, "g"), "")
    .replace(/<\/?(?:html|body|script|style|div|p|pre|code)[^>]*>/gi, "")
    .split("\n")
    .filter((line) => {
      const t = line.trim();
      if (!t) return true;
      if (/^(import|export|package|class\s+\w+|fun\s+\w+|function\s+\w+|const\s+\w+|let\s+\w+|var\s+\w+|return\s+|public\s+|private\s+|SELECT\s+|CREATE\s+TABLE|<\?php|#!\/)/i.test(t)) return false;
      if (/^(\{|\}| \};|\);|=>|<\/?>[a-z])/i.test(t)) return false;
      if (/^[\w$]+\s*[:=]\s*[^।.!?]{0,100}[;,]?$/.test(t) && /[{}();=<>]/.test(t)) return false;
      return true;
    })
    .join("\n")
    .replace(/\n{3,}/g, "\n\n")
    .trim();
}

function json(status: number, body: Record<string, unknown>) {
  return new Response(JSON.stringify(body), { status, headers: cors });
}
function toBase64(bytes: Uint8Array) {
  let binary = "";
  const chunk = 0x8000;
  for (let i = 0; i < bytes.length; i += chunk) {
    binary += String.fromCharCode(...bytes.subarray(i, i + chunk));
  }
  return btoa(binary);
}
async function fetchWithRetry(url: string, init: RequestInit, label: string): Promise<Response> {
  const retryable = new Set([408, 429, 500, 502, 503, 504, 520, 522, 524]);
  let lastError: unknown = null;
  for (let attempt = 0; attempt < 3; attempt++) {
    try {
      const response = await fetch(url, init);
      if (!retryable.has(response.status) || attempt === 2) return response;
      const retryAfter = Number(response.headers.get("retry-after") || "0");
      await response.text();
      const delay = retryAfter > 0 ? Math.min(retryAfter * 1000, 5000) : 700 * (attempt + 1);
      await new Promise((resolve) => setTimeout(resolve, delay));
    } catch (error) {
      lastError = error;
      if (attempt === 2) break;
      await new Promise((resolve) => setTimeout(resolve, 700 * (attempt + 1)));
    }
  }
  throw new Error(label + ": " + (lastError instanceof Error ? lastError.message : "upstream network failure after retries"));
}

async function cloudflareRun(account: string, token: string, model: string, input: unknown) {
  const response = await fetch(`https://api.cloudflare.com/client/v4/accounts/${account}/ai/run/${model}`, {
    method: "POST",
    headers: { "Authorization": `Bearer ${token}`, "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
  if (!response.ok) {
    const detail = await response.text();
    throw new Error(`Cloudflare AI request failed (${response.status}): ${detail.slice(0, 700)}`);
  }
  return response;
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return json(405, { error: "method_not_allowed" });

  const auth = req.headers.get("Authorization") ?? "";
  const token = auth.startsWith("Bearer ") ? auth.slice(7) : "";
  if (!token) return json(401, { error: "unauthorized", message: "Firebase sign-in is required." });

  let claims;
  try {
    const verified = await jwtVerify(token, firebaseJwks, {
      issuer: FIREBASE_ISSUER,
      audience: FIREBASE_PROJECT_ID,
      algorithms: ["RS256"],
    });
    claims = verified.payload;
  } catch {
    return json(401, { error: "invalid_firebase_token", message: "Firebase ID token verification failed. Please sign in again." });
  }

  if (typeof claims.sub !== "string" || !claims.sub) {
    return json(403, {
      error: "firebase_uid_missing",
      message: "Verified Firebase account ID is missing. Please sign in again.",
    });
  }

  const account = Deno.env.get("CLOUDFLARE_ACCOUNT_ID") ?? "";
  const cfToken = Deno.env.get("CLOUDFLARE_API_TOKEN") ?? "";
  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return json(400, { error: "invalid_json" }); }

  const agnesKey = Deno.env.get("AGNES_API_KEY") ?? "";

  if (body.action === "status" && typeof body.id === "string" && body.id) {
    if (!agnesKey) return json(503, { status: "failed", error: "agnes_api_key_missing", message: "Add AGNES_API_KEY in Supabase Edge Function Secrets." });
    try {
      const model = "agnes-video-2.5-flash";
      const poll = await fetchWithRetry(`https://apihub.agnes-ai.com/agnesapi?video_id=${encodeURIComponent(body.id)}&model_name=${model}`, {
        headers: { "Authorization": `Bearer ${agnesKey}` },
      });
      const pollText = await poll.text();
      let result: Record<string, unknown> = {};
      try { result = JSON.parse(pollText); } catch { result = { message: pollText.slice(0, 500) }; }
      if (!poll.ok) throw new Error(`Agnes status check failed (${poll.status}): ${JSON.stringify(result).slice(0, 500)}`);
      const providerStatus = typeof result.status === "string" ? result.status.toLowerCase() : "processing";
      const status = providerStatus === "success" ? "completed" : providerStatus;
      const url = typeof result.url === "string" ? result.url : (typeof result.video_url === "string" ? result.video_url : "");
      return json(200, {
        status: status === "success" ? "completed" : status,
        result_url: url,
        message: status === "completed" || status === "success" ? "Free AI video ready." : (result.message || "Agnes video is processing."),
        progress: result.progress ?? null,
      });
    } catch (error) {
      return json(502, { status: "failed", error: "agnes_status_failed", message: error instanceof Error ? error.message : "Agnes status request failed." });
    }
  }

  if (body.type === "AI Video") {
    if (!agnesKey) return json(503, { error: "agnes_api_key_missing", generated: false, message: "Add AGNES_API_KEY in Supabase Edge Function Secrets. Do not put the key in the app." });
    const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
    if (!prompt || prompt.length > 3000) return json(400, { error: "prompt_must_be_1_to_3000_characters" });
    const seconds = Math.min(12, Math.max(4, Number(body.seconds) || 5));
    const aspectRatio = typeof body.aspect_ratio === "string" && ["16:9", "9:16", "1:1", "4:3", "3:4", "21:9"].includes(body.aspect_ratio) ? body.aspect_ratio : "16:9";
    try {
      const created = await fetchWithRetry("https://apihub.agnes-ai.com/v1/videos", {
        method: "POST",
        headers: { "Authorization": `Bearer ${agnesKey}`, "Content-Type": "application/json" },
        body: JSON.stringify({
          model: "agnes-video-2.5-flash",
          prompt,
          mode: "text",
          seconds: String(seconds),
          size: "720P",
          aspect_ratio: aspectRatio,
          n: 1,
        }),
      });
      const createText = await created.text();
      let result: Record<string, unknown> = {};
      try { result = JSON.parse(createText); } catch { result = { message: createText.slice(0, 700) }; }
      if (!created.ok) throw new Error(`Agnes video create failed (${created.status}): ${JSON.stringify(result).slice(0, 700)}`);
      const id = result.video_id || result.id || result.task_id;
      if (!id) throw new Error("Agnes response did not contain a video_id.");
      return json(202, { id: String(id), status: "queued", model: "agnes-video-2.5-flash", quality: "720p", seconds, message: "Free 720p AI video queued. Poll for completion." });
    } catch (error) {
      return json(502, { error: "agnes_video_create_failed", generated: false, message: error instanceof Error ? error.message : "Agnes video request failed." });
    }
  }

  if (body.action === "status") {
    return json(200, {
      status: account && cfToken ? "configured" : "missing_secrets",
      cloudflare_configured: Boolean(account && cfToken),
      capabilities: { script_writer: Boolean(account && cfToken), ai_photo: Boolean(account && cfToken), ai_voice: Boolean(account && cfToken), ai_video: Boolean(agnesKey) },
      generated: false,
      video_provider: agnesKey ? "Agnes AI (720p, 4-12 seconds)" : "not_configured",
      message: agnesKey
        ? "Agnes AI video requests are enabled at 720p for 4-12 seconds. Cloud AI voice uses the paid xAI Grok TTS model when Cloudflare credentials are configured."
        : (account && cfToken
          ? "Script, photo, and paid Grok cloud AI voice are enabled. Add AGNES_API_KEY for cloud AI video."
          : "Add Cloudflare Account ID/API Token for script, photo, and paid Grok cloud AI voice; add AGNES_API_KEY for cloud video."),
    });
  }

  const type = typeof body.type === "string" ? body.type : "";
  const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
  const quality = typeof body.quality === "string" ? body.quality : "1080p";
  const language = typeof body.language === "string" ? body.language : "Hindi";
  if (!["AI Video", "AI Photo", "AI Voice", "Script Writer"].includes(type)) return json(400, { error: "invalid_generation_type" });
  if (!prompt || prompt.length > (type === "AI Voice" ? 15000 : 3000)) return json(400, { error: type === "AI Voice" ? "voice_text_must_be_1_to_15000_characters" : "prompt_must_be_1_to_3000_characters" });
  if (!["720p", "1080p", "4K"].includes(quality)) return json(400, { error: "invalid_quality" });
  if (!["Hindi", "Hinglish", "English", "Bhojpuri", "Urdu"].includes(language)) return json(400, { error: "invalid_language" });
  if (!account || !cfToken) return json(503, { error: "cloudflare_secrets_missing", generated: false, message: "Add Cloudflare credentials to Supabase Edge Function Secrets." });

  try {
    if (type === "AI Photo") {
      // FLUX.1 schnell replaces the retired SDXL endpoint.
      const imageResponse = await cloudflareRun(account, cfToken, "@cf/black-forest-labs/flux-1-schnell", {
        prompt: prompt.slice(0, 2048),
        steps: 8,
      });
      const contentType = imageResponse.headers.get("content-type") || "";
      let imageBase64 = "";
      let mimeType = "image/jpeg";
      if (contentType.includes("application/json")) {
        const payload = await imageResponse.json() as { result?: { image?: string } };
        imageBase64 = typeof payload?.result?.image === "string" ? payload.result.image : "";
        if (!imageBase64) throw new Error("Cloudflare image model returned no image data.");
      } else if (contentType.startsWith("image/")) {
        imageBase64 = toBase64(new Uint8Array(await imageResponse.arrayBuffer()));
        mimeType = contentType.split(";")[0];
      } else {
        const detail = await imageResponse.text();
        throw new Error("Unexpected image response: " + detail.slice(0, 400));
      }
      return json(200, {
        generated: true,
        type: "AI Photo",
        mime_type: mimeType,
        image_base64: imageBase64,
        model: "@cf/black-forest-labs/flux-1-schnell",
      });
    }

    if (type === "Script Writer") {
      const resultResponse = await cloudflareRun(account, cfToken, "@cf/meta/llama-3.1-8b-instruct", {
        messages: [
          { role: "system", content: `You are BILLA BADMAS AI STUDIO's professional screenplay writer. Write in ${language}. Produce ONLY the requested story or screenplay content in clean, readable natural language. NEVER output programming code, source code, HTML, CSS, JavaScript, Kotlin, Python, SQL, API payloads, JSON objects, technical implementation instructions, variable names, or code snippets unless the user explicitly asks for programming code. Do not mix technical code into a story. Follow the user's requested output format exactly. If the user requests ONLY a JSON array, return valid JSON array only, with no markdown fences, introduction, or trailing explanation. Preserve the requested exact number of array items. For episode scripts, make each part production-ready with scene headings, visual directions, character dialogue, voiceover, sound effects, background music cues, transitions, consistent characters, and a cliffhanger. Otherwise write an original, detailed production-ready screenplay with clear headings and dialogue. Never claim to render a video.` },
          { role: "user", content: prompt },
        ],
        max_tokens: 6000,
        temperature: 0.8,
      });
      const data = await resultResponse.json();
      const output = data?.result?.response;
      if (typeof output !== "string" || !output.trim()) throw new Error("Text model returned an empty response.");
      const cleaned = cleanScreenplayText(output);
      if (!cleaned) throw new Error("AI response contained technical code instead of screenplay text. Please regenerate.");
      return json(200, { generated: true, type: "Script Writer", language, text: cleaned });
    }

    if (type === "AI Voice") {
      const voiceId = typeof body.voice_id === "string" && ["eve", "ara", "rex", "sal", "leo"].includes(body.voice_id.toLowerCase())
        ? body.voice_id.toLowerCase() : "ara";
      const requestedLanguage = typeof body.language === "string" ? body.language.toLowerCase() : "hindi";
      // Grok TTS documents Hindi and English language codes. Other requested
      // app languages use automatic detection because Bhojpuri/Urdu are not
      // listed as explicit language codes in the current model documentation.
      const languageCode = requestedLanguage === "hindi" || requestedLanguage === "hi" ? "hi"
        : requestedLanguage === "english" || requestedLanguage === "en" ? "en"
        : "auto";
      const mood = typeof body.emotion === "string" ? body.emotion.toLowerCase() : "natural";
      // Use only documented inline speech tags; unsupported emotion directives
      // can be read aloud literally by the speech model.
      const expressiveText = mood === "happy" ? "[laugh] " + prompt
        : mood === "sad" || mood === "soft" ? "<whisper>" + prompt + "</whisper>"
        : mood === "suspense" ? "[pause] <whisper>" + prompt + "</whisper>"
        : prompt;
      try {
        const response = await cloudflareRun(account, cfToken, "xai/grok-tts", {
          text: expressiveText,
          language: languageCode,
          voice_id: voiceId,
          output_format: { codec: "mp3", sample_rate: 44100, bit_rate: 192000 },
        });
        const payload = await response.json() as { result?: { audio?: string }; state?: string };
        const audioUrl = typeof payload?.result?.audio === "string" ? payload.result.audio : "";
        if (!audioUrl.startsWith("https://")) throw new Error("Grok TTS returned no secure audio URL.");
        const audioResponse = await fetchWithRetry(audioUrl, { method: "GET" }, "Grok TTS audio download");
        if (!audioResponse.ok) throw new Error("Generated voice download failed (" + audioResponse.status + ").");
        const audioBytes = new Uint8Array(await audioResponse.arrayBuffer());
        if (audioBytes.length === 0 || audioBytes.length > 25 * 1024 * 1024) throw new Error("Generated audio is empty or exceeds the 25 MB limit.");
        return json(200, {
          generated: true,
          type: "AI Voice",
          mime_type: "audio/mpeg",
          audio_base64: toBase64(audioBytes),
          voice_id: voiceId,
          language: languageCode,
          model: "xai/grok-tts",
        });
      } catch (error) {
        return json(502, { error: "grok_tts_generation_failed", generated: false, message: error instanceof Error ? error.message : "Cloud AI voice generation failed." });
      }
    }
    return json(501, { error: "video_rendering_not_integrated", generated: false, message: "Cloudflare Workers AI does not render a finished video in this integration. Script and still-image generation are separate capabilities." });
  } catch (error) {
    return json(502, {
      error: "cloudflare_ai_request_failed",
      generated: false,
      message: error instanceof Error ? error.message : "Cloudflare AI request failed.",
    });
  }
});
