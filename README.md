# BILLA BADMAS AI STUDIO
**CREATE WITHOUT LIMITS**

Android app scaffold for BILLA BADMAS AI STUDIO.

## Android
- Jetpack Compose, min SDK 26 (Android 8.0+)
- Black / red / gold branded UI
- Home, Create, Projects and Profile screens
- Hindi, English and Hinglish selector
- 720p, 1080p and 4K project settings

## Supabase backend (provisioned)
- Project region: ap-south-1
- RLS-protected tables: profiles, projects, generations, assets, support_tickets, coin_transactions
- Private Storage bucket: user-media
- Per-user storage folder access policies
- Auth-user profile auto-provision trigger
- Client URL and publishable key are injected into Android BuildConfig; no service-role key is shipped in the APK.

## Build
Open in Android Studio, sync Gradle, then run on an Android 8.0+ device/emulator. GitHub Actions builds a debug/testing APK.

## Remaining production integrations
- Firebase Android SDK dependencies and google-services.json are configured; email/password sign-in UI and runtime authentication still need implementation and Firebase Console provider enablement. Do not commit service-account credentials.
- Supabase project, RLS-protected schema, private media bucket, URL and publishable key are provisioned; Android authentication/session handling and actual project/media API calls still need to be connected.
- AI generation requires a secured provider server and configured provider credentials; no provider secrets have been supplied.
- Local project drafts persist on-device for offline use.
- Script Writer includes a clearly labeled offline template-based script builder (not cloud AI).
- AI Voice includes Android on-device Text-to-Speech preview/WAV export plus optional Cloudflare-routed xAI Grok TTS MP3 narration (5 expressive voice IDs, Hindi/English; Hinglish/Bhojpuri/Urdu use auto-detection and are best-effort). Cloud TTS is a third-party paid model and the app requires explicit per-session consent before sending a request. Cloud TTS availability depends on configured Cloudflare credentials and provider access.
- The deployed `ai-generate` function supports Agnes AI text-to-video when `AGNES_API_KEY` is configured in Supabase Edge Function Secrets. Current provider output is 720p and 4–12 seconds; 1080p/4K and longer clips are not enabled. Cloud multilingual AI voice is not integrated. Cloudflare credentials are separately required for AI photo and script generation.
- Offline photo slideshow MP4 export is available on-device, with an optional narration audio track selected from the device. Full multi-scene AI video editor, voice-over muxing into generated videos, background-music mixing, 30-second episode parts, 1080p/4K rendering, payments, signed production APK, monitoring and support workflow remain pending.

This repository currently builds a test APK. It is not yet a finished production AI generation app.
