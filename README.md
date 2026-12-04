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
- Local project drafts persist on-device for offline use. Full offline editor/export pipeline, AI provider server and credentials, payments, signed release APK, production monitoring and human support workflow remain pending.

This repository currently builds a test APK. It is not yet a finished production AI generation app.
