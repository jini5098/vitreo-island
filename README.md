# Vitreo Island — Vitreo Launcher + custom Dynamic Island (single APK)

**이 빌드는 두 MIT 오픈소스 프로젝트를 하나의 APK로 합친 커뮤니티 통합 버전입니다.**

- Home 런처: [sPROFFEs/vitreo-launcher](https://github.com/sPROFFEs/vitreo-launcher) (MIT, Copyright (c) 2026 Vitreo contributors)
- Dynamic Island 엔진: [ajitpal/dynamic-island-android](https://github.com/ajitpal/dynamic-island-android) (MIT, Copyright (c) 2026 Ajit Kumar Pal) — `island-engine/`, `module-sdk/` 모듈로 내장

## 추가된 커스텀 기능 (Vitreo → Settings → Dynamic Island)

1. **볼륨 조절 바** — 볼륨 버튼을 누르면 상단 아일랜드에 아이콘·게이지·%가 접힌 알약으로 나타나고, 탭하면 손가락으로 드래그하는 인터랙티브 슬라이더와 음소거(Unmute/Mute) 버튼이 있는 카드가 펼쳐집니다. (`VOLUME_CHANGED_ACTION` + `Settings.System` 콘텐츠 옵저버 폴백)
2. **🎧 워치·버즈 연결 팝업 (에어팟 스타일)** — Galaxy Buds / Galaxy Watch / 스피커가 블루투스로 연결되면 아일랜드가 부드럽게 펼쳐지며 기기 이름, 타입별 아이콘(이어버드/워치/스피커), 펄스 링 애니메이션, 배터리 잔량 게이지를 보여줍니다. (`ACTION_ACL_CONNECTED`, A2DP/Headset 연결 이벤트, `BATTERY_LEVEL_CHANGED`)
3. **Try it 테스트 칩** — Settings → Dynamic Island의 **Try it · Dynamic Island Engine** 에서 `🔊 Try volume bar`, `🎧 Try Galaxy Buds popup`, `⌚ Try Galaxy Watch popup`을 눌러 실제 볼륨 변경·기기 연결 없이 바로 확인할 수 있습니다. Dynamic Island 엔진 앱 내부의 **Island 탭 → Try it**에도 같은 칩이 있습니다.

## 개인정보 · 권한

- 광고·추적기·계정 없음. Dynamic Island 엔진(`island-engine`, `module-sdk`)에는 네트워크 코드가 전혀 없고 모든 처리는 기기 안에서만 오프라인으로 동작합니다.
- Vitreo 런처가 원래 쓰던 `INTERNET` 권한은 Today 뉴스(RSS)와 GitHub 릴리스 업데이트 확인을 위해 그대로 유지됩니다. 아일랜드 쪽은 이 권한을 사용하지 않습니다.
- Dynamic Island 엔진은 상태바 위에 그리기 위해 **접근성 서비스**(`Vitreo Dynamic Island`), 알림/미디어 표시를 위해 **알림 접근**, 기기 이름·배터리 표시를 위해 **근처 기기(Bluetooth) 권한**을 선택적으로 사용합니다.
- Android 13+에서 파일로 설치한 APK의 접근성/알림 스위치가 회색이면: **설정 → 애플리케이션 → Vitreo → 오른쪽 위 ⋮ → 제한된 설정 허용** 후 다시 켜세요.

**APK 다운로드:** [Releases](../../releases/latest) (`Vitreo-Island-*.apk`)

---

# Vitreo Launcher

An Android launcher with iOS-inspired glass, an iOS 16 Classic style and a
Cyberpunk HUD. Android 12+, English interface, no accounts, ads or analytics.
Google Play services, root and accessibility services are not required.

**[Download the signed APK](https://github.com/sPROFFEs/vitreo-launcher/releases/latest)**
· [User guide](docs/guide/GETTING_STARTED.md)
· [All documentation](docs/README.md)
· [Changelog](CHANGELOG.md)

<p>
  <a href="docs/screenshots/ios26-home.webp"><img src="docs/screenshots/thumbs/ios26-home.webp" width="190" alt="iOS 26 style: Home, clock, calendar and glass dock"></a>
  <a href="docs/screenshots/ios26-controls.webp"><img src="docs/screenshots/thumbs/ios26-controls.webp" width="190" alt="iOS 26 style: Control Center"></a>
  <a href="docs/screenshots/cyber-lucy-home.webp"><img src="docs/screenshots/thumbs/cyber-lucy-home.webp" width="190" alt="Cyberpunk Lucy style: wallpaper, HUD widgets and dock"></a>
  <a href="docs/screenshots/cyber-controls.webp"><img src="docs/screenshots/thumbs/cyber-controls.webp" width="190" alt="Cyberpunk style: angular Control Center"></a>
</p>

Real captures of the signed release. [Full gallery and capture details](docs/screenshots/README.md).

## What you can do

- **Make Home yours:** live icon rearrangement, drag-to-group folders, App Library,
  per-app theme icons and installed icon packs. Add Android widgets to Home or Today.
- **Choose a look:** iOS 26 glass, quieter iOS 16 frost, or Cyberpunk with faction
  palettes and David, Lucy, Rebecca and Kiwi wallpapers. Motion and transparency
  controls remain available in every theme.
- **Use optional panels:** Control Center, Notification Center, a shared Home/Lock
  status bar and a notification island above other apps.
- **Customize the lock screen:** fonts, colors, clock height and independent
  wallpapers, with Android authentication. Person-over-clock depth is experimental
  and off by default.
- **Keep up to date:** optional RSS news in Today and verified updates from stable
  GitHub releases. Neither needs a Google account.

## Get started

1. Install the APK from **Releases**, then select **Vitreo** as Android's default
   Home app. Keep the system launcher installed.
2. Swipe right to **Today**, then tap the gear for **Settings**. Choose
   **Themes & Icons** to change the look.
3. Hold an app for actions, or move it to start arranging Home. In edit mode,
   drag immediately; hold over another icon to create a folder.

Updates preserve the app identity and signing key. Use **Settings → Software
Update**, or install a newer release APK over the current one. Debug and Preview
are separate development apps.

Vitreo customizes its own surfaces. Android retains Recents, system gestures and
secure authentication; the optional status bar does not replace SystemUI globally.
Pixel / GrapheneOS setup and limits are covered in the [lock screen guide](docs/guide/LOCK_SCREEN.md).

## Documentation and development

[Home & widgets](docs/guide/HOME_AND_WIDGETS.md)
· [Themes & wallpapers](docs/guide/THEMES.md)
· [Panels & notifications](docs/guide/PANELS.md)
· [Troubleshooting](docs/guide/TROUBLESHOOTING.md)

[Build](BUILDING.md) · [Architecture](docs/development/ARCHITECTURE.md)
· [Tests](docs/development/TESTING.md) · [Release process](docs/development/RELEASING.md)

## Privacy and credits

App layout, photos and preferences stay on the device. Optional news, updates,
notification access and overlays are described in [Privacy](PRIVACY.md).
See [Security](SECURITY.md) for reporting guidance.

MIT licensed. Artwork, fonts and adapted material retain their own licenses:
[credits and third-party notices](THIRD_PARTY_NOTICES.md). Vitreo is independent
of Apple, GrapheneOS and CD PROJEKT RED.
