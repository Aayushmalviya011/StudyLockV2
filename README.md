# StudyLock V2 — Android project (MVP)

## What's included
- Compose Material 3 dark dashboard
- 30/60/90/120 minute presets and custom duration UI
- Foreground timer service with persistent notification/countdown
- Basic local session counters
- Accessibility-service distraction redirect for a starter package list
- Safe manual stop; no irreversible device lock or hidden SMS

## Build on Windows
1. Install Android Studio from https://developer.android.com/studio
2. Extract this ZIP.
3. Android Studio > Open > select the extracted `StudyLockV2` folder.
4. Let Gradle sync and install any requested Android SDK 35 / JDK 17 components.
5. Build > Build Bundle(s) / APK(s) > Build APK(s).
6. APK normally appears at `app/build/outputs/apk/debug/app-debug.apk`.

## Install on Samsung
Transfer the debug APK to the phone, open it, and allow Android's "Install unknown apps" permission for the app used to open it. Install.
For USB testing: enable Developer options and USB debugging, connect phone, then press Run in Android Studio.

## Focus protection setup
Open StudyLock > Focus protection > Accessibility settings > installed apps/services > StudyLock > enable.
This is a basic distraction redirect, not tamper-proof blocking. Android may restrict background launches and users can revoke Accessibility permission. Samsung battery optimization may affect background reliability; allow unrestricted/background use if needed.

## Important MVP limitations
- App package blocking list is a starter list in `FocusAccessibilityService.kt`, not yet a user-editable app picker.
- Stats are basic local counters and are not yet date-reset-aware.
- Guardian PIN, SMS/guardian link, AI chat/voice, secure cloud sync, parent dashboard, and full recovery flow are not implemented in this first ZIP.
- The APK is not included because it has not been compiled or tested in an Android build environment. This ZIP is the source project to build.
- Android 14/target 35 foreground-service and notification permissions must be granted. Review device behavior during testing.
