# 빌드 및 릴리스 서명

## 개발 환경

검증한 환경: JDK 25.0.2, Gradle wrapper 9.5.0, Android Gradle Plugin 9.3.1, Android SDK Platform 37, Build-Tools 36.0.0. Java 소스 호환성은 17입니다. 다른 JDK를 사용할 때는 Gradle/AGP의 지원 범위를 확인하세요. Shizuku API/provider 13.1.5를 사용합니다.

SDK 경로는 `ANDROID_HOME` 또는 커밋하지 않는 `local.properties`로 지정합니다. Windows properties 예시는 다음과 같습니다.

```properties
sdk.dir=C\:/Android/Sdk
```

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

macOS/Linux에서는 `./gradlew`를 사용합니다. 테스트에는 실제 기기 로그·개인정보가 없는 합성 덤프만 있습니다.

USB 셸 스크립트는 실제 ADB를 실행하지 않는 호스트 모형 테스트로 검사할 수 있습니다. Python 3와 Bash(Windows는 Git Bash)가 필요합니다.

```powershell
python -m unittest discover -s tests -v
```

배포 전 확인: 포인터 파서 14개 테스트, USB 시작 셸 3개 모형 테스트, release 빌드·lint·APK 서명 검사. 현재 USB 기기가 연결되지 않은 상태에서 배포를 준비했으므로 신규 공개 APK와 시작 도구의 실기 실행은 추가 검증이 필요합니다.

## 공개 APK 서명

공식 릴리스는 전용 키로 서명하며 디버그 키를 공개 배포용으로 사용하지 않습니다. 개인 키·암호는 저장소 또는 릴리스에 넣지 않습니다. [Android 공식 서명 안내](https://developer.android.com/studio/publish/app-signing)

로컬의 비공개 환경에서 아래 환경 변수를 설정한 뒤 실행합니다. 암호의 실제 값을 셸 기록·소스·로그에 남기지 마세요.

| 환경 변수 | 용도 |
|---|---|
| TOUCH_RECOVERY_KEYSTORE | 비공개 keystore 전체 경로 |
| TOUCH_RECOVERY_STORE_PASSWORD | keystore 암호 |
| TOUCH_RECOVERY_KEY_ALIAS | 키 별칭. 기본값 touch-recovery |
| TOUCH_RECOVERY_KEY_PASSWORD | 키 암호 |

```powershell
.\gradlew.bat assembleRelease testDebugUnitTest lintRelease
```

서명 변수를 주지 않으면 release APK는 미서명입니다. 공개 업로드 전에 Android SDK의 `apksigner verify --verbose --print-certs`로 검증하고 APK가 디버그 가능 상태가 아닌지 확인합니다. Gradle 빌드 아티팩트를 파일명만 바꿔 서명됐다고 가정하지 마세요.

## 릴리스 자산

- `TalkBackRecovery-버전.apk`: 서명된 APK.
- `Shizuku-USB-Starter-버전.zip`: cmd·기기 실행 스크립트와 안내. ADB/Shizuku 자체는 포함하지 않음.
- `SHA256SUMS.txt`: 파일 일치 확인용.
- `SIGNING-CERTIFICATE.txt`: 배포용 공개 인증서의 지문. 개인 키가 아님.

GitHub가 제공하는 태그 소스 ZIP도 사용할 수 있습니다. 원본 진단 로그·비공개 PDF·개인 경로·서명 자료를 커밋하거나 자산으로 올리지 않습니다. 서명 키를 잃으면 같은 설치본의 업데이트를 지속할 수 없으므로 비공개로 백업해야 합니다.
