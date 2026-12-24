# TalkBack Touch Recovery

A Shizuku-assisted Android utility for one specific failure: sequential TalkBack swipes work, but touching or dragging a finger over the screen no longer moves accessibility focus.

**[Download APK](https://github.com/kdh8510-lgtm/talkback-touch-recovery/releases/latest) · [Korean setup guide](SETUP-WINDOWS.md)**

## Setup

1. Install [Google Platform-Tools](https://developer.android.com/tools/releases/platform-tools) on your computer.
2. Enable USB debugging on the phone, connect one USB device, run `adb devices`, and authorize the computer on the phone.
3. Install [official Shizuku](https://shizuku.rikka.app/download/). Start it with the command currently shown in the Shizuku app, or use the Windows USB starter in this project's releases. Wireless debugging is not required for USB startup.
4. Install the release APK, launch **터치 탐색 복구**, and grant its Shizuku permission.
5. Keep your fingers off the screen while it checks. It runs automatically; no recovery button is required.
6. Verify touch exploration and speech after the app returns to the previous screen.

Restart Shizuku after a phone reboot or if its server stops. Merely installing Shizuku does not start its server.

## Scope

The app reads the current display-0 input verifier, finds held pointers for synthetic device -1, sends one matching ACTION_CANCEL, and reads the state again. It does not permanently fix Android or diagnose all touch failures. It sends nothing when no stale pointers are found or when the dump format/physical touch state cannot be determined.

Install minimum: Android 11 / API 30. This does not promise recovery compatibility. Tested environment: SM_S948N / Android 17 API 37 / Google TalkBack 17.2.0.1032531236. A matching cancellation was verified to recover a real failure through an ADB helper; the finished app was tested on the healthy-state path, Shizuku connection, spoken results and return behavior. Recovery through the finished app during an actual failure and other devices remain unverified.

The app has no Internet permission, analytics or additional accessibility service. Input dumps are processed in memory, not uploaded. Do not attach full logcat, bugreport or dumpsys files to public issues. See [privacy](../PRIVACY.md), [design](DESIGN.md), and [build instructions](BUILD.md).

The public release uses a dedicated signing key. The original private 1.0.0 debug build must be uninstalled before installing this public build; future official public releases retain the release key.
