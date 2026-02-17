# ReadReturn Build Guide

## Overview
This guide explains how to build and run the app using Android Studio on this machine.

## Prerequisites
- Android Studio installed
- JDK 17 installed
- Android SDK installed via Android Studio

## 1. Confirm the Android SDK path
1. Open Android Studio.
2. Go to `Settings` -> `Appearance & Behavior` -> `System Settings` -> `Android SDK`.
3. Note the SDK Location path.

Typical macOS path:
```
/Users/<your-username>/Library/Android/sdk
```

## 2. Set `sdk.dir` in `local.properties`
1. At the project root, create or edit `local.properties`.
2. Add the following line with your SDK path.

Example:
```
sdk.dir=/Users/<your-username>/Library/Android/sdk
```

If your path includes spaces, escape them with `\`.

Example:
```
sdk.dir=/Users/<your-username>/Library/Android\ Studio/sdk
```

## 3. Build with Android Studio
1. Open this folder in Android Studio.
2. When prompted, allow Gradle sync.
3. Set the Gradle JDK to 17.
4. Build: `Build` -> `Make Project`.

## 4. Run on a device
1. Connect a device with USB debugging enabled, or start an emulator.
2. Click the Run button or use `Run` -> `Run 'app'`.

## 5. Build from the terminal (optional)
1. Ensure `local.properties` is set.
2. Run:
```
./gradlew assembleDebug
```

Debug APK output:
```
app/build/outputs/apk/debug/app-debug.apk
```

## Troubleshooting
- Error: `SDK location not found`.
Set `sdk.dir` in `local.properties`.
- Error: Gradle uses a different JDK.
Set `Gradle JDK` to JDK 17 in Android Studio.
- Error: Wrapper download or permission issues.
Retry with a stable network connection and confirm write access to `~/.gradle`.
