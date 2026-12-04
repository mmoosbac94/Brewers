# Brewers

Monorepo mit einer Android-App und einem Spring-Boot-Backend.

## Repository-Struktur

- `android/` Android-App (Jetpack Compose, Navigation Compose, Hilt)
- `backend/` Spring-Boot-Anwendung (Web, Validation, JPA, Security, OAuth2 Resource Server)
- `.github/skills/` Skill-Definitionen für Copilot-Agent-Workflows

## Aktueller Stand (Ist-Zustand)

### Android

- Kotlin + Jetpack Compose UI
- Typisierte Navigation über `@Serializable` Routen in `MainActivity`
- `BeerListViewModel` lädt aktuell eine feste Liste von Beispiel-Bieren (in-memory)
- Sign-up enthält aktuell eine TODO-Stelle für Registrierungslogik

### Backend

- Spring Boot mit PostgreSQL (Supabase-Host in `application.yml`)
- OAuth2 Resource Server mit JWT-Validierung via Supabase Issuer (`issuer-uri`)
- Endpunkte unter `/beers` sind authentifiziert
- Beer-Daten werden pro User über JWT-`sub` (`ownerId`) gescoped

## Skills für Copilot

Verfügbare Skills sind dokumentiert in:

- `.github/skills/README.md`

## Lokales Ausführen

### Backend starten

```bash
cd backend
./gradlew bootRun
```

### Android bauen

```bash
cd android
./gradlew :app:assembleDebug
```

## Relevante Konfigurationen im aktuellen Stand

- Backend erwartet `DB_PASSWORD` (siehe `backend/src/main/resources/application.yml`)
- Backend-Port: `SERVER_PORT` mit Default `8081`