# Windows 설치 안내: ADB부터 복구 앱까지

## 1. PC에 ADB 설치

1. [Google Platform-Tools 공식 페이지](https://developer.android.com/tools/releases/platform-tools)에서 **Download SDK Platform-Tools for Windows**를 선택하고 사용 조건을 확인합니다.
2. ZIP을 압축 해제합니다. 이 안내는 `C:\Android\platform-tools`를 예로 듭니다.
3. `adb.exe`와 함께 들어 있는 DLL 파일을 같은 폴더에 둡니다. ADB 실행 파일만 따로 옮기지 않습니다.
4. PowerShell에서 실행합니다.

```powershell
cd C:\Android\platform-tools
.\adb.exe version
```

버전이 나오면 준비됐습니다. `PATH`를 변경하지 않아도 이 폴더에서 `.\adb.exe`로 실행할 수 있습니다.

## 2. 휴대전화 연결

삼성의 일반적인 경로이며 모델·OS에 따라 이름이 다를 수 있습니다.

1. 설정 → 휴대전화 정보 → 소프트웨어 정보 → 빌드번호를 여러 번 눌러 개발자 옵션을 활성화합니다. 잠금 인증이 필요할 수 있습니다.
2. 설정 → 개발자 옵션 → **USB 디버깅**을 켭니다.
3. 데이터 전송 가능한 USB 케이블로 PC에 연결합니다.
4. 다음 명령 후 휴대전화에 나타나는 USB 디버깅 허용 창을 승인합니다. 신뢰하는 PC인지 확인하세요.

```powershell
.\adb.exe devices
```

다시 실행했을 때 아래처럼 `device`가 나와야 합니다. 아래 식별자는 예시입니다.

```text
List of devices attached
YOUR_DEVICE_SERIAL    device
```

`unauthorized`이면 휴대전화의 허용 창을 확인합니다. 목록이 비면 케이블·포트·USB 디버깅을 확인하고, 필요하면 [제조사 공식 USB 드라이버](https://developer.android.com/studio/run/oem-usb)를 설치합니다. USB 시작 도구는 `adb -d`를 사용하므로 USB 기기는 한 대만 연결하세요.

## 3. Shizuku 설치

휴대전화에서 [공식 다운로드 안내](https://shizuku.rikka.app/download/)에 연결된 배포처를 이용합니다. GitHub APK라면 [RikkaApps/Shizuku Releases](https://github.com/RikkaApps/Shizuku/releases)에서 받습니다. APK 설치 시 사용한 브라우저·파일 관리자의 출처별 앱 설치 허용을 요청할 수 있습니다.

설치 후 Shizuku를 엽니다. 설치와 서버 실행은 다릅니다. 다음 단계에서 서버를 시작해야 합니다.

## 4. USB로 Shizuku 시작

### Shizuku에 표시된 명령 사용

Shizuku의 **컴퓨터에 연결하여 시작 / 명령어 보기**에서 현재 기기의 명령을 복사합니다. 메뉴 이름은 버전에 따라 다릅니다. 현재 버전은 기기별 설치 폴더의 `libshizuku.so`를 실행하는 형태일 수 있습니다.

PowerShell에서 현재 폴더의 ADB를 사용한다면 명령 앞의 `adb`를 `.\adb.exe -d`로 바꿉니다. 아래는 형식 설명용이며 실제 설치 경로가 아닙니다.

```text
.\adb.exe -d shell /data/app/기기별_Shizuku_설치폴더/lib/arm64/libshizuku.so
```

Shizuku 앱에서 **실행 중**인지 확인합니다. 다른 사람의 경로를 복사하지 마세요. 예전 `start.sh` 명령은 설치 버전에 따라 맞지 않을 수 있으므로 현재 앱 표시 명령을 우선합니다. [공식 안내](https://shizuku.rikka.app/guide/setup/), [시작 명령 변경 설명](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0)

### 이 저장소의 USB 시작 도구 사용

1. [최신 릴리스](https://github.com/kdh8510-lgtm/talkback-touch-recovery/releases/latest)에서 `Shizuku-USB-Starter-1.0.1.zip`을 받습니다.
2. 압축을 풀고 `.cmd`와 `.sh`를 같은 폴더에 둡니다.
3. `Start-Shizuku-USB.cmd`를 실행합니다. ADB를 못 찾으면 경로를 지정합니다.

```powershell
.\Start-Shizuku-USB.cmd "C:\Android\platform-tools\adb.exe"
```

또는 도구 옆에 `platform-tools` 폴더 전체를 놓습니다.

```text
Shizuku-USB-Starter/
  Start-Shizuku-USB.cmd
  start-shizuku-device.sh
  platform-tools/
    adb.exe
    AdbWinApi.dll
    AdbWinUsbApi.dll
```

도구는 Shizuku 설치 폴더를 조회한 뒤 시작 파일을 실행합니다. 짧은 셸 스크립트를 `/data/local/tmp`로 전송하고 실행 후 제거합니다. 무선 디버깅이나 ADB TCP 포트를 켜지 않습니다. 업데이트로 설치 구조가 달라 실패하면 앱에 표시된 명령을 쓰세요.

## 5. 복구 앱 설치

1. [최신 릴리스](https://github.com/kdh8510-lgtm/talkback-touch-recovery/releases/latest)의 `TalkBackRecovery-1.0.1.apk`를 받습니다.
2. 휴대전화에서 열어 설치하거나 PC에서 실행합니다.

```powershell
.\adb.exe -d install -r "C:\Downloads\TalkBackRecovery-1.0.1.apk"
```

3. **터치 탐색 복구**를 실행하고 Shizuku 권한 창에서 **항상 허용**을 선택합니다.
4. 손을 떼고 검사 결과를 기다립니다. 거절했다면 Shizuku → 애플리케이션 관리에서 이 앱을 허용합니다.

정상 상태라면 “해제할 잔류 포인터가 없습니다”가 예상됩니다. 이는 설치 확인이며 실제 장애 복구 검증과는 다릅니다.

초기 개인 시험용 1.0.0 APK와 공개 APK는 서명이 다릅니다. `INSTALL_FAILED_UPDATE_INCOMPATIBLE`이 나오고 초기 시험 앱을 설치했다면 그 시험 앱만 제거한 뒤 설치하세요. 다른 앱을 제거하거나 서명 검사를 우회하지 않습니다. 이후 공개 릴리스 사이에서는 서명을 유지합니다.

## 6. 재부팅 후와 일상 사용

준비 후 케이블을 분리하고 Shizuku 실행 상태를 확인합니다. 문제가 생기면 복구 앱 실행 → 손 떼기 → 결과 → 실제 탐색 확인 순서로 사용합니다.

휴대전화 재부팅·Shizuku 종료·OS의 프로세스 정리 후에는 Shizuku를 다시 시작해야 합니다. 디버깅 설정을 끄면 중단될 수 있으므로 기기에서 상태를 확인하세요. 무선 디버깅을 항상 켤 필요는 없습니다.

## 7. 파일 일치 확인

릴리스의 `SHA256SUMS.txt`와 비교합니다.

```powershell
Get-FileHash .\TalkBackRecovery-1.0.1.apk -Algorithm SHA256
Get-FileHash .\Shizuku-USB-Starter-1.0.1.zip -Algorithm SHA256
```

체크섬은 파일 일치·손상 확인용입니다. 다운로드 출처는 별도로 확인하세요. ADB와 Shizuku는 공식 배포처에서 받습니다.
