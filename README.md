# Morrow

**Make room for what matters.**

Morrow is a calm, offline-first daily planner for Android. Capture a few priorities, finish them one at a time, and use the built-in focus clock to protect your attention. No account, ads, analytics, or API key.

## Features
- Daily task list with completion progress
- Focus timer with start, pause, and reset
- Local persistence on your device
- Lightweight, distraction-free interface

## Build
Open this repository in Android Studio, or run `gradle assembleDebug` with Android SDK 35 and Java 17.

Every push to `main` triggers a GitHub Actions build and publishes the APK to the repository's **Releases** page under the `latest` release.

## Privacy
All task data is stored locally using Android SharedPreferences. Morrow makes no network requests.
