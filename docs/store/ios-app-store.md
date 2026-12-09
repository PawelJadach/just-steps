# juststeps — App Store kit (iOS)

Adapted from Round Timer’s `ios/app-store/` kit (contact, privacy questionnaire shape, listing structure, age rating, versioning). HealthKit / Motion sections are juststeps-specific.

**Nothing here is submitted automatically.** Paste into App Store Connect by hand.

---

## Contact / URLs (from Round Timer, adapted)

| Field | Value |
| --- | --- |
| Support email | `pawel.jadach.96@gmail.com` |
| Support URL (EN) | `https://just-steps-marketing.vercel.app/` *(confirm after site deploy — same pattern as Round Timer)* |
| Support URL (PL) | `https://just-steps-marketing.vercel.app/pl/` |
| Marketing URL (EN) | `https://just-steps-marketing.vercel.app/` |
| Marketing URL (PL) | `https://just-steps-marketing.vercel.app/pl/` |
| Privacy Policy URL (EN) | `https://just-steps-marketing.vercel.app/privacy/` |
| Privacy Policy URL (PL) | `https://just-steps-marketing.vercel.app/pl/privacy/` |
| Copyright | © Pawel Jadach |

If the site worker publishes a different production domain, replace the host everywhere above and on the marketing site badges.

---

## Versioning (Xcode)

| Setting | Value |
| --- | --- |
| `MARKETING_VERSION` | **1.0.0** |
| `CURRENT_PROJECT_VERSION` (build) | **1** |
| Bundle ID (app) | `com.paweljadach.juststeps` |
| Bundle ID (widget) | `com.paweljadach.juststeps.widget` |
| Team | Automatic signing, `DEVELOPMENT_TEAM = TNVMVJQJL6` (already in project) |
| Export compliance | `ITSAppUsesNonExemptEncryption` = **false** |

Bump **build** for every upload to App Store Connect / TestFlight.

---

## App Privacy (questionnaire)

Matches `ios/JustSteps/PrivacyInfo.xcprivacy` (same pattern as Round Timer).

### Data collection
**None** transmitted off-device to the developer. The app does not collect, link, or track personal data for App Store privacy labels.

### Data linked to you
None.

### Data used to track you
None. `NSPrivacyTracking` is `false`.

### Privacy Nutrition labels (summary)

| Data type | Collected | Linked | Tracking | Purpose |
| --- | --- | --- | --- | --- |
| — | No | — | — | — |

### On-device only
- Today’s steps, daily goal, per-day history, Health import flag → **UserDefaults** (+ App Group suite for the widget).
- Optional **Apple Health** step totals: read-only via HealthKit; processed and stored only on the iPhone; never uploaded by juststeps.
- Pedometer via **Core Motion**; today’s live count stays on device.

### Required-reason APIs

| API | Reason code | Use |
| --- | --- | --- |
| User Defaults | CA92.1 | Persist goal, history, widget mirror |

### Third-party SDKs
None (no analytics / ads).

### Encryption
Standard Apple transport only if the user opens HTTPS links; no custom crypto. `ITSAppUsesNonExemptEncryption` = false.

### Permissions

| Permission | When | Purpose |
| --- | --- | --- |
| Motion / pedometer | On launch / widget refresh | Count today’s steps |
| HealthKit **read** (steps) | Optional, Settings → Import | Fill past days in history |

No write to Health. No camera, photos, contacts, location, tracking.

---

## Notes for App Review (HealthKit)

Paste into **App Review Information → Notes** (English is fine for Apple):

```
juststeps is a simple step counter. There is no account and no cloud sync of health data.

Core Motion / pedometer counts today’s steps for the main UI and Home Screen widget.

Apple Health (HealthKit) is optional and READ-ONLY for step count. The user can tap
Settings (gear) → “Import steps from Health” to fill past calendar days (up to 365).
Unmet “today” stays driven by the pedometer (Health does not overwrite today).
Imported values replace (never add to) stored past-day totals. Data never leaves the device.

To verify Health import: grant Motion, open Settings → Import steps from Health → allow
Steps read access → confirm history/calendar show past days. Deny path shows an error message.

Privacy policy: https://just-steps-marketing.vercel.app/privacy/
Support: pawel.jadach.96@gmail.com
```

Polish (optional internal copy):

```
juststeps to prosty licznik kroków. Bez konta i bez wysyłania danych zdrowotnych na serwer.
Pedometr liczy dzień bieżący; opcjonalny odczyt kroków z Zdrowia (tylko READ) uzupełnia
historię przeszłych dni z Ustawień. Dziś nie jest nadpisywane przez Zdrowie.
```

---

## Listing — English

### Name
juststeps

### Subtitle
Simple daily step counter

### Promotional text (≤170 chars)
Today’s steps on a clear goal ring. Optional Apple Health history. English or Polish follows your iPhone. No account.

### Description
juststeps is a focused step counter for iPhone. See today’s steps, a daily goal ring, distance, and your goal streak — without noise.

**Today**
- Live step count from the iPhone pedometer (Core Motion)
- Daily goal you set yourself (1 000–100 000)
- Goal streak (“days in a row”) when you hit the goal
- Optional Home Screen widget for today’s count

**Calendar**
- Week and month views over days stored on the phone
- Past days can be filled from Apple Health (read-only import in Settings)

**Privacy**
- No account, no ads, no analytics SDK
- Steps and goals stay on your iPhone
- Health access is optional and read-only

### Keywords
steps,pedometer,walking,fitness,health,counter,goal,streak,calendar,widget

### Primary category
Health & Fitness

### Secondary category
Lifestyle

### Copyright
© Pawel Jadach

---

## Listing — Polish

### Nazwa
juststeps

### Podtytuł
Prosty dzienny licznik kroków

### Tekst promocyjny (≤170 znaków)
Dzisiejsze kroki na wyraźnym pierścieniu celu. Opcjonalna historia z Zdrowia. Język jak w iPhonie. Bez konta.

### Opis
juststeps to skupiony licznik kroków na iPhone’a. Dzisiejsza liczba, pierścień celu, dystans i seria — bez zbędnych rzeczy.

**Dziś**
- Na żywo z pedometru iPhone’a (Core Motion)
- Cel dzienny ustawiany przez Ciebie (1 000–100 000)
- Seria dni z rzędu po osiągnięciu celu
- Opcjonalny widżet z dzisiejszą liczbą kroków

**Kalendarz**
- Widok tygodnia i miesiąca na podstawie danych na telefonie
- Poprzednie dni można uzupełnić z aplikacji Zdrowie (tylko odczyt, w Ustawieniach)

**Prywatność**
- Bez konta, bez reklam, bez SDK analitycznych
- Kroki i cele zostają na iPhonie
- Dostęp do Zdrowia jest opcjonalny i tylko do odczytu

### Słowa kluczowe
kroki,pedometr,spacer,fitness,zdrowie,licznik,cel,seria,kalendarz,widżet

### Kategoria główna
Zdrowie i fitness

### Kategoria dodatkowa
Styl życia

### Prawa autorskie
© Pawel Jadach

---

## Age rating

Recommended: **4+**.

| Topic | Answer |
| --- | --- |
| Violence | None |
| Sexual content | None |
| Gambling | None |
| Unrestricted web | Only links to marketing / privacy / terms (no arbitrary browser) |
| UGC | None |
| Medical claims | Step counting / activity only — no diagnosis or treatment |
| Made for Kids | No |

---

## What Round Timer did **not** supply (juststeps extras)

- HealthKit usage / reviewer flow (Round Timer has no HealthKit).
- Motion / pedometer permission copy.
- App Group + widget pedometer path.
- juststeps product feature copy (calendar, goal streak, Health import).
- Final production marketing **hostname** for juststeps (Round Timer used `round-timer-marketing.vercel.app`; juststeps domain must be confirmed after site deploy).
- Store screenshots / 6.7″ capture set (Round Timer had its own screenshots; do not reuse).
- Paid Apps / IAP setup (neither app needs it for v1).

---

## Archive / TestFlight (local Mac)

```bash
cd ios
xcodebuild -project JustSteps.xcodeproj -scheme JustSteps \
  -configuration Release -destination 'generic/platform=iOS' \
  -archivePath build/JustSteps.xcarchive \
  -allowProvisioningUpdates \
  DEVELOPMENT_TEAM=TNVMVJQJL6 CODE_SIGN_STYLE=Automatic \
  archive

xcodebuild -exportArchive \
  -archivePath build/JustSteps.xcarchive \
  -exportPath build/export \
  -exportOptionsPlist app-store/ExportOptions.plist \
  -allowProvisioningUpdates
```

Upload the IPA via Xcode Organizer or `xcrun altool` / Transporter once App Store Connect app record exists.
