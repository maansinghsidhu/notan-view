# NotanView 개인정보 처리방침

**시행일:** 2026년 12월 28일  
**개발자:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**주소:** 89 Queens Head Road, Birmingham, UK

## 1. 오프라인 우선 및 최소 권한
NotanView는 광고 및 제3자 광고 추적기 없이 100% 오프라인으로 작동하도록 설계되었습니다.
- **카메라 (`android.permission.CAMERA`):** 기기 내에서 실시간 휘도 명도 맵을 렌더링하고 로컬 필드 스터디를 캡처하는 데 엄격하게 사용됩니다. 원본 카메라 프레임은 사용자의 명시적인 작업 없이 업로드되지 않습니다.
- **로컬 저장소:** 캡처된 스터디, 안료 팔레트 카드, 환경설정은 Room 및 DataStore를 사용하여 기기에 로컬로 저장됩니다.

## 2. 선택적 클라우드 동기화 및 AI 비평 (Pro)
- **선택적 Google 로그인:** 로그인은 필수가 아닙니다. 설정에서 클라우드 스케치북 동기화를 활성화하기로 선택한 경우, Firebase 인증 (`notan-view-35949`) 및 Cloud Firestore (`notan-view`)는 사용자의 비공개 사용자 문서 아래에 사용자의 스터디 메타데이터와 안료 노트만 저장합니다.
- **AI 명도 비평 (Firebase AI Logic을 통한 Gemini 2.5 Flash):** *명도 덩어리 분석 (AI)*을 명시적으로 탭하면 비평 생성을 위해 선택된 스터디 썸네일과 값 분포 지표만 전송됩니다.
- **Google Play 결제:** 인앱 구매 및 구독은 Google Play Billing을 통해서만 처리됩니다.

## 3. 데이터 삭제 및 연락처
앱 내에서 개별 스터디와 안료 카드를 직접 삭제하거나, 언제든지 로그아웃하거나, `support@northfieldsoftware.co.uk`으로 연락하여 클라우드 레코드 삭제를 요청할 수 있습니다.
