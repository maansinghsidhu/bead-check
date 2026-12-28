# 개인정보 처리방침 — BeadCheck

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** maanindersinghsidhu@gmail.com

## 1. 오프라인 우선 아키텍처

BeadCheck의 핵심 용접 파라미터 매트릭스, 인터랙티브 비드 단면 시각화 도구, 결함 가이드 및 로컬 레시피 저장소는 계정이나 인터넷 연결 없이 기기에서 100% 오프라인으로 작동합니다.

## 2. 카메라 및 사진 접근 권한

- `android.permission.CAMERA` 및 갤러리 사진 선택 권한은 Pro AI 비드 크리틱을 위해 용접 비드 사진을 촬영하거나 선택할 때만 사용됩니다.
- 라이브 Gemini 2.5 Flash 크리틱 (Pro)을 사용할 때, 선택한 용접 사진과 활성 용접 파라미터는 진단 결과를 생성할 목적으로만 Firebase AI Logic에 안전하게 전송되며 광고 목적으로 판매되거나 사용되지 않습니다.

## 3. 선택적 계정 및 클라우드 동기화

- Google 로그인 (Android Credential Manager 및 Firebase Authentication을 통한 방식)은 엄격히 선택사항입니다.
- 로그인하여 장비 동기화를 활성화하면, 용접기 프로필, 용접 레시피 및 비드 감사가 멀티 디바이스 백업 목적으로만 Cloud Firestore 내의 격리된 사용자 경로 (`fleet-04-maani` / `bead-check`)에 저장됩니다.

## 4. 구독 및 결제

인앱 구매 (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`)는 Google Play Billing을 통해 처리됩니다. Northfield Software LTD는 결제 카드 번호를 수집하거나 저장하지 않습니다.

## 5. 데이터 삭제 및 요청

앱 내에서 언제든지 로그아웃하거나 저장된 레시피 및 용접기를 삭제할 수 있으며, 클라우드에 동기화된 레코드의 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.
