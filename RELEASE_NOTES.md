# Vitreo Island 0.10.21 — Vitreo Launcher + Dynamic Island (단일 APK)

Vitreo Launcher (MIT)와 Dynamic Island for Android (MIT) 엔진을 하나의 APK로 합친 커뮤니티 빌드입니다.

## 이번 버전의 커스텀 기능
- **볼륨 조절 바**: 볼륨 버튼을 누르면 상단 아일랜드에 아이콘·게이지·%가 접힌 알약으로 표시되고, 탭하면 드래그 가능한 슬라이더와 Mute/Unmute·Done 버튼이 있는 카드가 펼쳐집니다.
- **🎧 워치·버즈 연결 팝업 (에어팟 스타일)**: Galaxy Buds / Galaxy Watch / 스피커가 블루투스로 연결되면 이름·타입별 아이콘·펄스 링 애니메이션·배터리 게이지를 보여주는 카드가 펼쳐집니다.
- **Try it 테스트 칩**: Vitreo **Settings → Dynamic Island**와 Dynamic Island 엔진의 **Island 탭 → Try it**에서 Volume bar / Galaxy Buds / Galaxy Watch를 실제 기기 연결 없이 바로 테스트할 수 있습니다.

## 설치 후 설정
1. APK를 설치합니다. (이 빌드는 커뮤니티 공개 키로 서명되어 있습니다.)
2. 홈 앱으로 설정: 설정 → 애플리케이션 → 기본 앱 → 홈 앱 → **Vitreo**.
3. Dynamic Island 엔진 켜기: 설정 → 애플리케이션 → **Vitreo** → 오른쪽 위 ⋮ → **제한된 설정 허용** (Android 13+에서 스위치가 회색일 때) → 설정 → 접근성 → 다운로드한 앱 → **Vitreo Dynamic Island** 켜기.
4. 알림·미디어를 아일랜드에 표시하려면 알림 접근도 허용하고, 버즈/워치 이름·배터리를 보려면 근처 기기(Bluetooth) 권한을 허용하세요.
5. 홈에서 오른쪽으로 스와이프 → 톱니바퀴 → **Dynamic Island**에서 Volume bar / Galaxy Buds / Galaxy Watch **Try it** 칩으로 바로 확인할 수 있습니다.

## 개인정보
- 광고·추적기·계정 없음. Dynamic Island 엔진은 네트워크 코드가 없고 완전히 오프라인으로 기기 안에서만 동작합니다.
- Vitreo 런처 본연의 기능(Today RSS 뉴스, GitHub 릴리스 업데이트 확인)을 위해 기존 INTERNET 권한은 유지되며, 아일랜드 쪽에서는 사용하지 않습니다.

## 포함된 오픈소스
- [sPROFFEs/vitreo-launcher](https://github.com/sPROFFEs/vitreo-launcher) — MIT, Copyright (c) 2026 Vitreo contributors
- [ajitpal/dynamic-island-android](https://github.com/ajitpal/dynamic-island-android) — MIT, Copyright (c) 2026 Ajit Kumar Pal (저장소의 island-engine/, module-sdk/ 모듈)
