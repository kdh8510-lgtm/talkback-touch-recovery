@echo off
setlocal
chcp 65001 >nul
title Shizuku USB Starter
set "ADB_EXE="
if not "%~1"=="" set "ADB_EXE=%~1"
if not defined ADB_EXE if exist "%~dp0adb.exe" set "ADB_EXE=%~dp0adb.exe"
if not defined ADB_EXE if exist "%~dp0platform-tools\adb.exe" set "ADB_EXE=%~dp0platform-tools\adb.exe"
if not defined ADB_EXE if exist "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" set "ADB_EXE=%ANDROID_SDK_ROOT%\platform-tools\adb.exe"
if not defined ADB_EXE if exist "%ANDROID_HOME%\platform-tools\adb.exe" set "ADB_EXE=%ANDROID_HOME%\platform-tools\adb.exe"
if not defined ADB_EXE if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" set "ADB_EXE=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not defined ADB_EXE for /f "delims=" %%A in ('where adb.exe 2^>nul') do if not defined ADB_EXE set "ADB_EXE=%%A"
if not defined ADB_EXE goto noadb
if not exist "%ADB_EXE%" goto noadb
if not exist "%~dp0start-shizuku-device.sh" (
  echo start-shizuku-device.sh 파일을 같은 폴더에 두세요.
  pause
  exit /b 1
)
echo USB 기기 한 대를 연결하고 USB 디버깅을 허용해 주세요.
"%ADB_EXE%" -d get-state
if errorlevel 1 (
  echo USB 연결, 디버깅 허용 및 연결된 기기 수를 확인하세요.
  pause
  exit /b 1
)
"%ADB_EXE%" -d push "%~dp0start-shizuku-device.sh" /data/local/tmp/touch-recovery-start-shizuku.sh
if errorlevel 1 (
  echo 시작 도구를 전송하지 못했습니다.
  pause
  exit /b 1
)
"%ADB_EXE%" -d shell sh /data/local/tmp/touch-recovery-start-shizuku.sh
set "START_RESULT=%ERRORLEVEL%"
"%ADB_EXE%" -d shell rm -f /data/local/tmp/touch-recovery-start-shizuku.sh
if not "%START_RESULT%"=="0" (
  echo Shizuku 시작 명령이 실패했습니다. 앱에 표시된 명령을 확인하세요.
) else (
  echo 명령이 완료됐습니다. Shizuku 앱에서 실행 상태를 확인하세요.
)
pause
exit /b %START_RESULT%
:noadb
echo ADB를 찾지 못했습니다. 공식 Platform-Tools를 설치해 주세요.
echo 사용 예: Start-Shizuku-USB.cmd "C:\Android\platform-tools\adb.exe"
pause
exit /b 1
