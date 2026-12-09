# Keystore dla pierwszej wersji produkcyjnej (Google Play)

Pliki **nie trafiają do gita** (`keystore.properties`, `*.jks`, `*.keystore`).

Wzór konfiguracji jak w Round Timer — osobny upload keystore tylko dla juststeps.

## Jednorazowo: utwórz keystore

```bash
keytool -genkeypair -v \
  -keystore "$HOME/juststeps-upload.keystore" \
  -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=juststeps, OU=Mobile, O=Paweł Jadach, L=Warsaw, ST=Mazowieckie, C=PL"
```

Zapisz hasła w menedżerze haseł. Nie commituj keystore ani haseł.

## `android/keystore.properties` (lokalnie, poza gitem)

Ścieżka `storeFile` może być bezwzględna albo względna wobec katalogu `android/`:

```properties
storeFile=/Users/TWOJ_USER/juststeps-upload.keystore
storePassword=TWOJE_HASLO_SKLEPU
keyAlias=upload
keyPassword=TWOJE_HASLO_KLUCZA
```

## Zbuduj AAB

Z katalogu repo:

```bash
chmod +x android/scripts/build-play-release.sh
./android/scripts/build-play-release.sh
```

Wynik: `android/app/build/outputs/bundle/release/app-release.aab` → Play Console → wewnętrzny / produkcyjny track.

Bez `keystore.properties` Gradle zbuduje unsigned release (nadaje się do weryfikacji R8, nie do uploadu).
