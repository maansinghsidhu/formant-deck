# Política de privacidad de FormantDeck

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (maanindersinghsidhu@gmail.com)

FormantDeck está diseñado como un atlas fonético IPA **sin conexión**, banco de trabajo de entrenamiento auditivo y estudio de sombra de audio.

## 1. Datos locales de audio y estudio
- La síntesis de formantes, las prácticas de pares mínimos y las grabaciones de sombra con bucle AB se procesan localmente en su dispositivo.
- El progreso de las prácticas y las tomas de sombra guardadas se almacenan en la base de datos Room privada de su dispositivo y en las preferencias de DataStore.

## 2. Permiso de micrófono (RECORD_AUDIO)
- Se solicita acceso al micrófono únicamente cuando pulsa **Grabar toma** en la pantalla de sombra.
- Los clips grabados permanecen en el dispositivo a menos que pulse explícitamente **AI Coach** (nivel Pro), que envía el clip de audio único a Google Gemini 2.5 Flash a través de Firebase AI Logic exclusivamente para devolver comentarios de pronunciación articulatoria.

## 3. Sincronización opcional en la nube y Google Play Billing
- Google Sign-In y la sincronización con Cloud Firestore (ormant-deck-k58vg) son estrictamente opcionales y están deshabilitados hasta que inicie sesión en **Pro y Sincronización**.
- Las suscripciones y desbloqueos vitalicios son procesados de forma segura por Google Play Billing.

## 4. Contacto y solicitudes de eliminación
- Envíe un correo a maanindersinghsidhu@gmail.com o visite https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck.
