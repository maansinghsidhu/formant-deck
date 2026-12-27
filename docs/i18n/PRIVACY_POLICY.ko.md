# FormantDeck 개인정보 처리방침

**시행일:** 2026년 12월 27일  
**개발사:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)

FormantDeck은 **오프라인 우선** IPA 음성학 아틀라스, 청취 훈련 워크벤치 및 오디오 섀도잉 스튜디오로 설계되었습니다.

## 1. 로컬 오디오 및 학습 데이터
- 포먼트 합성, 최소 대립쌍 훈련 및 AB 루프 섀도잉 녹음은 기기 내에서 로컬로 처리됩니다.
- 훈련 진척도와 저장된 섀도잉 녹음은 기기의 비공개 Room 데이터베이스 및 DataStore 환경설정에 저장됩니다.

## 2. 마이크 권한 (`RECORD_AUDIO`)
- 마이크 권한은 섀도잉 스튜디오에서 **녹음하기**를 탭할 때만 요청됩니다.
- 녹음된 클립은 사용자가 명시적으로 **AI 코치**(Pro 등급)를 탭하여 발음 피드백을 받기 위해 단일 오디오 클립을 Firebase AI Logic을 통해 Google Gemini 2.5 Flash로 전송하는 경우를 제외하고 기기에 유지됩니다.

## 3. 선택적 클라우드 동기화 및 Google Play 결제
- Google 로그인 및 Cloud Firestore 동기화(`formant-deck-k58vg`)는 완전히 선택 사항이며 **Pro 및 동기화** 내에서 로그인할 때까지 비활성화됩니다.
- 구독 및 평생 이용권은 Google Play 결제를 통해 안전하게 처리됩니다.

## 4. 연락처 및 삭제 요청
- 이메일 문의: `maanindersinghsidhu@gmail.com` 또는 웹사이트 방문: `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#formant-deck`.
