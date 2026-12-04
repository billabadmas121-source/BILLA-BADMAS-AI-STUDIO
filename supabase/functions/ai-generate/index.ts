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
Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return json(405, { error: "method_not_allowed" });
  const auth = req.headers.get("Authorization") ?? "";
  const token = auth.startsWith("Bearer ") ? auth.slice(7) : "";
  const claims = token ? decodePayload(token) : null;
  if (typeof claims?.sub !== "string" || claims.role !== "authenticated") {
    return json(401, { error: "unauthorized", message: "Sign in is required." });
  }
  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return json(400, { error: "invalid_json" }); }
  if (body.action === "status") {
    return json(200, { status: "paused", generated: false,
      message: "Free AI model is not connected yet. No paid provider will be called." });
  }
  const type = typeof body.type === "string" ? body.type : "";
  const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
  const quality = typeof body.quality === "string" ? body.quality : "1080p";
  const language = typeof body.language === "string" ? body.language : "Hindi";
  if (!["AI Video", "AI Photo", "AI Voice"].includes(type)) return json(400, { error: "invalid_generation_type" });
  if (!prompt || prompt.length > 3000) return json(400, { error: "prompt_must_be_1_to_3000_characters" });
  if (!["720p", "1080p", "4K"].includes(quality)) return json(400, { error: "invalid_quality" });
  if (!["Hindi", "Hinglish", "English", "Bhojpuri", "Urdu"].includes(language)) return json(400, { error: "invalid_language" });
  return json(503, {
    error: "free_ai_model_not_connected",
    generated: false,
    paid_provider_disabled: true,
    message: "₹0 Free Mode is ON. Paid AI APIs are disabled, so no generation charge can be made. A compatible free/on-device model must be connected before AI generation can run."
  });
});