# FormantDeck (`com.northfield.formantdeck`)

**संपादकीय IPA स्वर ट्रेपेज़ॉइड और ध्वनिक शैडोइंग स्टूडियो** Google Play के लिए (`com.northfield.formantdeck`).

## विशेषताएं
- **इंटरैक्टिव IPA ध्वनिक एटलस**: F1/F2 Hz निर्देशांक को जीभ की ऊँचाई और पीछेपन से जोड़ने वाला 2D स्वर ट्रेपेज़ॉइड कैनवास जिसमें असंपीड़ित सिंथेटिक ऑडियो है।
- **न्यूनतम-जोड़ी कान प्रशिक्षण**: अंग्रेजी, रोमांस और स्लाविक स्वनिम विरोध के लिए श्रवण भेद अभ्यास और ध्वनिक भ्रम विश्लेषण।
- **डुअल-ट्रैक एबी-लूप शैडोइंग**: साइड-बाय-साइड संदर्भ वेवफ़ॉर्म प्लेबैक, 0.6x–1.2x गति समायोजन और CSV निर्यात के साथ ध्वनि रिकॉर्डर।
- **प्रो टियर**: Gemini 2.5 Flash मल्टीमॉडल उच्चारण कोच, Anki JSON और PDF निर्यात, और वैकल्पिक मल्टी-डिवाइस Firebase Firestore क्लाउड सिंक।
- **शून्य विज्ञापन और ऑफ़लाइन प्रथम**: शून्य अनिवार्य साइन-इन दीवार के साथ 100% ऑफ़लाइन काम करता है।

## आर्किटेक्चर
- मूल Kotlin, Jetpack Compose, Editorial Ivory & Terracotta पैलेट के साथ Material 3.
- R8 पूर्ण मोड, Play Billing v8 और 13-भाषा स्थानीयकरण के साथ Google Play एकल-फ्लेवर रिलीज़ (`bundleRelease` / `assembleRelease`).

## निर्माण निर्देश
```bash
./gradlew assembleDebug
```

## गोपनीयता नीति
[गोपनीयता नीति](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
