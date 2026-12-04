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
- Firebase Android SDK / Firebase Auth: pending re-adding the user's google-services.json (the original upload is not currently accessible in the build workspace). Do not commit service-account credentials.
- Supabase Auth UI/session handling and actual project/media API calls still need to be connected in the app.
- AI generation requires a secured provider server and configured provider credentials; no provider secrets have been supplied.
- Payments, signed release APK, production monitoring, full offline editor and human support workflow remain pending.

This repository currently builds a test APK. It is not yet a finished production AI generation app.
