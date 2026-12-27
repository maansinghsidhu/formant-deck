# FormantDeck — Design Identity (`docs/DESIGN_IDENTITY.md`)

- **App Name:** FormantDeck (`com.northfield.formantdeck`)
- **Design Archetype:** **Editorial Linguistics Atlas**
- **UX Navigation Paradigm:** **Interactive Acoustic Trapezoid & Waveform Deck** — an immediate, single-surface workbench uniting the 2D IPA formant atlas, adaptive minimal-pair ear trainer, and dual-track AB-loop shadowing studio with zero login wall and zero ads.

## 1. Color System (Verified WCAG AA >= 4.5:1 Contrast)

### Light Theme — Editorial Ivory & Terracotta Ink
- `Background / Surface`: `#FBF7F0` (Editorial Ivory)
- `SurfaceContainerLow`: `#F6F0E5`
- `SurfaceContainer`: `#F1E9DA`
- `SurfaceContainerHigh`: `#EAE0CE`
- `OnSurface`: `#1E1A16` (Charcoal Ink — **16.19:1** on `#FBF7F0`)
- `OnSurfaceVariant`: `#574D44` (Warm Slate — **7.71:1** on `#FBF7F0`)
- `Primary`: `#B43C23` (Deep Terracotta Ink — **5.45:1** on `#FBF7F0`, **5.82:1** with `#FFFFFF`)
- `BrandAccent`: `#C84B31` (Terracotta Resonance Fill — **4.66:1** with `#FFFFFF`, used on acoustic trapezoid nodes & primary filled badges)
- `PrimaryContainer`: `#FFDBD3` / `OnPrimaryContainer`: `#400D03`
- `Secondary`: `#2D6A4F` (Botanical Formant Sage — **5.98:1** on `#FBF7F0`, **6.39:1** with `#FFFFFF`)
- `SecondaryContainer`: `#D2EFE0` / `OnSecondaryContainer`: `#0A3623`
- `Tertiary`: `#7C5800` (Brass Acoustic Marker) / `TertiaryContainer`: `#FFE09B`

### Dark Theme — Archival Obsidian & Warm Ember
- `Background / Surface`: `#151210` (Archival Obsidian)
- `SurfaceContainerLow`: `#1B1714`
- `SurfaceContainer`: `#221D1A`
- `SurfaceContainerHigh`: `#2C2521`
- `OnSurface`: `#F5EFE6` (Warm Vellum — **16.32:1** on `#151210`)
- `OnSurfaceVariant`: `#C8BEB3` (Muted Parchment — **10.19:1** on `#151210`)
- `Primary`: `#EB7458` (Warm Terracotta Ember — **6.37:1** on `#151210`)
- `OnPrimary`: `#3E0E04`
- `PrimaryContainer`: `#7D2614` / `OnPrimaryContainer`: `#FFDBD3`
- `Secondary`: `#6AC49B` (Luminous Sage — **8.87:1** on `#151210`)
- `OnSecondary`: `#003824`
- `SecondaryContainer`: `#154D35` / `OnSecondaryContainer`: `#C7F2DB`
- `Tertiary`: `#E6B84D` (Warm Brass)

### Dynamic Color Strategy
- Material You dynamic color is available as an **optional Settings toggle** (default `false`), preserving the unmistakable Editorial Linguistics Atlas identity out-of-the-box.

## 2. Typography Pairing & Tabular Numerals
- **Display & Phonetic Headers:** `Source Serif 4` (`Regular`, `SemiBold`) for IPA symbol cards, editorial section headers, and phonetic glosses.
- **UI Body, Controls & Metrics:** `Inter` (`Regular`, `Medium`, `SemiBold`, `Bold`).
- **Tabular Numerals (`fontFeatureSettings = "tnum"`):** Enforced on all formant frequencies (`F1/F2/F3 Hz`), ear-drill accuracy %, AB-loop millisecond markers (`00:00.42`), playback speed (`0.60× – 1.20×`), and Play Billing price labels.
- **150% Font Scale Resilience:** Flexible `FlowRow` / `weight(1f)` wrapping, `minHeight` instead of fixed `height` on cards/buttons, and scrollable modals ensure zero text clipping at `fontScale = 1.5f`.

## 3. Signature Interactive Compose `Canvas` Engine
1. **`VowelTrapezoidCanvas`:** Plots the classic asymmetric IPA vowel quadrilateral in acoustic `F1` (240–850 Hz, vertical tongue height) × `F2` (2400–650 Hz, horizontal tongue backness) space. Supports tapping any vowel node for immediate uncompressed formant synthesis + animated concentric resonance ripples, dragging an acoustic probe crosshair across the F1/F2 continuum with real-time Hz readout + haptic ticks (`HapticFeedbackType.TextHandleMove`), and overlaying user-recorded F1/F2 targets.
2. **`ShadowingWaveformCanvas`:** Dual-track waveform scrubber comparing the Reference Phoneme/Phrase amplitude envelope (top track, Terracotta) against the User Shadowing Take (bottom track, Sage) with draggable **A** and **B** loop boundary handles and smooth playhead progress.

## 4. Native Android Superpower
- **Quick Settings Tile (`ShadowingTileService`):** 1-tap tile in Android Quick Settings ("Shadow Recorder") that launches FormantDeck directly into the Shadowing Deck ready to record and loop.
- **Static App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for **IPA Vowel Atlas** and **Quick Shadow Deck**.

## 5. Accessibility & Edge-to-Edge Contract
- `enableEdgeToEdge()`, `WindowInsets.safeDrawing` / `navigationBarsPadding()` / `imePadding()`.
- Minimum `48.dp` touch targets on every button, chip, and scrubber handle.
- Explicit `contentDescription` on all icons and canvases, and `Modifier.semantics { testTagsAsResourceId = true }` on root containers.
