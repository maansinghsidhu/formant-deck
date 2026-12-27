# FormantDeck (com.northfield.formantdeck)

**Studio éditorial de trapèze vocalique IPA et de shadow-reading acoustique** pour Google Play (com.northfield.formantdeck).

## Fonctionnalités
- **Atlas acoustique IPA interactif** : Canevas 2D de trapèze de formants vocaliques mappant les coordonnées Hz F1/F2 à la hauteur et à l'antériorité de la langue avec audio de phonèmes synthétisés sans compression.
- **Entraînement auditif par paires minimales** : Exercices de discrimination auditive déterministes pour les contrastes phonémiques en anglais, langues romanes et slaves avec analyse de confusion acoustique.
- **Shadowing en boucle AB à double piste** : Enregistreur vocal avec lecture de forme d'onde de référence côte à côte, réglage de vitesse de 0.6x à 1.2x et export CSV.
- **Niveau Pro** : Coach d'articulation multimodal Gemini 2.5 Flash, export Anki JSON et PDF, et synchronisation cloud multi-appareils facultative avec Firebase Firestore.
- **Sans publicité et 100% hors-ligne** : Fonctionne entièrement hors-ligne sans connexion obligatoire.

## Architecture
- Kotlin natif, Jetpack Compose, Material 3 avec palette Editorial Ivory & Terracotta.
- Version à saveur unique pour Google Play (undleRelease / ssembleRelease) avec mode complet R8, Play Billing v8 et localisation en 13 langues.

## Instructions de compilation
`ash
./gradlew assembleDebug
`

## Politique de confidentialité
[Politique de confidentialité](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
