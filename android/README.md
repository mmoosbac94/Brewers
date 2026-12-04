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
- `minSdk`: 24
- `targetSdk`: 35
- Java/Kotlin Toolchain: Java 17

## Aktueller Funktionsstand

- Bottom-Navigation mit drei Bereichen:
	- Berechnungen
	- Verkostung
	- Profil
- Beer-Liste wird aktuell in `BeerListViewModel` aus statischen Beispieldaten geladen
- Profil- und Sign-up-Flows sind UI-seitig vorhanden
- In `SignUpViewModel` ist die eigentliche Registrierungslogik aktuell noch als `TODO` markiert

## Bauen und Testen

```bash
cd android
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

## Hinweise

- Internet-Berechtigung ist im Manifest gesetzt (`android.permission.INTERNET`).
- Weitere agentbezogene Android-Skills sind zentral dokumentiert unter `.github/skills/README.md`.
