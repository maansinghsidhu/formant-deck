# FormantDeck Gizlilik Politikası

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)

FormantDeck, **çevrimdışı öncelikli** bir IPA fonetik atlası, kulak eğitimi çalışma masası ve ses gölgeleme stüdyosu olarak tasarlanmıştır.

## 1. Yerel Ses ve Çalışma Verileri
- Formant sentezi, minimal çift alıştırmaları ve AB-döngü gölgeleme kayıtları cihazınızda yerel olarak işlenir.
- Alıştırma ilerlemesi ve kaydedilen gölgeleme çekimleri cihazınızın özel Room veritabanında ve DataStore tercihlerinde saklanır.

## 2. Mikrofon İzni (`RECORD_AUDIO`)
- Mikrofon erişimi yalnızca Gölgeleme Desteği'nde **Kaydı Başlat** öğesine dokunduğunuzda istenir.
- Kaydedilen klipler, yalnızca artikülasyon telaffuz geri bildirimi döndürmek amacıyla Firebase AI Logic aracılığıyla tek bir ses klibini Google Gemini 2.5 Flash'a gönderen **AI Koçu** (Pro katmanı) öğesine açıkça dokunmadığınız sürece cihazda kalır.

## 3. İsteğe Bağlı Bulut Senkronizasyonu & Google Play Faturalandırma
- Google ile Oturum Açma ve Cloud Firestore senkronizasyonu (`com.northfield.formantdeck` / `formant-deck-k58vg`) tamamen isteğe bağlıdır ve siz **Pro ve Senkronizasyon** içinde oturum açana kadar devre dışıdır.
- Abonelikler ve ömür boyu kilit açma işlemleri Google Play Faturalandırma tarafından güvenli bir şekilde işlenir.

## 4. İletişim ve Silme Talepleri
- E-posta: `maanindersinghsidhu@gmail.com` veya ziyaret edin: `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck`.
