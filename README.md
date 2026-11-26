# Justeps

Monorepo: native iOS + Android apps, plus a marketing site. Simple step counter (“Just Steps” in prose) — today's count, local persistence. No accounts. No web step app.

**Wordmark:** Justeps — `Ju` + stacked `st`/`st` + `eps`.

**Tagline:** EN *Today's steps. Nothing else.* · PL *Dzisiejsze kroki. Nic więcej.*

## Typography

| Role | Family | Weights |
|------|--------|---------|
| Display | **Syne** (OFL) | 600–800 |
| Body | **Manrope** (OFL) | 400–600 |

Self-hosted in `site/fonts/`; bundled on iOS (`Fonts/`) and Android (`res/font/`).

## Palette

Daylight outdoors / motion (light-first, no purple, no glow):

| Token | Hex | Use |
|-------|-----|-----|
| `--bg` | `#F3F6F4` | Soft cool off-white ground |
| `--ink` | `#1A2420` | Charcoal text |
| `--muted` | `#5A6A62` | Secondary text |
| `--primary` | `#1F6B56` | Deep forest / teal |
| `--accent` | `#C8F04D` | Lime, sparingly |
| `--panel` | `#FFFFFF` | Panels |
| `--line` | `rgba(26,36,32,0.12)` | Hairlines |

Defined in `site/styles.css`; mirrored on iOS (`JustepsColor`) and Android (`JustepsColor` / `colors.xml`).

## Layout

```
just-steps/
  site/                → marketing site (EN + PL), store links
  android/             → Jetpack Compose app
  ios/
    JustSteps.xcodeproj → open this in Xcode
    JustSteps/          → SwiftUI app (iOS 17+)
  README.md
```

There is no `web/` PWA. The only apps are `ios/` and `android/`.

## Marketing site

`site/` is the public page: Justeps wordmark header, short pitch, App Store / Google Play buttons (placeholder URLs for now), privacy and terms stubs, English and Polish.

```bash
cd site
python3 -m http.server 8090
# open http://127.0.0.1:8090
```

## iOS

1. Install Xcode from the Mac App Store.
2. Open `ios/JustSteps.xcodeproj`.
3. Select your device or simulator → Signing & Capabilities → Team: your Apple ID.
4. Run.

Home screen shows the Justeps mark and today's steps via `CMPedometer` when available; otherwise a local mock. Last known count is saved in `UserDefaults`.

Bundle ID: `com.paweljadach.juststeps`. Display name: Justeps.

## Android

Open `android/` in Android Studio, or build with the SDK:

```bash
cd android
./gradlew :app:assembleDebug
```

Same home shell as iOS. Hardware step counter when available; SharedPreferences for last count. On Android 10+ requests `ACTIVITY_RECOGNITION`.

Application ID: `com.paweljadach.juststeps`.
