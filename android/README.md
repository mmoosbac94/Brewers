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
- Registrierung und Anmeldung mit E-Mail und Passwort verwenden Supabase Auth
  direkt; das Profil ermöglicht die Abmeldung der aktuellen Geräte-Session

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
Supabase-Client meldet beim Anfordern eine `SupabaseConfigurationException`;
Registrierung und Profil zeigen diesen Fall als Konfigurationsfehler an. Die
Werte werden beim Bauen eingebettet; nach Änderungen die App neu bauen und
installieren.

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

## Manuelle Auth-Abnahme

Voraussetzungen: Ein erreichbares Supabase-Projekt mit aktivierter
E-Mail-/Passwort-Anmeldung, gültig konfigurierter Projekt-URL und öffentlichem
Key sowie ein bestätigtes Testkonto. Die App auf einem Gerät oder Emulator mit
Internetzugang installieren. Das Spring-Boot-Backend muss nicht laufen.
Fehlt eine Voraussetzung, den betreffenden Test als blockiert festhalten.

1. Im Profil mit korrekter E-Mail und korrektem Passwort anmelden. Das Profil
   zeigt den angemeldeten Zustand und die E-Mail.
2. Die App über die Systemeinstellungen zwangsweise beenden und erneut öffnen.
   Im Profil erscheint weiterhin der angemeldete Zustand.
3. „Abmelden“ wählen, die App zwangsweise beenden und erneut öffnen. Das Profil
   zeigt das Anmeldeformular; auch Zurück und ein Tab-Wechsel zeigen kein
   angemeldetes Profil.
4. Mit falschem Passwort anmelden. Ein Fehler erscheint, und das Profil bleibt
   abgemeldet.
5. Bei abgemeldetem Profil die Internetverbindung deaktivieren und eine
   Anmeldung versuchen. Ein Verbindungsfehler erscheint und das Laden endet.
6. Internet wieder aktivieren und anmelden. Anschließend die Verbindung
   deaktivieren und „Abmelden“ wählen. Ein Fehler erscheint; die Session bleibt
   bestehen. Die Verbindung wieder aktivieren und die Abmeldung erneut
   versuchen.

Die Token-Verfügbarkeit lässt sich ohne Backend in einem Debug-Build prüfen:
Nach der Anmeldung in Android Studio einen Breakpoint in
`ProfileViewModel.observeSession()` beim Empfang von
`AuthSessionStatus.SignedIn` setzen und die App über den Debugger starten.
Im Breakpoint-Ausdruck nur
`authDataSource.currentAccessToken() is AccessTokenResult.Available` auswerten;
das Ergebnis muss `true` sein. Den Tokenwert selbst nicht anzeigen,
protokollieren oder weitergeben. Der automatisierte Mock-Test prüft zusätzlich,
dass nach Logout kein Token mehr verfügbar ist.

Letzte manuelle Abnahme: Am 2026-12-29 wurden die genannten Auth-Fälle und
die Token-Prüfung vom Tester als erfolgreich bestätigt.

## Hinweise

- Internet-Berechtigung ist im Manifest gesetzt (`android.permission.INTERNET`).
- Weitere agentbezogene Android-Skills sind zentral dokumentiert unter `.github/skills/README.md`.
