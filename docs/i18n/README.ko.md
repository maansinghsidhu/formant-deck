# FormantDeck (`com.northfield.formantdeck`)

**에디토리얼 IPA 모음 사다리꼴 및 어쿠스틱 섀도잉 스튜디오** (Google Play: `com.northfield.formantdeck`).

## 주요 기능
- **인터랙티브 IPA 어쿠스틱 아틀라스**: F1/F2 Hz 좌표를 조음 혀의 높이 및 전후방 위치에 매핑하고 무압축 합성 음성 오디오를 제공하는 2D 모음 사다리꼴 캔버스.
- **최소 대립쌍 청취 훈련**: 영어, 로망스어, 슬라브어 음소 대립을 위한 결정론적 청각 변별 훈련 및 음향 혼동 분석.
- **듀얼 트랙 AB 루프 섀도잉**: 나란히 배치된 원본 파형 재생, 0.6배속~1.2배속 조절, CSV 내보내기를 지원하는 음성 녹음기.
- **Pro 등급**: Gemini 2.5 Flash 멀티모달 조음 코치, Anki JSON 및 PDF 내보내기, 선택적 멀티 디바이스 Firebase Firestore 클라우드 동기화.
- **광고 없음 & 오프라인 우선**: 필수 로그인 벽 없이 100% 오프라인에서 작동합니다.

## 아키텍처
- 네이티브 Kotlin, Jetpack Compose, 에디토리얼 아이보리 및 테라코타 팔레트 기반 Material 3.
- R8 전체 모드, Play Billing v8 및 13개 언어 지역화가 적용된 Google Play 단일 빌드 플레이버 (`bundleRelease` / `assembleRelease`).

## 빌드 방법
```bash
./gradlew assembleDebug
```

## 개인정보 처리방침
[개인정보 처리방침](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck)
