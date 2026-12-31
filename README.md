# FocusOS — Minimal Android Study Focus Launcher

**Direct APK Download (1.1 MB, v1.1.0, Android 8.0–15):**
[Download FocusOS-1.1.0.apk](https://github.com/businesswithmohit001-cmd/FocusOS/raw/main/releases/FocusOS-1.1.0.apk)

A lightweight, **100% offline** Android home launcher built with Kotlin, Jetpack Compose, and Material 3 (`com.focus.studylauncher`).

- **Zero internet permission**, zero ads, zero analytics, zero background services.
- **SDK Targets:** `minSdk = 26` (Android 8.0), `targetSdk = 35` / `compileSdk = 35` (Android 15).
- **Package visibility:** Uses `<queries>` for `MAIN`/`LAUNCHER` and `DIAL` — no `QUERY_ALL_PACKAGES` required.

## Features

- **Zero-Distraction Home Screen:** Crisp digital clock, date, editable single-line Daily Study Goal, optional focus timer pill (`25m` / `50m` / `Flow` stopwatch), and your **pinned study apps (no limit)** in a clean scrollable list with monochrome icons.
- **First-Run Setup:** Pick as many study apps as you need and set a 4-digit PIN (stored as salted SHA-256 hash in local `SharedPreferences`).
- **Hidden Access with Friction Lock:** Hold the clock for **3 seconds** or **triple-tap the subtle pill** at the bottom edge. Choose between:
  - **Mindful Delay Mode (Default):** 15-second calm countdown before revealing all apps.
  - **PIN Lock Mode:** Unlock with your 4-digit PIN.
- **Hidden Drawer UI:** Searchable, text-only alphabetical list of all launchable apps (long-press any app for App Info).
- **Launcher Settings:** Change pinned apps, edit study goal, toggle timer pill, toggle emergency Phone shortcut, switch friction mode, change PIN, toggle **Pure AMOLED Dark Mode (`#000000`)**, and **Switch Default Launcher** (opens `Settings.ACTION_HOME_SETTINGS` so you can return to HiOS or any stock launcher anytime).

## Build Locally

```bash
./gradlew assembleDebug
```

The installable APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions CI

Push this repository to GitHub on `main` or `master` (or trigger **Build Android APK** manually in the Actions tab) to automatically build and download `app-debug.apk` from the `FocusOS-debug-apk` workflow artifact.
