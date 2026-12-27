# FormantDeck (com.northfield.formantdeck)

**Estudio editorial de trapecio vocálico IPA y sombra acústica** para Google Play (com.northfield.formantdeck).

## Características
- **Atlas acústico IPA interactivo**: Lienzo 2D de trapecio de formantes vocálicos que mapea coordenadas Hz de F1/F2 a la altura y posterioridad de la lengua con audio de fonemas sintetizados sin compresión.
- **Entrenamiento auditivo de pares mínimos**: Pruebas deterministas de discriminación auditiva para contrastes fonémicos en inglés, lenguas romances y eslavas con análisis de confusión acústica.
- **Sombra de bucle AB de doble pista**: Grabadora de voz con reproducción de forma de onda de referencia lado a lado, ajuste de velocidad de 0.6x a 1.2x y exportación CSV.
- **Nivel Pro**: Entrenador de articulación multimodal Gemini 2.5 Flash, exportación a Anki JSON y PDF, y sincronización opcional en la nube multi-dispositivo con Firebase Firestore.
- **Sin anuncios y 100% sin conexión**: Funciona 100% sin conexión sin necesidad obligatoria de iniciar sesión.

## Arquitectura
- Kotlin nativo, Jetpack Compose, Material 3 con paleta Editorial Ivory & Terracotta.
- Versión de sabor único para Google Play (undleRelease / ssembleRelease) con modo completo R8, Play Billing v8 y localización en 13 idiomas.

## Instrucciones de compilación
`ash
./gradlew assembleDebug
`

## Política de privacidad
[Política de privacidad](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
