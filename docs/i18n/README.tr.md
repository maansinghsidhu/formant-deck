# FormantDeck (`com.northfield.formantdeck`)

**Editoryal IPA Ünlü Yamuğu & Akustik Gölgeleme Stüdyosu** Google Play için (`com.northfield.formantdeck`).

## Özellikler
- **İnteraktif IPA Akustik Atlası**: Sıkıştırılmamış sentetik fonem sesleriyle F1/F2 Hz koordinatlarını artikülatuar dil yüksekliğine ve geriliğine eşleyen 2D ünlü yamuğu kanvası.
- **Minimal Çift Kulak Eğitimi**: İngilizce, Romen ve Slav fonem kontrastları için akustik karışıklık analitiği içeren deterministik işitsel ayırt etme alıştırmaları.
- **Çift Parçalı AB-Döngü Gölgeleme**: Yan yana referans dalga formu oynatma, 0.6x–1.2x hız ayarı ve CSV dışa aktarma özellikli ses kaydedici.
- **Pro Katmanı**: Gemini 2.5 Flash çok modlu artikülasyon koçu, Anki JSON ve PDF dışa aktarma, isteğe bağlı çok cihazlı Firebase Firestore bulut senkronizasyonu.
- **Reklamsız & Çevrimdışı Öncelikli**: Zorunlu oturum açma duvarı olmadan %100 çevrimdışı çalışır.

## Mimari
- Yerel Kotlin, Jetpack Compose, Editoryal Fildişi & Terracotta paleti ile Material 3.
- R8 tam modu, Play Billing v8 ve 13 dil yerelleştirmesi ile Google Play tekli lezzet sürümü (`bundleRelease` / `assembleRelease`).

## Derleme Talimatları
```bash
./gradlew assembleDebug
```

## Gizlilik Politikası
[Gizlilik Politikası](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
