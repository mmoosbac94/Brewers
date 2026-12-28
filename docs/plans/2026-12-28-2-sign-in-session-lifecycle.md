# Plan: Anmeldung und Session-Lifecycle in Android

Datum: 2026-12-28

GitHub-Issue: [[2] [Android/Auth] Implement Sign In and session lifecycle](https://github.com/mmoosbac94/Brewers/issues/3) (#3)

## Ziel

Registrierte Benutzer melden sich mit E-Mail und Passwort direkt bei Supabase
Auth an. Das Profil zeigt den tatsächlichen Anmeldestatus und ermöglicht die
Abmeldung auf diesem Gerät. Eine bestehende Session wird nach einem App-Neustart
wiederhergestellt.

Berechnungen und die beispielhafte Bierliste bleiben ohne Anmeldung nutzbar.
Aufrufe der Spring-Boot-Beer-API, Passwort-Reset und Social Login gehören nicht
zu diesem Ticket.

## Akzeptanzkriterien

- Ein bestätigtes, nutzbares Konto kann sich mit gültiger E-Mail und gültigem
  Passwort anmelden; das Profil zeigt den angemeldeten Zustand und die
  verfügbare E-Mail.
- Leere oder falsche Eingaben sowie Konfigurations-, Netzwerk- und
  Anbieterfehler werden verständlich angezeigt und erzeugen keine falsche
  Anmeldung.
- Während Login und Logout läuft, sind weitere entsprechende Aktionen gesperrt.
- Der aktuelle Anmeldestatus und ein gültiges Access-Token stehen der späteren
  Networking-Schicht ohne fest codiertes Token zur Verfügung.
- Nach einem App-Neustart wird eine gültige Session wiederhergestellt.
  Initialisierung und vorübergehende Refresh-Fehler werden nicht als erfolgreiche
  Anmeldung oder endgültige Abmeldung ausgegeben.
- Bei einem vorübergehenden Refresh-Fehler ist ein erneuter Versuch möglich;
  ein abgelaufenes Token wird nicht als aktuelles Token bereitgestellt.
- Logout beendet die aktuelle Geräte-Session bei Supabase und entfernt den
  lokalen Zustand. Nach erfolgreichem Logout und Neustart bleibt das Profil
  abgemeldet.
- Scheitert Logout vorübergehend, bleibt die Session bestehen; ein sichtbarer
  Fehler und ein erneuter Versuch sind möglich.
- Login, Neustart, Logout und Token-Verfügbarkeit lassen sich ohne laufendes
  Spring-Boot-Backend überprüfen.

## Umsetzungsschritte

### 1. Session-Grundlage und Auth-Vertrag erweitern

Die bestehende Auth-Data-Source erhält einen gemeinsamen Vertrag für Anmeldung,
Abmeldung, Session-Status und den Zugriff auf das aktuelle Token. Supabase
bleibt die maßgebliche Session-Quelle.

- `AuthDataSource` und `SupabaseAuthDataSource` für Sign-in, Sign-out,
  beobachtbaren Session-Status und Token-Zugriff erweitern. Die bestehende
  Hilt-Bindung und den singleton `SupabaseClient` wiederverwenden.
- Initialisierung, angemeldet, abgemeldet und vorübergehenden Refresh-Fehler
  unterscheiden. SDK-Status und Session-Ablauf berücksichtigen; keine zweite,
  unabhängig veränderbare Session-Wahrheit einführen.
- Ausschließlich ein noch gültiges Access-Token aus der aktuellen Session
  bereitstellen. Fehlende, abgelaufene oder gerade erneuerte Sessions dürfen
  kein veraltetes Token liefern.
- Den vorhandenen SDK-Standardspeicher und automatischen Refresh verwenden.
  Dessen tatsächlichen Speicherort feststellen und die Session in den
  Android-Backup- und Geräteübertragungsregeln ausschließen, ohne bestehende
  lokale Sessions unnötig zu verwerfen.
- SDK-, Konfigurations-, Netzwerk- und Anbieterfehler typisiert abbilden;
  Coroutine-Abbruch weiterreichen. Tokens und Passwörter weder selbst noch
  über aktivierte SDK-Logs ausgeben.
- Bestehendes Registrierungsverhalten erhalten. Data-Source-Tests mit
  `MockEngine` und kontrollierbarem Session-Speicher für Session-Übergänge,
  Token-Gültigkeit, Wiederherstellung und Fehler ergänzen.

Manueller Test: Die App startet mit bestehender Supabase-Konfiguration weiterhin
und die vorhandene Registrierung funktioniert unverändert. Sichtbare Anmeldung
und Abmeldung folgen in den nächsten Schritten.

### 2. Anmeldung im Profil nutzbar machen

Das bisherige Platzhalter-Login wird durch die echte Anmeldung mit E-Mail und
Passwort ersetzt. Das Profil zeigt den angemeldeten Zustand nur bei gültiger
Session.

- In `ProfileScreen`, `ProfileState`, `ProfileAction` und `ProfileViewModel`
  das Benutzernamenfeld durch E-Mail ersetzen und den Auth-Vertrag verwenden.
- Pflichtfelder prüfen und Fehler für falsche Zugangsdaten, fehlende
  Konfiguration sowie Netzwerk- und Anbieterprobleme über String-Ressourcen
  sichtbar machen. Während der Anfrage Ladezustand anzeigen und Doppelsubmit
  verhindern.
- Beim Öffnen des Profils auf die Session-Initialisierung warten und eine
  wiederhergestellte Session berücksichtigen. Bei vorübergehendem Refresh-Fehler
  eine verständliche Meldung und einen erneuten Versuch anbieten; bei endgültig
  ungültiger Session erneut anmelden lassen.
- `MainActivity` und den Profil-Back-Stack so anbinden, dass weder Zurück noch
  Tab-Wechsel ein angemeldetes Profil ohne gültige Session zeigen.
  Registrierungsnavigation sowie die übrigen App-Bereiche bleiben nutzbar.
- ViewModel- und geeignete Navigationstests für Erfolg, Fehler, Mehrfachklick,
  Initialisierung und Wiederherstellung ergänzen.

Manueller Test: Mit einem bestätigten Testkonto anmelden und das angemeldete
Profil sehen. Mit falschem Passwort oder ohne Netzwerk erscheint ein Fehler;
nach App-Neustart erscheint bei gültiger Session wieder das angemeldete Profil.

### 3. Angemeldetes Profil und Logout anschließen

Das angemeldete Profil zeigt echte Session-Daten statt des bisherigen
Platzhalters. Logout beendet nur die aktuelle Geräte-Session.

- `LoggedInViewModel` und `LoggedInScreen` mit dem gemeinsamen Session-Status
  verbinden. Die verfügbare E-Mail statt des erfundenen Benutzernamens anzeigen.
- Logout mit Supabase-`SignOutScope.LOCAL` ausführen und weitere Klicks während
  des Requests sperren. Erst nach erfolgreicher Abmeldung zum Login wechseln.
- Bei vorübergehendem Netzwerk- oder Anbieterfehler die Session beibehalten,
  einen verständlichen Fehler anzeigen und einen erneuten Versuch ermöglichen.
  Eine bereits endgültig ungültige Session als abgemeldet behandeln.
- Nach erfolgreichem Logout den entfernten lokalen Session-Zustand und
  Token-Zugriff prüfen und den Profil-Back-Stack bereinigen. Bei anderweitigem
  Session-Verlust darf das angemeldete Profil ebenfalls nicht bestehen bleiben.
- Tests für erfolgreichen und fehlgeschlagenen Logout, wiederholte Klicks und
  Session-Verlust ergänzen.

Manueller Test: Angemeldet „Abmelden“ wählen und danach auch nach App-Neustart
abgemeldet bleiben. Ohne Netzwerk einen Logout versuchen: Die App zeigt einen
Fehler und erlaubt einen erneuten Versuch.

### 4. Gesamten Session-Lifecycle überprüfen

Automatisierte Tests und eine manuelle Abnahme prüfen die Zusammenarbeit von
Login, Session und Logout über einen App-Neustart hinweg.

- Vorhandene JUnit-4-, Coroutine-Test- und Ktor-`MockEngine`-Muster verwenden.
  Login-Erfolg und -Fehler, Initialisierung, Wiederherstellung, Refresh-Fehler,
  Token-Ablauf und Logout einschließlich Fehlerfall gezielt prüfen.
- Manuell mit bestätigtem Testkonto korrekte und falsche Zugangsdaten,
  Force-Close und Neustart, Logout und Neustart sowie Netzwerkausfall prüfen.
  Die Token-Verfügbarkeit über eine geeignete Test-Schnittstelle ohne
  Beer-API-Aufruf überprüfen, ohne den Tokenwert offenzulegen.
- Die bestehende Supabase-Konfigurationsdokumentation in `android/README.md`
  um Login, Session-Verhalten und Voraussetzungen für die Abnahme ergänzen.
  Fehlende Konfiguration, Testkonto oder Projektzugriff als Blocker festhalten
  und keine erfolgreiche Live-Abnahme behaupten.

Manueller Test: Die genannten Fälle auf Gerät oder Emulator durchführen und
Soll- und Ist-Ergebnisse vergleichen. Das Spring-Boot-Backend muss dafür nicht
laufen.

## Noch zu beachten

- Das Ticket setzt den bestehenden Registrierungsflow und ein nutzbares,
  gegebenenfalls per E-Mail bestätigtes Supabase-Testkonto voraus.
- Supabase-Kotlin 3.2.2 lädt und speichert Sessions standardmäßig und erneuert
  sie automatisch. Refresh-Fehler und Retry-Verhalten müssen gegen diese
  konkrete SDK-Version getestet werden, insbesondere bei App-Start ohne Netz.
- Der gewählte SDK-Standardspeicher speichert die Session als JSON; eine
  zusätzliche Verschlüsselung ist nicht Bestandteil dieses Tickets. Der
  verbleibende Schutzbedarf gespeicherter Tokens und eine spätere Härtung sind
  zu dokumentieren. Backup-Ausschlüsse sind für die tatsächlich genutzte
  Android-Speicherdatei auf unterstützten Android-Versionen zu prüfen.
- Die vorhandene Registrierung kann bei abweichender Supabase-Konfiguration
  bereits eine Session erzeugen. Die Profilanzeige muss den tatsächlichen
  Session-Status berücksichtigen, ohne die bestehende Ergebnisanzeige der
  Registrierung zu unterlaufen.

### Finale Constraint-Liste mit Coverage-Status

- [covered] Registrierte und gegebenenfalls bestätigte Benutzer melden sich
  mit E-Mail und Passwort direkt bei Supabase an.
- [covered] Gültige Zugangsdaten führen zur Anmeldung; ungültige erzeugen einen
  sichtbaren Fehler und keinen angemeldeten Zustand.
- [covered] Session-Status und aktuelles, gültiges Access-Token stehen der
  späteren Networking-Schicht ohne fest codiertes Token zur Verfügung.
- [covered] Erfolgreicher Logout beendet die aktuelle Supabase-Geräte-Session
  und entfernt den lokalen Anmeldestatus.
- [covered] Die Session wird nach App-Neustart wiederhergestellt; nach Logout
  bleibt der Benutzer abgemeldet.
- [covered] Die Umsetzung baut auf Registrierung #2 auf und ermöglicht die
  anschließende Backend-Auth-Verifikation in #1.
- [covered] Geschützte Spring-Boot-Aufrufe, Passwort-Reset und Social Login
  bleiben außerhalb dieses Tickets.
- [covered] Die manuelle Abnahme prüft Login-Erfolg und -Fehler, Neustart,
  Logout und Token-Verfügbarkeit ohne Beer-API-Aufruf.
- [covered] Vorübergehend fehlgeschlagener Logout wird angezeigt und kann
  erneut versucht werden, ohne eine erfolgreiche Abmeldung vorzutäuschen.
- [covered] Bei vorübergehendem Refresh-Fehler ist ein erneuter Versuch möglich;
  abgelaufene Tokens werden nicht als gültig ausgegeben.
- [covered] Der SDK-Standardspeicher wird zunächst verwendet, Backup-Ausschluss
  und verbleibendes Risiko werden ausdrücklich behandelt.
- [covered] Berechnungen und beispielhafte Bierliste bleiben ohne Anmeldung
  zugänglich; der Profilbereich folgt dem Session-Status.
- [covered] Logout betrifft nur die aktuelle Geräte-Session.
