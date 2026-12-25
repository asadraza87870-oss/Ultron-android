# Ultron Voice Assistant v3.0 (`com.ultron.assistant`)

Native Kotlin + Jetpack Compose Android Studio project targeting **Android 13 (API 33) through Android 16 (API 36)** with Zero Extra Engine bloat (no Vosk/Whisper/Porcupine), strict monochrome HUD, 700-dot 3D Fibonacci Orb, 8 Gemini Live voices (`Zephyr` default), unlocked `0.8x–1.5x` playback speed (`1.0x` default), all 90 Pro Upgrades, all 50 Gemini Live Tools, and code-enforced `SafetyGuard`.

## Build Verification

1. Open this folder in Android Studio (Meerkat / Narwhal or newer with JDK 17).
2. Let Gradle sync.
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Build debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```

## First-Run Device Setup (Android 13–16)

1. Install APK on device.
2. Open **Ultron** -> **settings** -> **api key** -> paste your Gemini API key -> tap **test** (verify `ok — setupcomplete`).
3. Allow **Microphone**, **Notifications**, and **Unrestricted Battery**.
4. Enable Accessibility Phone Control: on Android 13+, open **App Info -> three dots -> Allow restricted settings**, then enable **Ultron** inside Accessibility settings.
5. Grant **Screen Vision (MediaProjection)** only when activating Live Co-Pilot.
6. Say **"Hey Ultron"**, **"Ok Ultron"**, **"Ultron"**, or double-shake your phone.
