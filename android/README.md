# Brewers-App

## Überblick

Android-App auf Basis von:

- Kotlin
- Jetpack Compose (Material 3)
- Navigation Compose
- Hilt
- Kotlinx Serialization

Die App verwendet aktuell eine Single-Module-Struktur (`:app`).

## Build-Konfiguration (aktuell)

- `compileSdk`: 35
- `minSdk`: 26
- `targetSdk`: 35
- Java/Kotlin Toolchain: Java 17

## Aktueller Funktionsstand

- Bottom-Navigation mit drei Bereichen:
	- Berechnungen
	- Verkostung
	- Profil
- Beer-Liste wird aktuell in `BeerListViewModel` aus statischen Beispieldaten geladen
- Profil- und Sign-up-Flows sind UI-seitig vorhanden
- Die Registrierung mit E-Mail und Passwort verwendet Supabase Auth direkt

## Bauen und Testen

```bash
cd android
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

## Supabase-Konfiguration

Für lokale Builds die folgenden Einträge in `android/local.properties` ergänzen
(die Datei wird nicht committet):

```properties
supabase.url=https://<project-ref>.supabase.co
supabase.publishableKey=<publishable-key>
```

In CI können stattdessen die Umgebungsvariablen `SUPABASE_URL` und
`SUPABASE_PUBLISHABLE_KEY` gesetzt werden. Der Schlüssel darf auch der
öffentliche `anon`-Key sein. Beide Werte werden in `BuildConfig` eingebettet;
deshalb ausschließlich öffentliche Publishable-/Anon-Keys verwenden und
niemals einen `service_role`-Key in der Android-App hinterlegen.

Fehlende oder leere Werte verhindern den Build und App-Start nicht. Der
Supabase-Client meldet beim Anfordern eine `SupabaseConfigurationException`,
damit der Registrierungsflow dies als Konfigurationsfehler behandeln kann.

Das Supabase-SDK speichert die Session standardmäßig in den privaten
SharedPreferences der App und stellt sie beim nächsten Start wieder her. Diese
Speicherung ist nicht zusätzlich verschlüsselt. Die betreffende
SharedPreferences-Datei ist von Cloud-Backups und Geräteübertragungen
ausgeschlossen; das gilt auch für andere künftig dort gespeicherte Einstellungen.
Der Auth-Vertrag gibt abgelaufene Tokens nicht als gültig aus. Die Anmeldung
erfolgt im Profil mit E-Mail und Passwort; bei einem vorübergehenden
Refresh-Fehler versucht das SDK die Erneuerung automatisch erneut. Die
Abmeldung beendet die aktuelle Geräte-Session. Bei einem vorübergehenden Fehler
bleibt die Anmeldung bestehen und die Abmeldung kann erneut versucht werden.

## Hinweise

- Internet-Berechtigung ist im Manifest gesetzt (`android.permission.INTERNET`).
- Weitere agentbezogene Android-Skills sind zentral dokumentiert unter `.github/skills/README.md`.
