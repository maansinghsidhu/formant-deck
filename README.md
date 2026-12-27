# FormantDeck (`com.northfield.formantdeck`)

**Editorial IPA Vowel Trapezoid & Acoustic Shadowing Studio** for Google Play (`com.northfield.formantdeck`).

## Features
- **Interactive IPA Acoustic Atlas**: 2D vowel formant trapezoid canvas mapping F1/F2 Hz coordinates to articulatory tongue height and backness with uncompressed synthesized phoneme audio.
- **Minimal-Pair Ear Training**: Deterministic auditory discrimination drills for English, Romance, and Slavic phoneme contrasts with acoustic confusion analytics.
- **Dual-Track AB-Loop Shadowing**: Voice recorder with side-by-side reference waveform playback, 0.6x–1.2x speed adjustment, and CSV export.
- **Pro Tier**: Gemini 2.5 Flash multimodal articulation coach, Anki JSON & PDF export, and optional multi-device Firebase Firestore cloud sync.
- **Zero Ads & Offline First**: Works 100% offline with zero mandatory sign-in wall.

## Architecture
- Native Kotlin, Jetpack Compose, Material 3 with Editorial Ivory & Terracotta palette.
- Google Play single-flavor release (`bundleRelease` / `assembleRelease`) with R8 full mode, Play Billing v8, and 13-language localization.

## Build Instructions
```bash
./gradlew assembleDebug
```

## Privacy Policy
[Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
