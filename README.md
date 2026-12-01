# MDM Mobile — Mister Download Manager (Hwai Edition)

<div align="center">

<img src="art/Mister%20Download%20Manager.png" alt="MDM Mobile Logo" width="160" height="160" />

### Native Android & iOS Download Manager, Playlist Engine & Built-in Speed Test  
**Independent Mobile Fork Powered by the Mister Download Manager Rust Core (`GPL-3.0-or-later`)**

[![CI Pipeline](https://github.com/Hwai-technology/download-manager-android/actions/workflows/ci.yml/badge.svg)](https://github.com/Hwai-technology/download-manager-android/actions/workflows/ci.yml)
[![Mobile Release](https://img.shields.io/github/v/release/Hwai-technology/download-manager-android?include_prereleases&label=Latest%20Release&color=1F63D6)](https://github.com/Hwai-technology/download-manager-android/releases/latest)
[![Total Downloads](https://img.shields.io/github/downloads/Hwai-technology/download-manager-android/total?label=APK%20Downloads&color=22C55E)](https://github.com/Hwai-technology/download-manager-android/releases)
[![README Views](https://komarev.com/ghpvc/?username=Hwai-technology-download-manager-android&label=README%20Views&color=06B6D4&style=flat)](https://github.com/Hwai-technology/download-manager-android)
[![GitHub Stars](https://img.shields.io/github/stars/Hwai-technology/download-manager-android?style=flat&color=F59E0B)](https://github.com/Hwai-technology/download-manager-android/stargazers)
[![Upstream Base](https://img.shields.io/badge/Upstream-anefzaoui%2Fmisterdownloadmanager%20v0.5.2-informational.svg)](https://github.com/anefzaoui/misterdownloadmanager)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3%2B-green.svg)](LICENSE)
[![Rust Version](https://img.shields.io/badge/Rust-1.95%2B-orange.svg)](https://www.rust-lang.org/)
[![Android API](https://img.shields.io/badge/Android-API%2026--36-brightgreen.svg)](https://developer.android.com)
[![iOS Target](https://img.shields.io/badge/iOS-16.0%2B-lightgrey.svg)](https://developer.apple.com/ios/)

<p>
  <a href="https://github.com/Hwai-technology/download-manager-android/releases/latest">
    <img src="https://img.shields.io/badge/Download%20Android%20APK-Full%20Edition%20(Ready%20to%20Install)-22C55E?style=for-the-badge&logo=android&logoColor=white" alt="Download Android Full APK" height="38" />
  </a>
  &nbsp;
  <a href="https://github.com/orgs/Hwai-technology/packages?repo_name=download-manager-android">
    <img src="https://img.shields.io/badge/GitHub%20Packages-Docker%20Builder-1F63D6?style=for-the-badge&logo=docker&logoColor=white" alt="GitHub Packages" height="38" />
  </a>
</p>

**Mobile-First (Native Android · Native iOS) · Shared Rust Core (`crates/mobile` & `crates/engine`) · Inherited Desktop & Extensions**

</div>

> [!IMPORTANT]
> **Upstream Attribution & Modification Notice (GNU GPL v3.0 §4 & §5):**  
> This repository (**Hwai-technology/download-manager-android**) is an **independent, mobile-focused derivative work (fork)** developed and maintained by **[Hwai Technology](https://github.com/Hwai-technology)**.  
> It is derived from **[Mister Download Manager (`anefzaoui/misterdownloadmanager`)](https://github.com/anefzaoui/misterdownloadmanager) v0.5.2**, originally created by **Ahmed Nefzaoui** (`Copyright (c) 2026 Ahmed Nefzaoui`), and was substantially modified and extended in **November–December 2026** by Hwai Technology to deliver 100% native Android & iOS applications, a dedicated Rust mobile FFI engine (`crates/mobile`), playlist download management, video metadata extraction, and a built-in internet speed test.  
> This fork is **not affiliated with, endorsed by, or officially signed by** the upstream author. In full compliance with the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**, the entire codebase remains free and open-source under [LICENSE](LICENSE). See [ATTRIBUTION.md](ATTRIBUTION.md) for complete provenance and third-party notices.

---

## Overview

**MDM Mobile (Hwai Edition)** brings the high-speed, multi-connection **Rust download engine** pioneered by upstream **Mister Download Manager** to mobile devices through **100% native frontends** and a dedicated mobile feature suite engineered by **Hwai Technology**:

- **Original Mobile Engineering by Hwai Technology:** Instead of wrapping a desktop GUI on mobile, Hwai Technology built a dedicated Rust FFI bridge (`crates/mobile`), a 100% native **Android** app (**Kotlin & Jetpack Compose**), a 100% native **iOS** app (**Swift & SwiftUI**), and brand-new capabilities not present in the upstream v0.5.2 release — including **Playlist Download Management**, **Video Metadata Extraction**, and a **High-Precision Internet Speed Test**.
- **Inherited Upstream Foundation (`anefzaoui/misterdownloadmanager` v0.5.2):** Built directly on Ahmed Nefzaoui's clean-room Rust download acceleration engine (`crates/engine` — containing no code from IDM or proprietary download managers), along with the inherited desktop workspace (`crates/app`, `crates/torrent`, `crates/cli`, `extension/`).

---

## Table of Contents

1. [What's New in This Mobile Edition (Hwai Technology)](#whats-new-in-this-mobile-edition-hwai-technology)
2. [Inherited Upstream Core Capabilities](#inherited-upstream-core-capabilities)
3. [Platform & Feature Support Matrix](#platform--feature-support-matrix)
4. [Brand Identity & Color Palette](#brand-identity--color-palette)
5. [Build Variants & Output Artifacts](#build-variants--output-artifacts)
6. [Release Signing & Distribution Compliance](#release-signing--distribution-compliance)
7. [Repository Structure](#repository-structure)
8. [System Architecture & Data Flow](#system-architecture--data-flow)
9. [Build & Local Development Setup](#build--local-development-setup)
   - [Local Android APK & AAB Build](#local-android-apk--aab-build)
   - [Docker Build Pipeline](#docker-build-pipeline)
   - [Desktop App Build](#desktop-app-build)
   - [iOS Setup](#ios-setup)
10. [Contributing & Code Standards](#contributing--code-standards)
11. [Download Lifecycle State Machine](#download-lifecycle-state-machine)
12. [Troubleshooting](#troubleshooting)
13. [Maintainers, Upstream Credit & License](#maintainers-upstream-credit--license)

---

## What's New in This Mobile Edition (Hwai Technology)

All capabilities below were newly designed and engineered by **Hwai Technology** on top of the upstream `mdm-engine` core:

- **Playlist Download Management (`crates/mobile/src/playlist.rs`, Android & iOS):** Full end-to-end playlist discovery, queue orchestration, per-item progress tracking, pause/resume, failed-item retry, ETA/speed telemetry, and M3U/M3U8 & playlist URL handling across Rust, Kotlin, and Swift.
- **Built-in High-Precision Internet Speed Test (Android & iOS):** Real-time Ping, Jitter, Download, and Upload measurement with native speedometer gauge UI and both **Mbps** and **MB/s (MBps)** reporting.
- **Video Metadata Extraction (`crates/mobile/src/metadata.rs`, Android & iOS):** Native metadata extraction pipeline exposing titles, streams, and media details directly to mobile frontends.
- **Zero-Copy Rust Mobile Bridge (`crates/mobile`):** Dedicated Tokio runtime, thread-safe snapshot scheduler, and dual foreign-function interfaces (**JNI** for Android `libmdm_mobile.so` and **C-ABI** for iOS `mdm_mobile.h`).
- **100% Native Android Frontend (`android/`):** Built from scratch in **Kotlin & Jetpack Compose** with Material 3, Android 14+ Foreground Service (`dataSync`), live progress notifications, clipboard link detection, Sharesheet (`ACTION_SEND` / `ACTION_VIEW`), open-folder navigation, and **English & Arabic (RTL)** localization.
- **100% Native iOS Frontend (`ios/`):** Built in **Swift & SwiftUI** with 1-to-1 screen parity with Android, native Share Extension, and Xcode asset catalog.
- **Containerized Mobile Build Pipeline:** Multi-stage Docker Compose pipeline (`Dockerfile.mobile`, `compose.yaml`) and automated APK/AAB build scripts (`npm run build:libs`, `npm run apk`, `npm run bundle`).

---

## Inherited Upstream Core Capabilities

Inherited from **[anefzaoui/misterdownloadmanager](https://github.com/anefzaoui/misterdownloadmanager) (v0.5.2, Copyright © 2026 Ahmed Nefzaoui)**:

- **Dynamic Multi-Connection File Segmentation:** Concurrent HTTP/HTTPS stream splitting across available bandwidth.
- **Resilient Resume & Checkpoint Persistence:** Atomic state persistence and HTTP resume validators (`ETag`, `Last-Modified`) stored in `<filename>.mdm.json`.
- **Clean-Room Rust Core (`crates/engine`):** Memory-safe Rust download engine written without reverse-engineering or copying code from IDM or proprietary managers.
- **BitTorrent Engine (Desktop):** Built-in torrent client (`crates/torrent`) powered by `librqbit` with rate limits.
- **Desktop App & Browser Extensions:** Native `egui` desktop workspace (`crates/app`), CLI (`crates/cli`), native messaging host (`crates/nmhost`), and Chromium/Firefox extensions (`extension/`).

---

## Platform & Feature Support Matrix

| Capability / Platform | Android Native (`android/`) | iOS Native (`ios/`) | Desktop (`crates/app`, Upstream) | Rust Core (`crates/mobile` + `crates/engine`) |
| :--- | :--- | :--- | :--- | :--- |
| **Multi-Connection HTTP/S** | **VERIFIED** | **VERIFIED** | **VERIFIED** | **VERIFIED** (`mdm-engine`) |
| **Dynamic Segmentation** | **VERIFIED** | **VERIFIED** | **VERIFIED** | **VERIFIED** (`mdm-engine`) |
| **Atomic Resume (`.mdm.json`)** | **VERIFIED** | **VERIFIED** | **VERIFIED** | **VERIFIED** (`mdm-engine`) |
| **Playlist Download Manager** *(New)* | **VERIFIED** | **VERIFIED** | Upstream Desktop Workflow | **VERIFIED** (`crates/mobile/src/playlist.rs`) |
| **Video Metadata Extraction** *(New)* | **VERIFIED** | **VERIFIED** | Upstream Helpers | **VERIFIED** (`crates/mobile/src/metadata.rs`) |
| **Built-in Speed Test (Mbps / MBps)** *(New)* | **VERIFIED** | **VERIFIED** | N/A | Native Mobile Engine |
| **Queue Scheduling & Limits** | **VERIFIED** | **VERIFIED** | **VERIFIED** | **VERIFIED** |
| **Background Execution** | **Foreground Service** (`dataSync`) | **BGTaskScheduler** | System Tray / Background | Dedicated Tokio Runtime |
| **Progress Notifications** | **VERIFIED** (Live Speed & %) | **VERIFIED** (Native Actions & Alerts) | Native OS Notifications | Engine Event Stream |
| **Clipboard Link Detection** | **VERIFIED** (Live Auto-Detect & Actions) | **VERIFIED** (Native Paste & Alerts) | Supported via Tray / Grabber | N/A |
| **Sharesheet / Share Extension** | **VERIFIED** (`ACTION_SEND` / `VIEW`) | **VERIFIED** (Share Extension) | N/A | N/A |
| **Localization** | **VERIFIED** (English & Arabic RTL) | **VERIFIED** (English & Arabic) | 87 Languages (Upstream `i18n/`) | N/A |
| **User Interface** | Kotlin / Jetpack Compose | Swift / SwiftUI | Rust / `egui` | Headless Core / FFI |
| **BitTorrent Client** | Planned | Planned | **VERIFIED** | `crates/torrent` |
| **Browser Extension Integration** | Unsupported (Mobile) | Unsupported (Mobile) | **VERIFIED** | Native Host (`crates/nmhost`) |

---

## Brand Identity & Color Palette

The mobile frontends adhere to the calibrated Light/Dark high-contrast design tokens (eliminating purplish tint and standardizing on Brand Blue, True Emerald, and Neutral Slate):

### Mobile Edition Color Tokens
| Color Role | Name | Hex Code | Android Theme Token | Description |
| :--- | :--- | :--- | :--- | :--- |
| **Primary Action** | Brand Blue | `#1F63D6` / `#3B82F6` | `LightPrimary` / `DarkPrimary` | Primary buttons, active tabs, header highlights |
| **Active Transfer** | True Emerald | `#22C55E` / `#10B981` | `StateDownloading` | Speed indicators, active progress bars, success markers |
| **Speed Accent** | Cyan Stream | `#06B6D4` / `#0284C7` | `DarkAccentCyan` / `LightAccentCyan` | Network throughput monitors, speed test gauges, segments |
| **Surface Light** | Neutral Snow | `#F8FAFC` / `#FFFFFF` | `LightBackground` / `LightSurface` | High-contrast daylight cards and surfaces |
| **Surface Dark** | Neutral Slate | `#0B1120` / `#131C2E` | `DarkBackground` / `DarkSurface` | Clean dark mode backgrounds and elevated card surfaces |

### Semantic Download States
- 🟢 **Downloading:** True Emerald (`#22C55E`)
- 🔵 **Done (Complete):** Brand Blue (`#1F63D6`)
- 🟡 **Paused:** Warning Amber (`#F59E0B`)
- 🔴 **Failed:** Coral Red (`#EF4444`)
- 🟣 **Probing (Connecting):** Violet (`#8B5CF6`)
- ⚪ **Waiting (Queued):** Neutral Slate (`#64748B`)

*For full guidelines, see the [Design Tokens Specification](.agents/rules/DESIGN_TOKENS_AND_PALETTE.md).*

---

## Build Variants & Output Artifacts

### 1. Android Artifacts (`android/`, `applicationId = "com.hwaitechnology.mdm"`)
| Build Variant | Output File | Target Audience & Purpose |
| :--- | :--- | :--- |
| **Debug APK** | `app-debug.apk` | Local testing with debug logging and symbol tables. |
| **Release APK** | `app-release-unsigned.apk` / signed `.apk` | Direct sideloading and GitHub Releases distribution. |
| **Release AAB** | `app-release.aab` | Google Play App Bundle with ABI splits. |
| **Native Shared Libs** | `libmdm_mobile.so` | Compiled Rust JNI binaries for `arm64-v8a` and `x86_64`. |

### 2. Inherited Desktop Artifacts (`crates/app`)
| Platform | Distribution Format | Description |
| :--- | :--- | :--- |
| **Windows** | Inno Setup Installer (`.exe`) & Portable (`.zip`) | Self-contained executable with system tray & shell registration. |
| **Linux** | AppImage, `.deb`, `.rpm`, `.tar.gz` | Universal desktop packages. |
| **macOS** | Disk Image (`.dmg`) | Apple Silicon (`aarch64`) and Intel (`x86_64`). |

### 3. Browser Extensions (`extension/`)
| Browser Engine | Package Format | Distribution Channel |
| :--- | :--- | :--- |
| **Chromium** | `MisterDownloadManager-<v>-extension-chromium.zip` | Chrome, Edge, Brave, Opera, Vivaldi |
| **Firefox** | `MisterDownloadManager-<v>-extension-firefox.xpi` | Mozilla Add-ons & manual sideload |

---

## Release Signing & Distribution Compliance

### Automated Mobile Releases & GitHub Packages
Pushing a mobile release tag (e.g. `git tag v0.5.2-mobile.2 && git push origin v0.5.2-mobile.2`) or running **Actions → Mobile Release & Packages → Run workflow** ([`.github/workflows/android-release.yml`](.github/workflows/android-release.yml)) automatically:
1. Cross-compiles the Rust JNI libraries (`arm64-v8a` & `x86_64`).
2. Builds the installable **Android Full Edition APK** (`MDM-Mobile-<tag>-full.apk`) and **Google Play Edition AAB** (`MDM-Mobile-<tag>-play.aab`) with `SHA256SUMS.txt`.
3. Publishes a new **GitHub Release** with ready-to-install downloads.
4. Builds and publishes the reusable Android/Rust Docker builder image to **GitHub Packages (`ghcr.io/hwai-technology/download-manager-android`)**.

To sign release builds automatically in GitHub Actions, add `ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` under **Repository Settings → Secrets and variables → Actions**.

### Android Release Signing (Hwai Technology)
Release builds published from this repository are signed exclusively with **Hwai Technology's own Android signing keystore** — never with upstream's GPG release key. Provide signing credentials via environment variables (never commit keystores or secrets to Git):

```bash
export KEYSTORE_FILE=/path/to/hwai-release.keystore
export KEYSTORE_PASSWORD="your-keystore-password"
export KEY_ALIAS="mdm-mobile"
export KEY_PASSWORD="your-key-password"
```

### Artifact Checksum Verification
Verify downloaded release artifacts from [Hwai-technology/download-manager-android Releases](https://github.com/Hwai-technology/download-manager-android/releases) against the release `SHA256SUMS.txt`:

```bash
sha256sum -c SHA256SUMS.txt --ignore-missing
```

### GPLv3 & App Store Distribution Checklist
- **Distinct Application ID:** Android uses `applicationId = "com.hwaitechnology.mdm"` to avoid package collisions or impersonation conflicts with upstream's desktop/Android builds.
- **Corresponding Source (GPLv3 §6):** Every binary release (APK / AAB) corresponds directly to the public source code in [`Hwai-technology/download-manager-android`](https://github.com/Hwai-technology/download-manager-android), linked directly from the in-app **Settings → About** screen.
- **In-App Legal Notices (GPLv3 §5d):** Both Android and iOS apps display the dual copyright notice, modification notice, no-warranty disclaimer, full GPLv3 license text, and links to both this fork and the upstream repository.
- **Third-Party Store Policies:** When publishing to Google Play or Apple App Store, ensure store builds comply with platform-specific restricted content policies (for example, Google Play policies regarding YouTube media downloading).

---

## Repository Structure

```
download-manager-android/
├── Cargo.toml                         # Root Cargo workspace manifest (GPL-3.0-or-later)
├── LICENSE                            # GNU General Public License v3.0 (verbatim)
├── ATTRIBUTION.md                     # Provenance, dual copyright & third-party notices
├── CHANGELOG.md                       # Release & fork change history
├── package.json                       # Developer task scripts (npm run apk, bundle, build:libs)
├── compose.yaml                       # Multi-stage Docker build pipeline
├── Dockerfile.mobile                  # Multi-stage mobile container definition
├── CONTRIBUTING.md                    # Contribution guide & workflow
├── crates/
│   ├── mobile/                        # [Hwai Tech] Mobile FFI bridge, playlist & video metadata
│   │   └── src/                       # lib.rs, ffi.rs, playlist.rs, metadata.rs
│   ├── engine/                        # [Upstream Core] Multi-connection download engine
│   ├── app/                           # [Upstream] Native desktop application (egui / winit)
│   ├── cli/                           # [Upstream] Command line interface client
│   ├── labserver/                     # [Upstream] Local test server with fault-injection
│   ├── nmhost/                        # [Upstream] Native messaging host for browsers
│   └── torrent/                       # [Upstream] BitTorrent client engine (librqbit)
├── android/                           # [Hwai Tech] Native Android app (Kotlin / Jetpack Compose)
│   ├── app/                           # Presentation, Domain, Data, Services, EN/AR resources
│   │   └── src/main/jniLibs/          # Compiled libmdm_mobile.so (arm64-v8a, x86_64)
│   └── gradlew                        # Gradle build wrapper
├── ios/                               # [Hwai Tech] Native iOS app (Swift / SwiftUI)
│   └── MisterDownloadManager/         # Views, ViewModels, Share Extension, C-ABI FFI wrapper
├── extension/                         # [Upstream] Browser extensions (Chrome / Firefox)
├── tools/                             # Automation, packaging, and build scripts
└── docs/                              # Technical guides and architecture specs
```

---

## System Architecture & Data Flow

```mermaid
flowchart TD
    subgraph RustWorkspace["Rust Shared Core Workspace"]
        Engine["mdm-engine (Upstream Core)\n(Segmentation, Sockets, Checkpoints)"]
        MobileCore["mdm-mobile (Hwai Technology)\n(FFI Bridge, Playlists, Video Metadata, Scheduler)"]
        Engine --> MobileCore
        DesktopApp["mdm-app (Upstream Desktop)\n(egui GUI)"]
        Engine --> DesktopApp
    end

    subgraph AndroidPlatform["Android Native (Kotlin / Jetpack Compose)"]
        JNI["MdmNativeBridge\n(JNI Wrapper)"]
        AndroidRepo["DownloadRepositoryImpl"]
        AndroidService["DownloadForegroundService\n(Ongoing Notification)"]
        AndroidUI["Compose UI\n(Downloads, Playlists, Speed Test, Settings)"]

        JNI --> AndroidRepo
        AndroidRepo --> AndroidUI
        AndroidService --> JNI
    end

    subgraph IOSPlatform["iOS Native (Swift / SwiftUI)"]
        CABI["MdmMobileFFI\n(Swift C-ABI Wrapper)"]
        IOSRepo["DownloadRepositoryImpl"]
        BGManager["BackgroundExecutionManager\n(BGTaskScheduler)"]
        IOSUI["SwiftUI Views\n(Downloads, Playlists, Speed Test, Settings)"]

        CABI --> IOSRepo
        IOSRepo --> IOSUI
        BGManager --> CABI
    end

    MobileCore -- JNI Export (libmdm_mobile.so) --> JNI
    MobileCore -- C-ABI Export (mdm_mobile.h) --> CABI
```

---

## Build & Local Development Setup

### Local Android APK & AAB Build
The Android application can be compiled directly on Linux or macOS with standard Android development tools:

1. **Configure Environment Variables:**
   ```bash
   export JAVA_HOME="/path/to/java-17"
   export ANDROID_HOME="$HOME/Android/Sdk"
   export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/27.1.12297006"
   export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
   ```

2. **Add Rust Android Targets:**
   ```bash
   rustup target add aarch64-linux-android x86_64-linux-android
   ```

3. **Build Native JNI Libraries:**
   ```bash
   npm run build:libs
   # or: bash tools/build-android-libs.sh
   ```

4. **Build Android Debug APK or Release AAB:**
   ```bash
   npm run apk
   # Output: android/app/build/outputs/apk/debug/app-debug.apk

   npm run bundle
   # Output: android/app/build/outputs/bundle/release/app-release.aab
   ```

5. **Install on Connected Device / Emulator:**
   ```bash
   adb install -r android/app/build/outputs/apk/debug/app-debug.apk
   ```

---

### Docker Build Pipeline
Build without configuring Android SDK/NDK on your host machine:

```bash
# Build complete pipeline and export artifacts to ./build-output/
docker compose up --build
```

Target individual stages:
```bash
# Compile Android native .so libraries only
docker compose up --build android-libs

# Compile Android APKs only
docker compose up --build android-app
```

*For complete details, see [Docker Build Pipeline Documentation](docs/DOCKER_BUILD.md).*

---

### Desktop App Build
Compile and run the inherited native desktop application on Windows, Linux, or macOS:

```bash
cargo check -p mdm-app
cargo run -p mdm-app
```

---

### iOS Setup
1. Cross-compile the Rust static library for iOS:
   ```bash
   rustup target add aarch64-apple-ios x86_64-apple-ios aarch64-apple-ios-sim
   ./tools/build-ios-libs.sh
   ```
2. Open the Xcode project located at `ios/MisterDownloadManager/MisterDownloadManager.xcodeproj`.

---

## Contributing & Code Standards

We welcome community contributions! Please review our [**CONTRIBUTING.md**](CONTRIBUTING.md) guide before submitting a pull request.

### Pre-PR Verification Suite
```bash
# 1. Format verification
cargo fmt --all --check

# 2. Strict Clippy lint check
cargo clippy --workspace --all-targets -- -D warnings

# 3. Test suite execution
cargo test --workspace

# 4. English catalog synchronization
python tools/i18n/extract.py
git diff --exit-code -- i18n/en.tsv

# 5. Browser extension test suite
node tools/extension/test.mjs
```

---

## Download Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> Waiting : create_download()
    Waiting --> Probing : Concurrency Slot Available
    Probing --> Downloading : Server Responded & Range Verified
    Downloading --> Verifying : Data Transferred
    Verifying --> Completing : Checksum Matches
    Completing --> Done : Part File Renamed to Final File

    Downloading --> Paused : pause_download()
    Probing --> Paused : pause_download()
    Paused --> Waiting : resume_download()

    Downloading --> Failed : Network / IO Error
    Probing --> Failed : 4xx / 5xx / DNS Error

    Downloading --> Cancelled : cancel_download()
    Waiting --> Cancelled : cancel_download()
    Paused --> Cancelled : cancel_download()

    Done --> [*] : remove_download()
    Failed --> [*] : remove_download()
    Cancelled --> [*] : remove_download()
```

---

## Troubleshooting

1. **`UnsatisfiedLinkError` on Android:**  
   Ensure native libraries are compiled and present in `android/app/src/main/jniLibs/arm64-v8a/libmdm_mobile.so`. Run `npm run build:libs` to compile them.
2. **Missing Android Targets in Rust:**  
   Execute `rustup target add aarch64-linux-android x86_64-linux-android`.
3. **Android Studio SDK Path:**  
   Set `sdk.dir` in `android/local.properties` (ignored by Git).

---

## Maintainers, Contributors & License

### Mobile Edition Maintainers & Engineering Team (Hwai Technology)

<p align="center">
  <a href="https://github.com/Hwai-technology" title="Hwai Technology">
    <img src="art/contributors/hwai-technology.png" width="72" height="72" alt="Hwai Technology" />
  </a>
  &nbsp;&nbsp;
  <a href="https://github.com/Eng-Ahmet" title="Eng. Ahmet Asaad Hammoud">
    <img src="art/contributors/eng-ahmet.png" width="72" height="72" alt="Eng. Ahmet Asaad Hammoud" />
  </a>
  &nbsp;&nbsp;
  <a href="https://github.com/Eng-Maya" title="Eng. Maya Yazan Shakko">
    <img src="art/contributors/eng-maya.png" width="72" height="72" alt="Eng. Maya Yazan Shakko" />
  </a>
</p>

| Avatar | Contributor | Role & Original Contributions | Profile |
| :---: | :--- | :--- | :--- |
| <a href="https://github.com/Hwai-technology"><img src="art/contributors/hwai-technology.png" width="48" height="48" alt="Hwai Technology" /></a> | **Hwai Technology** | Mobile Edition Organization, Distribution & Ecosystem Lead | [@Hwai-technology](https://github.com/Hwai-technology) |
| <a href="https://github.com/Eng-Ahmet"><img src="art/contributors/eng-ahmet.png" width="48" height="48" alt="Eng. Ahmet Asaad Hammoud" /></a> | **Eng. Ahmet Asaad Hammoud** | Chief Software Architect & Lead Engineer — Native Android & iOS Architecture, `crates/mobile` FFI Core, Playlist & Video Metadata Systems, Speed Test, CI/CD & Security Hardening | [@Eng-Ahmet](https://github.com/Eng-Ahmet) |
| <a href="https://github.com/Eng-Maya"><img src="art/contributors/eng-maya.png" width="48" height="48" alt="Eng. Maya Yazan Shakko" /></a> | **Eng. Maya Yazan Shakko** | Core Logic Engineer & QA Specialist — Business Logic Implementation, Feature Workflows & Cross-Platform Verification | [@Eng-Maya](https://github.com/Eng-Maya) |

### Upstream Project & Original Author

| Avatar | Author | Original Project & Contributions | Profile |
| :---: | :--- | :--- | :--- |
| <a href="https://github.com/anefzaoui"><img src="art/contributors/anefzaoui.png" width="48" height="48" alt="Ahmed Nefzaoui" /></a> | **Ahmed Nefzaoui** | Original Creator & Maintainer of **Mister Download Manager** (`anefzaoui/misterdownloadmanager` — Core Rust Engine `crates/engine`, Desktop App `crates/app`, BitTorrent & Browser Extensions) | [@anefzaoui](https://github.com/anefzaoui) |

*Want to contribute? Check out our [Contribution Guidelines](CONTRIBUTING.md) to get started!*

### Copyright, Attribution & License

- **Upstream Core Engine & Desktop Foundation:** `Copyright (c) 2026 Ahmed Nefzaoui` — [anefzaoui/misterdownloadmanager](https://github.com/anefzaoui/misterdownloadmanager) (derived from `v0.5.2`)
- **Mobile Architecture, Native Android/iOS Frontends & Extended Features:** `Copyright (c) 2026 Hwai Technology` (Eng. Ahmet Asaad Hammoud, Eng. Maya Yazan Shakko) — [Hwai-technology/download-manager-android](https://github.com/Hwai-technology/download-manager-android)
- **License:** [GNU General Public License v3.0 or later (`GPL-3.0-or-later`)](LICENSE)
- **Privacy Policy:** [PRIVACY_POLICY.md](PRIVACY_POLICY.md)
- **Beta Feedback & Support:** [FEEDBACK.md](FEEDBACK.md)
- **Third-Party & Asset Notices:** [ATTRIBUTION.md](ATTRIBUTION.md)
- **Technical Reference:** [Mobile Architecture Specification](docs/MOBILE_ARCHITECTURE.md)
