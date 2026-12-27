# FormantDeck (com.northfield.formantdeck)

**Estúdio editorial de trapézio vocálico IPA e shadowing acústico** para o Google Play (com.northfield.formantdeck).

## Recursos
- **Atlas acústico IPA interativo**: Tela 2D de trapézio de formantes vocálicos mapeando coordenadas Hz de F1/F2 à altura e anterioridade/posterioridade da língua com áudio de fonemas sintetizados sem compactação.
- **Treinamento auditivo de pares mínimos**: Exercícios determinísticos de discriminação auditiva para contrastes fonêmicos em inglês, línguas românicas e eslavas com análises de confusão acústica.
- **Shadowing com loop AB de trilha dupla**: Gravador de voz com reprodução de forma de onda de referência lado a lado, ajuste de velocidade de 0.6x a 1.2x e exportação CSV.
- **Nível Pro**: Treinador de articulação multimodal Gemini 2.5 Flash, exportação de Anki JSON e PDF, e sincronização opcional em nuvem multi-dispositivo com Firebase Firestore.
- **Sem anúncios e funcionamento offline**: Funciona 100% offline, sem exigência obrigatória de login.

## Arquitetura
- Kotlin nativo, Jetpack Compose, Material 3 com paleta Editorial Ivory & Terracotta.
- Versão de sabor único para o Google Play (undleRelease / ssembleRelease) com modo completo R8, Play Billing v8 e localização em 13 idiomas.

## Instruções de Compilação
`ash
./gradlew assembleDebug
`

## Política de Privacidade
[Política de Privacidade](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
