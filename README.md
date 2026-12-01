# Luna Keyboard v1.0.0

English-only (`en-US`) Android system keyboard (`InputMethodService`) built with Jetpack Compose, featuring adaptive Midnight Dark & Lunar Daylight themes, a dedicated top number row, long-press secondary characters, offline English word suggestions & autocorrect, spacebar cursor swipe, and an integrated emoji picker.

## Build APK on GitHub

Push this repository to GitHub and open the **Actions** tab to run **Build Luna Keyboard APK**. The workflow automatically restores `debug.keystore` from `debug.keystore.base64`, compiles `app-debug.apk`, runs tests, and uploads `LunaKeyboard-v1.0.0-debug`.

## Build Locally (Android Studio / CLI)

1. Restore the debug signing keystore (first time after cloning):
   - macOS / Linux:
     ```bash
     base64 -d debug.keystore.base64 > debug.keystore
     ```
   - Windows (PowerShell):
     ```powershell
     [IO.File]::WriteAllBytes("debug.keystore", [Convert]::FromBase64String((Get-Content debug.keystore.base64 -Raw)))
     ```
2. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`
