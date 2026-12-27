# FormantDeck (`com.northfield.formantdeck`)

**Studio Trapesium Vokal IPA Editorial & Shadowing Akustik** untuk Google Play (`com.northfield.formantdeck`).

## Fitur
- **Atlas Akustik IPA Interaktif**: Kanvas trapesium vokal 2D yang memetakan koordinat F1/F2 Hz ke ketinggian dan kebelakang lidah artikulatoris dengan audio fonem sintetis tanpa kompresi.
- **Pelatihan Telinga Pasangan Minimal**: Latihan diskriminasi pendengaran deterministik untuk kontras fonem Bahasa Inggris, Roman, dan Slavia dengan analitik kebingungan akustik.
- **Shadowing AB-Loop Jalur Ganda**: Perekeream suara dengan pemutaran bentuk gelombang referensi berdampingan, penyesuaian kecepatan 0.6x–1.2x, dan ekspor CSV.
- **Tingkat Pro**: Pelatih artikulasi multimodal Gemini 2.5 Flash, ekspor Anki JSON & PDF, serta sinkronisasi awan Firebase Firestore multi-perangkat opsional.
- **Tanpa Iklan & Utamakan Offline**: Bekerja 100% offline tanpa dinding masuk wajib.

## Arsitektur
- Kotlin asli, Jetpack Compose, Material 3 dengan palet Editorial Ivory & Terracotta.
- Rilis satu-rasa Google Play (`bundleRelease` / `assembleRelease`) dengan mode penuh R8, Play Billing v8, dan lokalisasi 13 bahasa.

## Petunjuk Build
```bash
./gradlew assembleDebug
```

## Kebijakan Privasi
[Kebijakan Privasi](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
