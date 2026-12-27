# FormantDeck (com.northfield.formantdeck)

**Google Play向けエディトリアルIPA母音台形＆音響シャドーイングスタジオ** (com.northfield.formantdeck)。

## 特徴
- **インタラクティブIPA音響アトラス**: 非圧縮で合成された音素音声を使用して、F1/F2 Hz座標を舌の高さと前後にマッピングする2D母音台形キャンバス。
- **最小対ペア耳トレーニング**: 音響混同分析付きの英語、ロマンス語、スラブ語の音素対立に対する決定的聴覚識別ドリル。
- **デュアルトラックABループシャドーイング**: サイドバイサイドの基準波形再生、0.6倍〜1.2倍の速度調整、CSVエクスポートを備えたボイスレコーダー。
- **Pro階層**: Gemini 2.5 Flashマルチモーダル調音コーチ、Anki JSON＆PDFエクスポート、およびFirebase Firestoreによるオプションのマルチデバイスクラウド同期。
- **広告なし＆オフラインファースト**: 必須のサインインウォールなしで100%オフラインで動作します。

## アーキテクチャ
- ネイティブKotlin、Jetpack Compose、Editorial Ivory & Terracottaパレットを備えたMaterial 3。
- R8フルモード、Play Billing v8、13言語ローカライズを備えたGoogle Play単一フレーバーリリース（undleRelease / ssembleRelease）。

## ビルド手順
`ash
./gradlew assembleDebug
`

## プライバシーポリシー
[プライバシーポリシー](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
