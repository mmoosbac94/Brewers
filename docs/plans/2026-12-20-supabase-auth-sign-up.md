# Plan: Supabase-Registrierung in Android

Datum: 2026-12-20

GitHub-Issue: [\[1\] \[Android/Auth\] Connect Sign Up screen to Supabase Auth](https://github.com/mmoosbac94/Brewers/issues/2) (#2)

## Ziel

Der bestehende Android-Sign-up-Flow erstellt ein Konto mit E-Mail und Passwort
über Supabase Auth. Die E-Mail-Bestätigung ist in allen verwendeten
Supabase-Projekten verpflichtend; die App zeigt eine neutrale
Bestätigungsmeldung. Spring Boot, Login und Session-Verwaltung bleiben außerhalb
dieses Tickets.

## Akzeptanzkriterien

- Gültige neue Zugangsdaten erstellen einen User in Supabase Auth.
- Die E-Mail-Bestätigung ist in Supabase aktiviert. Die App informiert neutral
  darüber, dass gegebenenfalls eine Bestätigungsmail geprüft werden muss.
- Eine deaktivierte E-Mail-Bestätigung ist eine Fehlkonfiguration und ein
  Blocker für die Abnahme, kein unterstützter Produktionsweg.
- Leere oder ungültige Eingaben sowie Auth- und Netzwerkfehler sind sichtbar;
  Fehler führen nicht zum Erfolgsbildschirm.
- Duplikat-Adressen werden entsprechend der tatsächlichen Supabase-Antwort
  behandelt. Eine vom Anbieter absichtlich neutrale Anti-Enumeration-Antwort
  bleibt neutral.
- Der Flow benötigt keinen Aufruf des Spring-Boot-Backends.
- Es werden weder Username-Profildaten noch eine separate Profil-Tabelle
  angelegt. Passwort-Reset und Social Login sind nicht enthalten.
- Die manuelle Abnahme prüft den Auth-User im Supabase-Dashboard und die
  Bestätigungseinstellung des Projekts.

## Umsetzungsschritte

### 1. Supabase-SDK und App-Konfiguration einrichten

Das Android-Modul erhält das Supabase-Kotlin-Auth-SDK und einen zentral
bereitgestellten Client. Die Projekt-URL und der öffentliche Publishable/Anon-Key
kommen aus lokaler Gradle-Konfiguration oder CI-Variablen, nicht aus
committeten Werten.

- Die SDK-Abhängigkeiten im Version Catalog und in `:app` ergänzen.
- `BuildConfig` für die benötigten Projektwerte konfigurieren.
- Einen anwendungsweit bereitgestellten `SupabaseClient` über Hilt einrichten.
- Lokale Konfiguration und CI-Einspeisung in `android/README.md` dokumentieren.
- Fehlende Werte müssen als expliziter Konfigurationsfehler gemeldet werden;
  sie dürfen weder einen App-Start-Crash noch einen Erfolgszustand verursachen.
- Einen `service_role`-Key niemals in der Android-App verwenden.

Manueller Test: Die App lässt sich mit gültiger lokaler Konfiguration bauen und
starten. Ohne Konfiguration bleibt der Sign-up-Versuch ein klarer Fehler und
wird nicht als erfolgreiche Registrierung dargestellt.

### 2. Signup-Zugriff und Ergebnisvertrag kapseln

Die ViewModel-Schicht erhält einen kleinen, feature-lokalen Vertrag und kennt
weder Supabase-Klassen noch rohe SDK-Ausnahmen. Da der Signup nur eine
Remote-Quelle nutzt, genügt eine Data-Source-Abstraktion; ein zusätzliches
Repository ist nicht erforderlich.

- Eine `AuthDataSource`-Schnittstelle im `profile`-Domain-Paket definiert den
  asynchronen Signup mit E-Mail und Passwort.
- `SupabaseAuthDataSource` implementiert den Aufruf von
  `supabase.auth.signUpWith(Email)` und wird per Hilt gebunden.
- Der bestehende feature-lokale Ergebnistyp unterscheidet weiterhin eine
  Registrierung ohne Bestätigung, erforderliche E-Mail-Bestätigung und Fehler.
  Die erste Variante bildet eine abweichende Serverkonfiguration ab und macht
  sie nicht zu einem unterstützten Produktionsweg.
- Der Fehlervertrag deckt mindestens fehlende Konfiguration, ungültige E-Mail,
  abgelehntes Passwort, Anbieterfehler, Netzwerkfehler und unbekannte Fehler ab.
  SDK-Ausnahmen werden in der Data Source in diese Fälle übersetzt.
- Die Bestätigungspflicht wird anhand des Supabase-Signup-Ergebnisses und der
  neu entstandenen Session abgebildet: Das eingesetzte SDK 3.2.2 kann in beiden
  Fällen einen User zurückgeben; nur ohne Bestätigung entsteht eine Session.
- Username und Profilmetadaten werden nicht an Supabase übermittelt.
- Gibt Supabase bei aktivierter Anti-Enumeration eine neutrale Antwort oder
  einen obfuskierten User zurück, zeigt die App nur die entsprechende neutrale
  Bestätigungsmeldung und behauptet nicht, ein konkretes Duplikat erkannt zu
  haben.

Manueller Test: Mit einer Testadresse wird das SDK-Ergebnis gegen die
Projekt-Einstellung geprüft. Anbieter- und Netzwerkfehler bleiben typisierte
Fehler und werden nicht als erfolgreiche Registrierung behandelt.

### 3. Formularzustand, Validierung und Ergebnisnavigation umsetzen

`SignUpViewModel` übernimmt den asynchronen Signup und hält Lade-, Validierungs-
und Fehlerzustand. Die Compose-Oberfläche bleibt eine Darstellung dieses
Zustands; die Erfolgsnavigation erfolgt erst nach einem erfolgreichen
Supabase-Ergebnis.

- Das Username-Feld sowie sein State, seine Action und seine Submit-Anforderung
  entfernen. E-Mail und Passwort bleiben die einzigen Signup-Daten.
- Pflichtfelder, E-Mail-Format und Passwortbestätigung lokal prüfen.
  Passwort-Mindestlänge und weitere Passwortregeln nicht erraten; diese
  Auth-Fehler werden von Supabase angezeigt.
- Validierungsfehler nach Submit sichtbar machen. Der Button bleibt außerhalb
  eines laufenden Requests bedienbar, damit leere oder ungültige Eingaben
  Rückmeldung erhalten.
- Während eines Requests Ladezustand anzeigen und weitere Submit-Aktionen
  sperren. Fehler inline im Formular darstellen; keine rohen Exceptions oder
  technischen SDK-Meldungen anzeigen.
- Erfolg und Bestätigungspflicht als getrennte, typisierte Navigationsergebnisse
  an den vorhandenen Registrierungsergebnis-Bildschirm übergeben.
- Den Ergebnisbildschirm passend zum Status formulieren. Sein CTA führt zurück
  zum Profil und verspricht keine Login-Funktion; Fehler bleiben auf dem
  Formular. Nicht nach `LoggedInRoute` navigieren.
- Die automatisch erzeugte Supabase-Session bei deaktivierter Bestätigung
  unverändert lassen. Session-Lifecycle oder Logout werden hier nicht ergänzt.
- Neue nutzerseitige Meldungen in Android-String-Ressourcen ablegen.

Manueller Test: Leere Felder, ungültige E-Mail und ungleiche Passwörter zeigen
sichtbare Hinweise. Während des Requests ist kein Doppelsubmit möglich; bei
Fehlern bleibt das Formular geöffnet, bei Erfolg erscheint der zur
Bestätigungseinstellung passende Ergebnisbildschirm.

### 4. ViewModel und Supabase-Flow gezielt verifizieren

Automatisierte Tests sichern die Eingabe- und Ergebnislogik ab. Die echte
Supabase-Instanz wird zusätzlich manuell geprüft, damit keine lokale
Testkonfiguration als Nachweis für eine erfolgreiche Registrierung gilt.

- JUnit 4 beibehalten und die passende Coroutine-Testabhängigkeit ergänzen.
- Mit einer Fake-`AuthDataSource` die lokale Validierung, beide erfolgreichen
  Ergebnisvarianten, sichtbare Fehler und den Schutz vor Doppelsubmit testen.
- Für die manuelle Abnahme eine neue E-Mail registrieren und den User in
  Supabase Auth nachweisen.
- Die aktivierte E-Mail-Bestätigung und den neutralen Ergebnistext kontrollieren.
  Ein Live-Test mit deaktivierter Bestätigung ist nicht erforderlich.
- Denselben Account erneut verwenden und die tatsächliche, gegebenenfalls
  neutrale Supabase-Duplikatantwort prüfen.
- Ungültige/leere Eingaben sowie fehlende Konfiguration oder Netzwerkfehler
  prüfen; in keinem Fall darf eine falsche Erfolgsnavigation erfolgen.
- Die App bei nicht laufendem Spring-Boot-Backend testen, um die direkte
  Supabase-Kommunikation zu bestätigen.

Manueller Test: Alle genannten Fälle auf einem Android-Gerät oder Emulator
durchspielen und den neu registrierten User im Supabase-Auth-Dashboard
verifizieren. Falls Projektzugriff, lokale Werte oder E-Mail/Passwort-Auth
fehlen, dies als Blocker dokumentieren und keine erfolgreiche Live-Registrierung
behaupten.

## Noch zu beachten

- Vor der Live-Abnahme müssen E-Mail/Passwort-Registrierung und verpflichtende
  E-Mail-Bestätigung aktiviert sowie Projekt-URL und öffentlicher Key lokal
  oder in CI konfiguriert sein. Falls eine dieser Voraussetzungen fehlt, bleibt
  die Live-Abnahme blockiert.
- Supabase kann bei aktivierter Anti-Enumeration für bereits registrierte
  Adressen eine neutrale Antwort liefern. Die App kann in diesem Fall kein
  konkretes Duplikat feststellen und darf dies auch nicht behaupten.
- Die App erzwingt die Bestätigung nicht selbst: Bei deaktivierter
  E-Mail-Bestätigung erzeugt Supabase weiterhin eine Session und die App
  zeigt den Registrierungserfolg. Deshalb muss die Einstellung für jedes
  verwendete Supabase-Projekt überprüft und aktiviert bleiben.
- Das Projekt besitzt derzeit kein gemeinsames `Result`-/`UiText`-Fehlermodell.
  Für dieses Ticket genügt ein feature-lokaler typisierter Vertrag; ein
  app-weites Fehlerframework wäre nicht erforderlich.

### Finale Constraint-Liste mit Coverage-Status

- [covered] Konto mit E-Mail und Passwort über Supabase Auth erstellen.
- [covered] Bei aktivierter E-Mail-Bestätigung eine neutrale Meldung anzeigen.
- [operational] E-Mail-Bestätigung in allen verwendeten Supabase-Projekten
  aktiviert halten; die App erzwingt diese Einstellung nicht.
- [covered] Duplikat-, Validierungs-, Konfigurations- und Netzwerkfehler
  sichtbar machen und falsche Erfolgsnavigation verhindern.
- [covered] Registrierung direkt mit Supabase durchführen; Spring Boot ist
  nicht erforderlich.
- [covered] Den erstellten Auth-User im Supabase-Dashboard manuell verifizieren.
- [covered] Erreichbares Projekt und aktivierte E-Mail/Passwort-Registrierung
  als Vorbedingung prüfen; fehlende Konfiguration als Blocker dokumentieren.
- [covered] Login-/Session-Lifecycle und Spring-Boot-Beer-API aus diesem Ticket
  heraushalten.
- [covered] Keine separate Profilpersistenz oder Username-Übermittlung
  hinzufügen.
- [covered] Passwort-Reset und Social Login ausschließen.
- [covered] Automatisierte ViewModel-Tests und manuelle Grenzfallprüfung
  durchführen.
