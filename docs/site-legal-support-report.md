# Raport: strona marketingowa juststeps (prawne + support)

**Branch:** `cursor/site-legal-support-4bc1`  
**Źródło danych:** `/Users/pawel/repos/round-timer/site` (+ listingi App Store / Play)  
**Data:** 9 grudnia 2026 (Europe/Warsaw)

## Co dodano

- Finalna **Polityka prywatności** PL/EN: dane tylko na urządzeniu, HealthKit i Health Connect tylko odczyt, brak logowania i serwera juststeps, brak sprzedaży danych, RODO (administrator, podstawa, retencja, prawa), kontakt.
- Finalny **Regulamin** PL/EN (styl jak Round Timer, pod produkt kroków).
- Strony **Support / Wsparcie** PL/EN z e-mailem i FAQ.
- Strony **Contact / Kontakt** PL/EN.
- Zaktualizowany opis produktu (kroki, cel dzienny, seria, kalendarz, widżety, import ze Zdrowia; bez Statystyk i energii).
- Meta, Open Graph / Twitter, canonical, hreflang, favicon SVG, JSON-LD na landingu.
- Stopka: linki prawne, Support, Contact, App Store, Google Play, e-mail.
- Absolutne `sitemap.xml` + `robots.txt`.
- Jedna konfiguracja: `site/site-config.js` (+ `site/site.js` do podpięcia linków).

## Dane przejęte z Round Timer

| Klucz | Wartość |
|---|---|
| `CONTACT_EMAIL` | `pawel.jadach.96@gmail.com` |
| `LEGAL_ENTITY` / `LEGAL_ENTITY_EN` | Paweł Jadach / Pawel Jadach |
| Wzorzec domeny | `https://just-steps-marketing.vercel.app` (jak `round-timer-marketing.vercel.app`) |
| Format Play | `https://play.google.com/store/apps/details?id=com.paweljadach.juststeps` |
| © / wydawca | Pawel Jadach |

Round Timer **nie ma** NIP, adresu firmy ani osobnej strony Support — administrator to osoba fizyczna + e-mail (tak samo tutaj).

## Placeholdery (brak w Round Timer dla juststeps)

Użytkownik musi dostarczyć / podmienić w `site/site-config.js` (i w HTML / sitemap, jeśli zmieni domenę):

1. **`APP_STORE_URL`** — dziś `https://apps.apple.com/` (brak listing ID App Store dla juststeps; Round Timer ma `…/id6836241408`).
2. **`SITE_ORIGIN`** — jeśli docelowa domena Vercel / custom będzie inna niż `https://just-steps-marketing.vercel.app`.

Opcjonalnie (Round Timer też tego nie ma): NIP / adres siedziby — tylko jeśli kiedyś będzie organizacja zamiast osoby fizycznej.
