# FormantDeck (`formant-deck`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #22 of 150 (Wave 1 · Position #22/30)
- **Package ID:** `com.northfield.formantdeck`
- **Google Play Title (`<= 30` chars):** `FormantDeck: IPA & Ear Drill`
- **Cluster & Pillar:** `C1` — STEM, Licensing Exams, Chess, Aviation & Deep-Skill Mastery Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `formant-deck-k58vg`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `formant-deck`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Interactive IPA formant atlas, minimal-pair & shadowing studio
- **Competitor Gap Verified:** Play Store IPA charts trigger full-screen interstitial ads on phoneme taps, ship low-bitrate audio where minimal pairs like /ɪ/ vs /iː/ sound identical, lock offline phoneme dictionaries behind paywalls, and lack combined AB-loop shadowing decks.
- **Primary ASO Keyword:** `ipa pronunciation trainer`
- **Secondary ASO Keywords:** `vowel formant chart android`, `minimal pair ear training`, `audio shadowing language loop`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Interactive Acoustic Trapezoid & Waveform Deck**
- **Design Archetype:** Editorial Linguistics Atlas
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FBF7F0` · Dark Surface: `#151210`
  - Primary Accent: `#C84B31` · Secondary Accent: `#2D6A4F`
- **Typography Pairing:** Source Serif 4 + Inter (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive 2D IPA vowel-formant trapezoid canvas (F1/F2 space) paired with dual-track AB-loop shadowing waveform scrubber
- **Native Android Superpower:** Quick Settings Tile for Instant 1-Tap Pronunciation Shadowing Recorder
- **Permissions Policy:** `android.permission.RECORD_AUDIO`

## 3. Core Pure-Kotlin Domain Engine
Kotlin acoustic-phonetics engine mapping 2D IPA vowel coordinates (F1/F2 Hz to articulatory tongue height/backness), deterministic minimal-pair quiz scheduler, and Android AudioTrack/MediaCodec AB-loop shadowing player with speed-preserving 0.6x-1.2x playback and waveform amplitude envelopes.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline interactive IPA consonant & vowel-formant chart with crisp uncompressed native phoneme audio and zero ads
- Complete minimal-pair ear discrimination drills across core English/Romance/Slavic contrasts
- Single-deck AB-loop audio shadowing recorder with side-by-side waveform playback
- Plain-text IPA transcription & drill accuracy CSV share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`formantdeck_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`formantdeck_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`formantdeck_pro_lifetime`): `$54.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) multimodal audio pronunciation & tongue-placement feedback coach
- Multi-device cloud sync for custom shadowing audio decks & drill mastery via Firebase Auth + Firestore
- Exportable ZIP/Anki-compatible minimal-pair audio + IPA flashcard bundles & PDF progress sheet
- Unlimited multi-language shadowing decks & acoustic confusion-matrix analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  gemini-2.5-flash multimodal audio phoneme evaluator that analyzes a recorded user shadowing clip alongside target IPA transcription and returns structured JSON articulatory adjustments (tongue height, lip rounding, voicing).
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/shadowing_decks`, `users/{uid}/ipa_drill_progress`, `users/{uid}/custom_minimal_pairs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-explore-ipa-vowel-trapezoid-audio.yaml`
- `.maestro/02-run-minimal-pair-ear-drill.yaml`
- `.maestro/03-record-shadowing-loop-and-export.yaml`
