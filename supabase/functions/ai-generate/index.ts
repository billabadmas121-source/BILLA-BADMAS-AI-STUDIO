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
function toBase64(bytes: Uint8Array) {
  let binary = "";
  const chunk = 0x8000;
  for (let i = 0; i < bytes.length; i += chunk) {
    binary += String.fromCharCode(...bytes.subarray(i, i + chunk));
  }
  return btoa(binary);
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

  if (typeof claims.sub !== "string" || !claims.sub || claims.role !== "authenticated") {
    return json(403, {
      error: "firebase_role_claim_missing",
      message: "This Firebase account is not yet provisioned for secure Supabase access. Refresh the account role claim and sign in again.",
    });
  }

  const account = Deno.env.get("CLOUDFLARE_ACCOUNT_ID") ?? "";
  const cfToken = Deno.env.get("CLOUDFLARE_API_TOKEN") ?? "";
  let body: Record<string, unknown>;
  try { body = await req.json(); } catch { return json(400, { error: "invalid_json" }); }

  if (body.action === "status") {
    return json(200, {
      status: account && cfToken ? "configured" : "missing_secrets",
      cloudflare_configured: Boolean(account && cfToken),
      capabilities: { script_writer: Boolean(account && cfToken), ai_photo: Boolean(account && cfToken), ai_voice: false, ai_video: false },
      generated: false,
      message: account && cfToken
        ? "Cloudflare credentials are present. Script and photo generation are enabled; video rendering and multilingual voice are not yet integrated."
        : "Cloudflare Account ID and API Token are not configured in Supabase Edge Function Secrets.",
    });
  }

  const type = typeof body.type === "string" ? body.type : "";
  const prompt = typeof body.prompt === "string" ? body.prompt.trim() : "";
  const quality = typeof body.quality === "string" ? body.quality : "1080p";
  const language = typeof body.language === "string" ? body.language : "Hindi";
  if (!["AI Video", "AI Photo", "AI Voice", "Script Writer"].includes(type)) return json(400, { error: "invalid_generation_type" });
  if (!prompt || prompt.length > 3000) return json(400, { error: "prompt_must_be_1_to_3000_characters" });
  if (!["720p", "1080p", "4K"].includes(quality)) return json(400, { error: "invalid_quality" });
  if (!["Hindi", "Hinglish", "English", "Bhojpuri", "Urdu"].includes(language)) return json(400, { error: "invalid_language" });
  if (!account || !cfToken) return json(503, { error: "cloudflare_secrets_missing", generated: false, message: "Add Cloudflare credentials to Supabase Edge Function Secrets." });

  try {
    if (type === "AI Photo") {
      const imageResponse = await cloudflareRun(account, cfToken, "@cf/stabilityai/stable-diffusion-xl-base-1.0", {
        prompt,
        width: quality === "720p" ? 768 : 1024,
        height: quality === "720p" ? 768 : 1024,
        num_steps: 20,
      });
      const imageBytes = new Uint8Array(await imageResponse.arrayBuffer());
      return json(200, {
        generated: true,
        type: "AI Photo",
        mime_type: imageResponse.headers.get("content-type") || "image/png",
        image_base64: toBase64(imageBytes),
      });
    }

    if (type === "Script Writer") {
      const resultResponse = await cloudflareRun(account, cfToken, "@cf/meta/llama-3.1-8b-instruct", {
        messages: [
          { role: "system", content: `You are BILLA BADMAS AI STUDIO's screenplay writer. Write an original, detailed, production-ready screenplay in ${language}. Include scene headings, visual directions, character dialogue, voiceover, sound effects, background music cues, transitions, and a strong ending. Do not claim to render a video.` },
          { role: "user", content: prompt },
        ],
        max_tokens: 3000,
        temperature: 0.8,
      });
      const data = await resultResponse.json();
      const output = data?.result?.response;
      if (typeof output !== "string" || !output.trim()) throw new Error("Text model returned an empty response.");
      return json(200, { generated: true, type: "Script Writer", language, text: output });
    }

    if (type === "AI Voice") {
      return json(501, { error: "voice_model_not_integrated", generated: false, message: "Multilingual voice generation is not enabled yet. No paid voice provider will be called." });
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
