# FormantDeck (com.northfield.formantdeck)

**Studio editoriale di trapezio vocalico IPA e shadowing acustico** per Google Play (com.northfield.formantdeck).

## Caratteristiche
- **Atlante acustico IPA interattivo**: Canvas 2D di trapezio formantico vocalico che mappa coordinate Hz F1/F2 all'altezza e all'arretramento della lingua con audio di fonemi sintetizzati non compressi.
- **Allenamento uditivo a coppie minime**: Esercizi di discriminazione uditiva deterministici per contrasti fonemici in inglese, lingue romanze e slave con analisi di confusione acustica.
- **Shadowing con loop AB a doppia traccia**: Registratore vocale con riproduzione della forma d'onda di riferimento affiancata, regolazione della velocità da 0.6x a 1.2x ed esportazione CSV.
- **Livello Pro**: Coach di articolazione multimodale Gemini 2.5 Flash, esportazione Anki JSON e PDF, e sincronizzazione cloud multi-dispositivo opzionale con Firebase Firestore.
- **Senza pubblicità e offline al 100%**: Funziona interamente offline senza alcun obbligo di accesso.

## Architettura
- Kotlin nativo, Jetpack Compose, Material 3 con tavolozza Editorial Ivory & Terracotta.
- Versione a singolo flavor per Google Play (undleRelease / ssembleRelease) con modalità completa R8, Play Billing v8 e localizzazione in 13 lingue.

## Istruzioni di compilazione
`ash
./gradlew assembleDebug
`

## Informativa sulla privacy
[Informativa sulla privacy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
