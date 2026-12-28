# BeadCheck: 용접 조건 &amp; 크리틱 (`com.northfield.beadcheck`)

**BeadCheck**는 Kotlin과 Jetpack Compose로 제작된 상용 오프라인 우선 Android 용접 파라미터 계산기, 인터랙티브 비드 단면 시각화 도구 및 AI 용접 비드 결함 크리틱 앱입니다.

## 주요 기능

- **2축 파라미터 매트릭스 (무료, 100% 오프라인):** 연강, 스테인리스, 알루미늄을 대상으로 `24 ga` (`0.6 mm`)부터 `1/2"` (`12.7 mm`)까지 MIG (GMAW), TIG (GTAW), 피복아크 (SMAW 6010/6011/6013/7018), 플럭스 코어 (FCAW) 설정을 다이얼 조정.
- **라이브 비드 단면 프로파일 캔버스:** 전압 트림, 와이어 속도/전류 트림, 용접 속도를 조절하여 비드 높이, 루트 용입, 열영향부 (HAZ), 언더컷, 스패터 위험을 실시간 시각화.
- **오프라인 결함 원인 가이드:** 기포, 언더컷, 콜드 랩, 번스루, 텅스텐 혼입, 스패터에 대한 단계별 수정 다이얼 지침.
- **장갑 모드 &amp; Glance 위젯:** 커다란 `56dp+` 장갑용 터치 타겟, 모노스페이스 텔레메트리 판독, 홈 화면 Glance 위젯.
- **BeadCheck Pro (Play Billing v8):**
  - Gemini 2.5 Flash 멀티모달 비드 사진 크리틱 및 원탭 `+/- 전압·와이어·가스` 다이얼 조절.
  - 인쇄 가능한 WPS PDF 카드.
  - 무제한 다중 장비 프로필 &amp; 비드 감사 기록.
  - 선택적 Google 로그인 &amp; 멀티테넌트 Cloud Firestore 샵 백업.

## 지원 &amp; 법적 고지

- **개발사:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
- **개인정보 처리방침:** [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)
