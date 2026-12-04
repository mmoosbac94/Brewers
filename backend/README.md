# Brewers-Backend

## Minimal Supabase Auth Setup

Dieses Backend erwartet für `/beers/**` ein Supabase Access Token im Header:

`Authorization: Bearer <access_token>`

Die mobile App authentifiziert sich direkt bei Supabase Auth:

1. `signUpNewUser` (E-Mail + Passwort)
2. `signInWithEmail` (E-Mail + Passwort)
3. Access Token an dieses Backend senden

Das Backend validiert das JWT über Supabase Issuer/JWKS und verwendet `sub` als User-ID.  
Alle Beer-Operationen sind auf Datensätze mit passender `ownerId` begrenzt.

## Environment

- `SUPABASE_ISSUER` (z. B. `https://<project-ref>.supabase.co/auth/v1`)

## Datenbank-Hinweis (beers.owner_id)

Für User-Scoping braucht die Tabelle `beers` eine `owner_id` Spalte:

```sql
ALTER TABLE beers ADD COLUMN IF NOT EXISTS owner_id TEXT;
CREATE INDEX IF NOT EXISTS idx_beers_owner_id ON beers(owner_id);
```

Alte Datensätze ohne `owner_id` bleiben ungebunden und werden im neuen Flow nicht mehr ausgeliefert.  
Wenn alle Bestandsdaten sauber einem User zugeordnet sind, kannst du `owner_id` später per Migration auf `NOT NULL` härten.
