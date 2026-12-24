# 터치 탐색 복구 (TalkBack Touch Recovery)

TalkBack에서 **좌우 순차 탐색은 되지만 화면을 짚거나 문질러도 초점이 이동하지 않는 특정 입력 장애**를 복구하는 Android 도구입니다. 앱을 실행하면 남아 있는 가상 포인터를 검사하고, 일치하는 취소 이벤트를 보내 입력 상태를 재설정합니다.

**[APK 다운로드](https://github.com/kdh8510-lgtm/talkback-touch-recovery/releases/latest) · [처음부터 설치하기](docs/SETUP-WINDOWS.md) · [문제 해결](docs/TROUBLESHOOTING.md) · [English](docs/README.en.md)**

## 필요한 환경

- **Shizuku 설치·실행과 이 앱의 Shizuku 권한 허용**이 필요합니다. 일반 앱 권한만으로는 동작하지 않습니다.
- USB ADB로 Shizuku를 시작할 수 있습니다. 이 방법은 무선 디버깅을 사용하지 않습니다.
- 재부팅하거나 Shizuku가 중단되면 Shizuku를 다시 시작해야 합니다.
- Android 11(API 30) 이상 설치 가능하지만, 실제 검증은 SM_S948N / Android 17(API 37) / Google TalkBack 17.2.0.1032531236 환경에 한정됩니다.

## 어떤 문제를 다루나요?

실제 손가락을 뗐는데도 Android 입력 검증기에 가상 장치 `DeviceId(-1)`의 포인터가 눌린 상태로 남으면 터치 탐색용 HOVER 이벤트가 거부될 수 있습니다.

```text
Invalid HOVER_ENTER event - pointers are down for device DeviceId(-1)
```

앱은 현재 남은 포인터 번호를 읽고, 그 번호를 포함한 `ACTION_CANCEL`을 한 번 전송한 뒤 상태를 다시 확인합니다. **운영체제 오류를 영구 수정하는 앱은 아니며 모든 터치·TalkBack 문제를 해결하지 않습니다.**

관련 보고: [Google Issue Tracker #574059457](https://issuetracker.google.com/issues/574059457). Google·Samsung·Shizuku의 공식 제품이 아닙니다.

## 처음 준비하기

1. Windows PC에 [Google SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools)를 받아 압축 해제합니다. Android Studio 전체 설치는 필요하지 않습니다.
2. 휴대전화에서 개발자 옵션과 **USB 디버깅**을 켜고 데이터 전송 가능한 USB 케이블로 연결합니다.
3. PC에서 `adb devices`를 실행하고 휴대전화에서 디버깅을 허용해 `device` 상태를 확인합니다.
4. 휴대전화에 [공식 Shizuku](https://shizuku.rikka.app/download/)를 설치합니다.
5. Shizuku의 **컴퓨터에 연결하여 시작 / 명령어 보기**에 표시된 현재 기기의 명령을 PC에서 실행합니다. 또는 릴리스의 USB 시작 도구를 사용합니다.
6. [최신 릴리스](https://github.com/kdh8510-lgtm/talkback-touch-recovery/releases/latest)에서 `TalkBackRecovery-1.0.1.apk`를 설치합니다.
7. **터치 탐색 복구**를 실행하고 Shizuku 권한 창에서 **항상 허용**을 선택합니다.

명령어와 APK 설치·파일 확인 방법은 [Windows 설치 안내](docs/SETUP-WINDOWS.md)에 있습니다.

## 문제 발생 시 사용

1. **터치 탐색 복구** 앱을 실행합니다. 좌우 순차 탐색으로 아이콘을 찾아 두 번 탭해도 됩니다.
2. **화면에서 손을 떼고** 기다립니다. 별도의 복구 버튼은 누르지 않습니다.
3. 결과가 TalkBack으로 안내되고 잠시 후 이전 화면으로 돌아갑니다. Android 접근성 표시 시간 설정을 반영합니다.
4. 다른 위치를 짚고 문질러 실제 초점과 읽기가 복구됐는지 확인합니다.

| 결과 | 의미 |
|---|---|
| 남아 있던 포인터 N개를 해제했습니다 | 포인터 상태를 비웠습니다. 실제 탐색을 확인하세요. |
| 해제할 잔류 포인터가 없습니다 | 지원하는 형식에서 잔류 포인터를 찾지 못했습니다. 모든 접근성 기능이 정상이라는 뜻은 아닙니다. |
| Shizuku가 실행 중이 아닙니다 | USB ADB로 Shizuku를 시작하고 다시 시도하세요. |
| 화면에서 손을 떼 주세요 | 실제 접촉이나 상태 변화가 있어 이벤트를 보내지 않았습니다. |
| 지원하지 않는 입력 상태 형식입니다 | 해당 기기의 덤프를 분석할 수 없어 이벤트를 보내지 않았습니다. |

오류 시 화면을 자동 종료하지 않습니다. **다시 시도**, **Shizuku 열기**, **닫기**를 사용할 수 있습니다.

## Windows USB 시작 도구

릴리스의 `Shizuku-USB-Starter-1.0.1.zip`을 압축 해제하고 `Start-Shizuku-USB.cmd`를 실행합니다. 현재 Shizuku 설치 위치를 조회하므로 다른 사람의 `/data/app/~~...` 경로를 복사할 필요가 없습니다.

ADB를 찾지 못하면 전체 경로를 지정합니다.

```powershell
.\Start-Shizuku-USB.cmd "C:\Android\platform-tools\adb.exe"
```

USB 기기는 한 대만 연결하세요. 케이블 분리 후 Shizuku 실행 상태를 확인하세요. 디버깅 설정 변경이나 OS의 프로세스 종료로 중단될 수 있습니다. ADB·Shizuku 자체는 묶음에 포함하지 않으며 공식 배포처에서 받아야 합니다.

## 검증 범위

| 구분 | 확인한 내용 |
|---|---|
| 실제 장애 | 실제 UP 후 가상 포인터 잔류와 HOVER 거부 확인 |
| 실제 복구 | 같은 취소 이벤트를 ADB 도우미로 전송해 초점·읽기 복구를 사용자 확인 |
| 앱 실기 | Shizuku 연결, 정상 상태에서 이벤트 미전송, 결과 읽기, 이전 화면 복귀, 권한 서비스 종료 |
| 자동 검사 | 포인터 분석 단위 테스트·빌드·lint |
| 미검증 | 완성 앱의 실제 장애 해제, 다른 기기·OS에서의 복구, 재발 방지 |

현재 대상은 display 0, 가상 장치 -1, `Filter verifier on display 0` 덤프 형식입니다. 설치 가능한 OS라도 비공개 API나 덤프 형식이 달라 실패할 수 있습니다. [동작 구조와 한계](docs/DESIGN.md)

## 개인정보와 권한

인터넷 권한, 계정, 광고, 분석 SDK, 별도 접근성 서비스가 없습니다. Shizuku로 읽는 입력 덤프는 메모리에서 처리하고 파일 저장·업로드하지 않습니다. 검사할 때만 권한 서비스를 연결하며 결과 반환 후 제거합니다. [자세히](PRIVACY.md)

공개 이슈에는 버전과 오류 문구부터 적어 주세요. **전체 logcat·bugreport·dumpsys에는 화면·앱·장치 정보가 포함될 수 있으므로 그대로 공개하지 마세요.**

## 개발 및 업데이트

[빌드·서명 안내](docs/BUILD.md) · [변경 내역](CHANGELOG.md) · [의존성 라이선스](THIRD_PARTY_NOTICES.md)

이 앱 소스는 MIT License입니다. 공개 배포용 APK는 별도 배포 키로 서명합니다. **초기 개인 시험용 1.0.0 APK에서 전환할 때는 서명이 달라 기존 시험 앱을 제거한 뒤 설치해야 합니다.** 이후 공식 공개 릴리스끼리는 같은 배포 키를 사용합니다.
