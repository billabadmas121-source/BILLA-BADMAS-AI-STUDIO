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
  } catch {
    return null;
  }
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

  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return json(400, { error: "invalid_json" }); }

  const allowedTypes = ["AI Video", "AI Photo", "AI Voice"];
  const type = typeof body.type === "string" ? body.type : "";
  const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
  const quality = typeof body.quality === "string" ? body.quality : "1080p";
  const language = typeof body.language === "string" ? body.language : "Hindi";
  const duration = Number.isInteger(body.duration_seconds) ? body.duration_seconds as number : null;

  if (!allowedTypes.includes(type)) return json(400, { error: "invalid_generation_type" });
  if (!prompt || prompt.length > 3000) return json(400, { error: "prompt_must_be_1_to_3000_characters" });
  if (!["720p", "1080p", "4K"].includes(quality)) return json(400, { error: "invalid_quality" });
  if (!["Hindi", "Hinglish", "English", "Bhojpuri", "Urdu"].includes(language)) return json(400, { error: "invalid_language" });
  if (duration !== null && (duration < 1 || duration > 3600)) return json(400, { error: "invalid_duration" });

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!supabaseUrl || !serviceKey) return json(503, { error: "backend_not_configured" });

  const response = await fetch(`${supabaseUrl}/rest/v1/firebase_generations`, {
    method: "POST",
    headers: {
      "apikey": serviceKey,
      "Authorization": `Bearer ${serviceKey}`,
      "Content-Type": "application/json",
      "Prefer": "return=representation",
    },
    body: JSON.stringify({
      user_uid: uid,
      generation_type: type,
      prompt,
      quality,
      language,
      duration_seconds: duration,
      status: "awaiting_provider",
      error_message: "AI provider is not configured yet. No media has been generated.",
    }),
  });

  if (!response.ok) {
    const detail = (await response.text()).slice(0, 300);
    return json(502, { error: "generation_request_save_failed", detail });
  }
  const rows = await response.json();
  const row = Array.isArray(rows) ? rows[0] : null;
  return json(202, {
    id: row?.id ?? null,
    status: "awaiting_provider",
    generated: false,
    message: "Request saved securely. Connect an AI provider and server-side API key to start generation.",
  });
});