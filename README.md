<div align="center">

<img src="app/src/main/res/drawable/ic_netpulse_logo.png" width="128" height="128" alt="NetPulse Brand Logo" style="border-radius: 26px;" />

# NetPulse (NET-PLUS)

[![Build Signed Release APK](https://github.com/dzshowrav/NET-PLUS/actions/workflows/build-signed-apk.yml/badge.svg)](https://github.com/dzshowrav/NET-PLUS/actions/workflows/build-signed-apk.yml)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-green)](https://developer.android.com/about/versions/16)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-M3-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

**Lightweight, real-time internet throughput monitor for the Android status bar and notification panel.**

[Features](#-features) • [Installation](#-installation) • [Architecture](#-architecture--tech-stack) • [Building](#-local-development--building) • [CI/CD](#-cicd-pipeline) • [Privacy](#-privacy--permissions)

</div>

---

## ⚡ Overview

**NetPulse** is a modern, battery-conscious Android utility designed to display continuous real-time download, upload, and combined network throughput directly in your device's notification shade and status bar. 

Built natively with **Jetpack Compose** and **Material Design 3**, NetPulse requires zero external cloud services or tracking dependencies—measuring device-level traffic locally via Android's high-efficiency `TrafficStats` API.

---

## ✨ Features

- **⚡ Live Network Telemetry**
  - Real-time download, upload, and combined transfer rates computed per sampling interval.
  - Automatic counter rollover and network transition smoothing to prevent negative speed spikes.

- **📊 Dynamic Status Bar Icon**
  - Dynamically renders live numeric throughput and unit abbreviations directly into the Android status bar small icon canvas.

- **🎛️ Dual Notification Layouts**
  - **Compact Mode**: Minimal single-strip notification keeping status bar clutter to a minimum.
  - **Expanded Mode**: Side-by-side telemetry cards with active network badges and rate indicators.
  - **Inline Quick Actions**: Interactive `Pause`, `Resume`, `Stop`, and `Settings` buttons directly in the notification shade.

- **🎨 Modern Material You Design**
  - Full Material Design 3 interface with dynamic color extraction on Android 12+.
  - Dedicated Light, Dark, and System Default theme modes.
  - Live interactive notification preview in the app dashboard.

- **🔋 Battery-Conscious Engine**
  - Configurable sampling intervals: **1s (Live)**, **2s (Balanced)**, **3s (Saver)**, and **5s (Ultra Saver)**.
  - Dedicated **Low-Power Mode** that throttles polling when idle and skips redundant notification redraws.
  - Integrated system readiness checks with direct shortcuts to Android's battery optimization settings.

- **🌐 Network & Connection Intelligence**
  - Seamlessly detects active connection types: **Wi-Fi**, **Mobile Data (LTE/5G)**, **Ethernet**, **VPN**, and **Offline**.
  - Distinguishes between connected states, validated internet capabilities, and captive portals.

- **🔄 Auto-Start on Boot**
  - Optional `RECEIVE_BOOT_COMPLETED` support to resume live monitoring automatically when your device restarts.

---

## 📱 Installation

### Download Pre-built APK
Pre-compiled, cryptographically signed release APKs are automatically generated for every release and commit:

1. Navigate to the **[Actions tab](https://github.com/dzshowrav/NET-PLUS/actions/workflows/build-signed-apk.yml)**.
2. Select the latest successful workflow run.
3. Under the **Artifacts** section at the bottom, download **`netpulse-signed-release-apk`**.
4. Unzip and install the `.apk` on any device running Android 7.0 (API 24) or higher.

---

## 🏗️ Architecture & Tech Stack

```
netpulse/
├── app/
│   ├── src/main/java/com/
│   │   ├── example/
│   │   │   ├── monitoring/          # Core TrafficStats engine & Foreground Service
│   │   │   │   ├── MonitoringService.kt
│   │   │   │   ├── TrafficStatsCollector.kt
│   │   │   │   ├── ThroughputCalculator.kt
│   │   │   │   └── BootCompletedReceiver.kt
│   │   │   ├── network/             # ConnectivityManager network callback observer
│   │   │   ├── notification/        # RemoteViews renderer, channel manager & icon generator
│   │   │   ├── permissions/         # Runtime permission helper & battery optimization checks
│   │   │   ├── settings/            # DataStore preference repositories & models
│   │   │   └── ui/                  # Jetpack Compose UI (Dashboard, Settings, Preview)
│   │   └── netpulse/utils/          # Unit-tested speed calculation & formatting helpers
│   └── src/test/                    # JVM unit tests (ThroughputCalculator, SpeedFormatter)
```

- **Language**: Kotlin 2.4+
- **UI Framework**: Jetpack Compose (BOM 2024.09.00) + Material Design 3
- **Architecture**: MVI / MVVM with Kotlin Coroutines & `StateFlow`
- **Data Persistence**: AndroidX DataStore Preferences
- **Foreground Service**: Android 14+ `specialUse` Foreground Service type (`FOREGROUND_SERVICE_SPECIAL_USE`)
- **Build System**: Gradle 9.3.1 with Android Gradle Plugin (AGP) 9.1.1 & Kotlin Compose compiler plugin

---

## 💻 Local Development & Building

### Prerequisites
- [Android Studio Ladybug (or newer)](https://developer.android.com/studio)
- JDK 21 (Temurin or OpenJDK recommended)
- Android SDK Platform 36 & Build-Tools

### Steps

1. **Clone the repository:**
   ```bash
   git clone https://github.com/dzshowrav/NET-PLUS.git
   cd NET-PLUS
   ```

2. **Run Unit Tests:**
   ```bash
   gradle :app:testDebugUnitTest
   ```

3. **Assemble Debug APK:**
   ```bash
   gradle :app:assembleDebug
   ```

4. **Assemble Signed Release APK:**
   ```bash
   # Optional: set custom keystore environment variables (falls back to auto-generated key if omitted)
   export KEYSTORE_PATH="/path/to/upload-key.jks"
   export STORE_PASSWORD="your-keystore-password"
   export KEY_PASSWORD="your-key-password"

   gradle :app:assembleRelease --no-daemon
   ```
   The output APK will be generated at:
   `app/build/outputs/apk/release/app-release.apk`

---

## 🚀 CI/CD Pipeline

This project includes fully configured GitHub Actions workflows:

| Workflow | Trigger | Description |
| :--- | :--- | :--- |
| **[Build Signed Release APK](.github/workflows/build-signed-apk.yml)** | Push to `main` / Manual | Runs unit tests, compiles release APK, signs with release key, and uploads artifact. |
| **[Build Signed Release AAB](.github/workflows/build-signed-aab.yml)** | Tag `v*` / Manual | Compiles and signs an Android App Bundle (`.aab`) ready for Google Play Store upload. |
| **[Run Unit Tests](.github/workflows/run-tests.yml)** | Pull Requests / Manual | Runs automated JVM & Robolectric test suites. |

---

## 🔒 Privacy & Permissions

NetPulse is strictly privacy-centric:
- **No Internet Transmission**: While the `INTERNET` permission is required by Android to query network sockets and capabilities, NetPulse **never** sends or receives external internet traffic.
- **Local Throughput Only**: Traffic counters are read strictly from the Linux kernel virtual filesystem through Android's standard `TrafficStats.getTotalRxBytes()` and `TrafficStats.getTotalTxBytes()`.
- **Zero Analytics or Ads**: No telemetry SDKs, no trackers, and no ad libraries.

---

## 📄 License

This project is open-source software licensed under the [Apache License 2.0](LICENSE).
