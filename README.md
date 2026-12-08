# juststeps

Monorepo: native iOS + Android apps, plus a dark marketing site. Simple step counter — today’s count, goal ring, local persistence. No accounts. No web step app.

**Wordmark:** `juststeps` — **just** white, **steps** Energy Green. Dual footprint symbol.

**Slogan:** Rób kroki. Osiągaj więcej.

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
  README.md
```

No `web/` PWA. Apps only: `ios/` + `android/`.

## Marketing site

```bash
cd site
python3 -m http.server 8090
# open http://127.0.0.1:8090
```

## iOS

Open `ios/JustSteps.xcodeproj`, set Team, Run. Start tab: goal ring + today’s steps (CMPedometer or mock). Bottom nav: Start / Statystyki / Wyzwania / Profil (stubs). Bundle ID: `com.paweljadach.juststeps`.

## Android

```bash
cd android
./gradlew :app:assembleDebug
```

Same shell as iOS. Application ID: `com.paweljadach.juststeps`.
