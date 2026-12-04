# Brewers-Backend

## Überblick

Spring-Boot-Backend mit:

- Spring Web
- Spring Validation
- Spring Data JPA
- Spring Security + OAuth2 Resource Server
- PostgreSQL

## Sicherheit und Auth

- Endpunkte unter `/beers/**` sind authentifiziert.
- JWT-Validierung erfolgt über `spring.security.oauth2.resourceserver.jwt.issuer-uri`.
- Aktuell ist der Issuer in `application.yml` auf Supabase gesetzt.
- Der User-Kontext wird aus JWT `sub` gelesen und als `ownerId` für Datenzugriffe verwendet.

## API-Endpunkte

Basispfad: `/beers`

- `GET /beers` (optional: `q` Query-Parameter)
- `POST /beers`
- `PUT /beers`
- `DELETE /beers/{id}`

Bei nicht gefundenen Datensätzen liefert das Backend `404` mit `errorCode = BEER_NOT_FOUND`.

## Datenmodell (Beer)

`BeerEntity` enthält aktuell:

- `id: Long`
- `ownerId: String`
- `name: String`
- `type: String`
- `rating: Int`
- `createdAt: Instant`

## Konfiguration

In `application.yml`:

- `spring.datasource.url`: PostgreSQL-URL (Supabase-Host)
- `spring.datasource.username`: gesetzt
- `spring.datasource.password`: `${DB_PASSWORD}`
- `server.port`: `${SERVER_PORT:8081}`

Profile:

- `application-dev.yml`: `spring.jpa.hibernate.ddl-auto=update`
- `application-prod.yml`: `spring.jpa.hibernate.ddl-auto=validate`

## Lokal starten

```bash
cd backend
./gradlew bootRun
```

## Datenbank-Hinweis für bestehende Tabellen

Da das Backend nach `ownerId` filtert, muss die Spalte in `beers` vorhanden sein.

```sql
ALTER TABLE beers ADD COLUMN IF NOT EXISTS owner_id TEXT;
CREATE INDEX IF NOT EXISTS idx_beers_owner_id ON beers(owner_id);
```
