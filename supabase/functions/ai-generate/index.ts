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

function json(status: number, body: Record<string, unknown>) {
  return new Response(JSON.stringify(body), { status, headers: cors });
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

  if (typeof claims.sub !== "string" || !claims.sub || claims.role !== "authenticated") {
    return json(403, {
      error: "firebase_role_claim_missing",
      message: "This Firebase account is not yet provisioned for secure Supabase access. Refresh the account role claim and sign in again.",
    });
  }

  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return json(400, { error: "invalid_json" }); }

  if (body.action === "status") {
    return json(200, {
      status: "paused",
      generated: false,
      message: "Free AI model is not connected yet. No paid provider will be called.",
    });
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
    message: "₹0 Free Mode is ON. Paid AI APIs are disabled. Connect a compatible free/on-device model before generation can run.",
  });
});
