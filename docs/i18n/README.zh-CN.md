# FormantDeck (`com.northfield.formantdeck`)

**编辑版 IPA 元音梯形图与声学跟读工作室**，适用于 Google Play (`com.northfield.formantdeck`)。

## 功能特性
- **交互式 IPA 声学图集**：二维元音梯形图画布，将 F1/F2 Hz 坐标映射到调音舌位高低与前后，并提供未压缩的合成音素音频。
- **最小对立体听力训练**：针对英语、罗曼语和斯拉夫语音素对比的确定性听觉辨别训练与声学混淆分析。
- **双轨 AB 循环跟读**：语音录音机，支持并排参考波形播放、0.6x–1.2x 速度调节及 CSV 导出。
- **专业版 (Pro)**：Gemini 2.5 Flash 多模态发音教练、Anki JSON 与 PDF 导出，以及可选的多设备 Firebase Firestore 云同步。
- **零广告与离线优先**：100% 离线运行，无强制登录门槛。

## 架构
- 原生 Kotlin、Jetpack Compose、Material 3，采用编辑版象牙白与陶土色配色方案。
- Google Play 单渠道发布 (`bundleRelease` / `assembleRelease`)，启用 R8 全模式、Play Billing v8 及 13 语言本地化。

## 构建说明
```bash
./gradlew assembleDebug
```

## 隐私政策
[隐私政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
