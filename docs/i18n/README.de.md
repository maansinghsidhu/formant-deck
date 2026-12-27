# FormantDeck (com.northfield.formantdeck)

**Editorielles IPA-Vokaltrapez- und Akustik-Shadowing-Studio** für Google Play (com.northfield.formantdeck).

## Funktionen
- **Interaktiver IPA-Akustikatlas**: 2D-Vokaltrapez-Leinwand, die F1/F2-Hz-Koordinaten auf Zungenhöhe und -rückseitigkeit abbildet, mit unkomprimiertem, synthetisiertem Phonemaudio.
- **Minimalpaartraining**: Deterministische Hördiskriminationübungen für englische, romanische und slawische Phonemkontraste mit akustischen Verwechslungsanalysen.
- **Dual-Track-AB-Loop-Shadowing**: Sprachrekorder mit nebeneinander liegender Referenzwellenform-Wiedergabe, 0.6x–1.2x Geschwindigkeitsanpassung und CSV-Export.
- **Pro-Stufe**: Multimodaler Artikulationscoach von Gemini 2.5 Flash, Anki-JSON- und PDF-Export sowie optionaler geräteübergreifender Cloud-Sync mit Firebase Firestore.
- **Keine Werbung & Offline-First**: Funktioniert 100 % offline ohne obligatorischen Anmeldezwang.

## Architektur
- Krypto/Natives Kotlin, Jetpack Compose, Material 3 mit Editorial Ivory & Terracotta Palette.
- Single-Flavor-Release für Google Play (undleRelease / ssembleRelease) mit R8-Vollmodus, Play Billing v8 und Lokalisierung in 13 Sprachen.

## Build-Anleitung
`ash
./gradlew assembleDebug
`

## Datenschutzrichtlinie
[Datenschutzrichtlinie](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
