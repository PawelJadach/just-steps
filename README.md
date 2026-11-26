# Just Steps

Monorepo: native iOS + Android + static web PWA. Simple step counter — today's count, local persistence. No accounts.

## Layout

```
just-steps/
  web/                 → static PWA (HTML/CSS/JS)
  android/             → Jetpack Compose app
  ios/
    JustSteps.xcodeproj → open this in Xcode
    JustSteps/          → SwiftUI app (iOS 17+)
  README.md
```

Marketing `site/` is deferred.

## Web

```bash
cd web
python3 -m http.server 8080
# open http://127.0.0.1:8080
```

Shows today's step count. Uses a **demo/mock** counter (and optional Sensor API when available); last known count is stored in `localStorage`. Deploy `web/` as a static site if you like.

## iOS

1. Install Xcode from the Mac App Store.
2. Open `ios/JustSteps.xcodeproj`.
3. Select your device or simulator → Signing & Capabilities → Team: your Apple ID.
4. Run.

Home screen shows today's steps via `CMPedometer` when the device supports it; otherwise a local mock. Last known count is saved in `UserDefaults`. Motion permission is requested on first use (`NSMotionUsageDescription`).

Bundle ID: `com.paweljadach.juststeps`.

## Android

Open `android/` in Android Studio, or build with the SDK:

```bash
cd android
./gradlew :app:assembleDebug
```

Home screen shows today's steps from the hardware step counter when available (falls back to a mock). Last known count is stored in `SharedPreferences`. On Android 10+ the app requests `ACTIVITY_RECOGNITION`.

Application ID: `com.paweljadach.juststeps`.
