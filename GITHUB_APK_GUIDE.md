# Ultron APK — GitHub se Seedha Phone par Build & Download Guide

Is repository mein pehle se sab kuch ready hai — PC ki koi zaroorat nahi hai:

- `.github/workflows/build-apk.yml` (automatic GitHub Actions APK builder)
- `android-project/gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/wrapper/gradle-wrapper.jar` (Gradle 8.11.1)
- `android-project/.gitignore` aur root `.gitignore` (wrapper files safe rakhi gayi hain)
- `android-project/app/` (complete Ultron v3.0 native Kotlin + Jetpack Compose source code)

## Phone se Ultron-debug.apk Kaise Banayein (5 Simple Steps)

1. **AI Studio se GitHub par push karein**: Chat mein jo **GitHub** button dikh raha hai uspar tap karein, apna naya **Private** repo (jaise `ultron-android-private`) banayein/select karein, aur branch **`main`** par push kar dein.
   - *Agar purana repo galti se Public ban gaya hai:* GitHub par us repo mein **Settings → Danger Zone → Change repository visibility → Change to private** tap karke Private kar dein (ya naya Private repo banakar wahan push karein).
2. **Actions tab kholein**: Phone ke Chrome mein **github.com** login karke apna Private repo kholein aur **Actions** tab par tap karein.
3. **Build chalayein**: Push hote hi **Build Ultron Debug APK** apne aap start ho jayega. Agar start na ho to **Build Ultron Debug APK → Run workflow → Run workflow** par tap karein.
4. **3–5 minute wait karein**: Workflow direct `ubuntu-latest` ke pre-installed `ANDROID_HOME` aur `gradle/actions/setup-gradle@v4` se build karta hai (koi crashing `sdkmanager` step nahi hai). Jab green tick (✓) aa jaye, us run par tap karein.
5. **APK download & install karein**: Neeche **Artifacts** section mein **`Ultron-debug`** par tap karke ZIP download karein → extract karke **`Ultron-debug.apk`** install karein.

## Android 13 First-Run Setup

1. **Ultron** app kholein → **settings** → **api key** → apni Gemini API key paste karke **test** tap karein (`ok — setupcomplete` aana chahiye).
2. **Microphone**, **Notifications**, aur **Unrestricted Battery** allow karein.
3. Phone control (Accessibility) ke liye: **App Info → upar 3 dots (⋮) → Allow restricted settings** → phir **Accessibility → Ultron → ON** karein.
4. Screen Vision ke liye **vision** tap karke permission allow karein.
