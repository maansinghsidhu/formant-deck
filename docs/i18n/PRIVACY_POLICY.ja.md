# FormantDeck プライバシーポリシー

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (maanindersinghsidhu@gmail.com)

FormantDeckは、**オフラインファースト**のIPA音声アトラス、耳トレーニングワークベンチ、音声シャドーイングスタジオとして設計されています。

## 1. ローカル音声および学習データ
- フォルマント合成、最小対ドリル、ABループシャドーイングの録音は、お使いのデバイス上でローカルに処理されます。
- ドリル進捗および保存されたシャドーイングテイクは、デバイスのプライベートRoomデータベースおよびDataStoreプリファレンスに保存されます。

## 2. マイクの許可 (RECORD_AUDIO)
- マイクへのアクセスは、シャドーイング画面で**テイクを録音**をタップしたときにのみ要求されます。
- 録音されたクリップは、**AI Coach**（Pro階層）を明示的にタップしない限りデバイス上に保持されます。AI Coachをタップすると、調音発音フィードバックを返すためだけに、Firebase AI Logic経由で単一の音声クリップがGoogle Gemini 2.5 Flashに送信されます。

## 3. オプションのクラウド同期とGoogle Play Billing
- GoogleサインインおよびCloud Firestore同期（ormant-deck-k58vg）は完全にオプションであり、**Proと同期**内でサインインするまで無効になっています。
- サブスクリプションおよび買い切り版のアンロックは、Google Play Billingによって安全に処理されます。

## 4. 連絡先および削除リクエスト
- maanindersinghsidhu@gmail.com までメールを送信するか、https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck をご覧ください。
