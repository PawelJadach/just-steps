# juststeps — prywatność (polski)

Notatki pod kartę w Play Console. Opublikowana polityka (wzorzec domeny jak Round Timer): https://just-steps-marketing.vercel.app/pl/privacy/ — wklej żywy adres po wdrożeniu `site/`. Wsparcie: pawel.jadach.96@gmail.com.

## Co aplikacja robi z danymi

juststeps nie zakłada konta i nie wysyła kroków, celów ani historii na serwer. Nie ma analityki ani reklam.

Na telefonie zostają:

- dzisiejsze kroki i lokalna historia dni
- cel dzienny i seria celu
- opcjonalnie zaimportowane dni z Health Connect (tylko odczyt)

Uprawnienia:

- rozpoznawanie aktywności — sensor kroków
- Health Connect — odczyt kroków / historii (opcjonalny import)
- boot completed — odświeżenie widżetu po restarcie

Aplikacja nigdy nie zapisuje do Health Connect. Formularz Data safety: `docs/store/android-data-safety.md`.
