# juststeps — Google Play Data safety & Health Connect

Materiał do ręcznego wypełnienia w Play Console. Wzorowany na notatkach Round Timer (`android/play/privacy-*.md`), rozszerzony o Health Connect / kroki (Round Timer tego nie miał).

**Kontakt dewelopera / wsparcie:** `pawel.jadach.96@gmail.com`  
**Polityka / support (wzorzec domeny jak Round Timer → just-steps):**

- EN privacy: `https://just-steps-marketing.vercel.app/privacy/`
- PL privacy: `https://just-steps-marketing.vercel.app/pl/privacy/`
- Support: `https://just-steps-marketing.vercel.app/support/`

Wdróż `site/` na ten host (lub własną domenę) zanim wkleisz URL do Play Console.

---

## Co aplikacja robi z danymi

juststeps nie zakłada konta i nie wysyła kroków, celów ani historii na serwer. Nie ma analityki ani reklam.

Na telefonie zostają:

- dzisiejsza liczba kroków i lokalna historia dni
- cel dzienny i seria celu
- (opcjonalnie) zaimportowane dni z Health Connect

Uprawnienia:

- `ACTIVITY_RECOGNITION` — lokalny sensor kroków
- Health Connect `READ_STEPS` + `READ_HEALTH_DATA_HISTORY` — opcjonalny import historii (tylko odczyt)
- `RECEIVE_BOOT_COMPLETED` — odświeżenie widżetu po restarcie

Aplikacja **nie zapisuje** danych do Health Connect. Ekran rationale / privacy w aplikacji: `PrivacyPolicyActivity` (intent Health Connect).

`android:allowBackup="true"` — lokalna historia może trafić do kopii zapasowej Androida na koncie użytkownika; opisz to w finalnej polityce.

---

## Data safety (odpowiedzi w formularzu)

### Does your app collect or share any of the required user data types?

**Tak — zbiera (collects), nie udostępnia (does not share).**  
Kroki / aktywność fizyczna są przetwarzane **tylko na urządzeniu**. Round Timer mógł zaznaczyć „no” dla collect/share, bo nie czytał zdrowia; juststeps czyta kroki lokalnie, więc w Data safety należy zadeklarować typ danych zdrowotnych / aktywności, nawet bez serwera.

### Data types

| Typ (Play) | Zbierane? | Udostępniane? | Cel | Opcjonalne? |
|---|---|---|---|---|
| Health and fitness → **Physical activity** (steps / activity) | Tak (on device) | Nie | App functionality (licznik, kalendarz, cel, widżet) | Częściowo: sensor wymagany do live count; Health Connect import opcjonalny |
| Personal info / Location / Photos / Files / Audio / Device IDs / App activity (analytics) / Crash logs | Nie | Nie | — | — |

### Processing

- **Collected:** yes (stored in app preferences / local history on device)
- **Shared:** no
- **Processed ephemerally:** no (historia jest przechowywana lokalnie)
- **Required or optional:** core step counting uses device sensors; Health Connect import is optional
- **Collected before account creation:** N/A (no account)
- **Users can request deletion:** użytkownik może odinstalować aplikację / wyczyścić dane aplikacji w ustawieniach systemu (brak konta w chmurze)

### Security practices

- Data is encrypted in transit: **N/A** (brak własnego backendu; Health Connect działa lokalnie / przez system)
- Data is encrypted at rest: polegaj na szyfrowaniu dysku Androida / domyślnych SharedPreferences
- Users can request data deletion: tak — przez usunięcie danych aplikacji / odinstalowanie
- Committed to Play Families Policy: nie (nie targetujemy dzieci jako primary audience — ustaw age rating zgodnie z kwestionariuszem)

---

## Deklaracja Health apps / Health Connect (Sensitive permissions)

W Play Console (App content → Health apps / Health Connect / Sensitive permissions):

1. Aplikacja używa Health Connect do **odczytu liczby kroków** i (gdy dostępne) **historii**.
2. Cel: uzupełnienie lokalnej historii w kalendarzu; **nie** coaching medyczny, **nie** diagnostyka.
3. Brak zapisu (`write`) do Health Connect.
4. Brak przesyłania danych zdrowotnych poza urządzenie.
5. W aplikacji jest widoczna ścieżka: Ustawienia → Health Connect → Import + ekran privacy rationale (`PrivacyPolicyActivity` / `VIEW_PERMISSION_USAGE`).
6. URL polityki prywatności musi opisywać Health Connect / kroki (po uzupełnieniu stubów na stronie).

---

## Listing checklist (poza kodem)

1. Privacy Policy URL + e-mail wsparcia.
2. Data safety (powyżej).
3. Health Connect / health declaration.
4. Store listing PL/EN z `android/play/`.
5. Ikona 512, feature graphic 1024×500, zrzuty telefonu.
6. Content rating questionnaire.
7. Upload podpisany AAB (`android/play/KEYSTORE.md`).
