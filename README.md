# juststeps

Monorepo: native iOS + Android apps, plus a dark marketing site. Simple step counter — today’s count, goal ring, local persistence. No accounts. No web step app.

**Wordmark:** `juststeps` — **just** white, **steps** Energy Green. Dual footprint symbol.

**Slogan:** Take steps. Achieve more. / Rób kroki. Osiągaj więcej.

## Brand tokens

| Token | Hex | Use |
|-------|-----|-----|
| Energy Green | `#39E75F` | Accent, progress, “steps”, footprint |
| Deep Black | `#101114` | Background |
| Pure White | `#FFFFFF` | Text, “just” |
| Neutral Gray | `#A6A9B0` | Secondary |

**Type:** Montserrat Bold (headings/numbers/logo) + Regular (body). Self-hosted in `site/fonts/`.

## Layout

```
just-steps/
  site/                → marketing site (EN + PL), store links
  android/             → Jetpack Compose (dark UI)
  ios/
    JustSteps.xcodeproj → open in Xcode
    JustSteps/          → SwiftUI (iOS 17+)
  docs/store/          → Play Data safety / store notes
  README.md
```

No `web/` PWA. Apps only: `ios/` + `android/`.

## Marketing site

```bash
cd site
python3 -m http.server 8090
# open http://127.0.0.1:8090
```

Support / developer email (same as Round Timer): `pawel.jadach.96@gmail.com`.  
Privacy URL pattern after Vercel host is live: `https://just-steps-marketing.vercel.app/privacy/` (+ `/pl/privacy/`).

## iOS

Open `ios/JustSteps.xcodeproj`, set Team, Run. Start + Calendar tabs; Settings for goal and Health import. Bundle ID: `com.paweljadach.juststeps`. UI: String Catalog PL (source) + EN.

## Android

```bash
cd android
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Application ID: `com.paweljadach.juststeps`. Default strings are English (`res/values`); Polish in `res/values-pl`. Adaptive icons, Health Connect rationale activity, `targetSdk = 36`.

### Release / Google Play

1. Create an upload keystore (once) — see `android/play/KEYSTORE.md` (`keytool` command).
2. Put passwords only in local `android/keystore.properties` (gitignored).
3. Build the signed bundle:

```bash
./android/scripts/build-play-release.sh
```

4. Listing copy: `android/play/`. Data safety answers: `docs/store/android-data-safety.md`.
