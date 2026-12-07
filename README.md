# BLACKBOX NEXT — Dual Virtualization Edition

New-source starter project inspired by the supplied BlackBox 2.1.0 reference.

## Implemented
- Android dashboard and private APK library.
- APK import and package metadata validation.
- Remove imported APKs.
- Hand off APK installation to Android's normal package installer.
- Launch a package if it is already installed on the device.
- VirtualBox Android-x86 VM creation helper for Windows.
- GitHub Actions cloud build.

## Important limitation
This is not yet a full BlackBox in-process virtualization engine. Standard Android APIs do not let an ordinary app execute arbitrary APKs as isolated clones inside its own process. This starter does not implement virtual Android users, framework service virtualization, ART/JNI hooks, or app-data sandbox cloning. Those require a separate framework/native engine and device/API-specific testing.

## Build
Requirements: JDK 17, Android SDK Platform 37, Android Gradle Plugin 9.1.1, Gradle 9.3.1.

Run:
```bash
gradle :app:assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`.

## VirtualBox
Install Oracle VirtualBox and download a compatible Android-x86 ISO from its official project. In PowerShell:
```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\vm-companion\create-android-vm.ps1 -IsoPath "C:\path\to\android-x86.iso"
```
The helper creates a VM; it does not download the ISO or guarantee hardware compatibility.

## GitHub Actions
The workflow installs JDK 17 and Android SDK Platform 37, then builds the debug APK and uploads it as an artifact.


Cloud build workflow updated to install Android SDK directly via sdkmanager.
