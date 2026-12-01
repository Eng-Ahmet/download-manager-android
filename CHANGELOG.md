# Changelog

All notable changes to **MDM Mobile — Mister Download Manager (Hwai Edition)** are documented in this file.

This project is an independent mobile fork derived from **[anefzaoui/misterdownloadmanager](https://github.com/anefzaoui/misterdownloadmanager) v0.5.2** (`Copyright (c) 2026 Ahmed Nefzaoui`, `GPL-3.0-or-later`), modified and extended by **Hwai Technology**.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- **Playlist Download Management** across Rust (`crates/mobile/src/playlist.rs`), Android (Kotlin/Compose), and iOS (Swift/SwiftUI) with discovery, queueing, retry-failed, and speed/ETA tracking.
- **Built-in High-Precision Internet Speed Test** (Ping, Jitter, Download & Upload in Mbps and MBps with speedometer gauge) for Android and iOS.
- **Video Metadata Extraction** (`crates/mobile/src/metadata.rs`) integrated with Android and iOS frontends.
- **Native iOS App Parity** (`ios/`) with 1-to-1 screen architecture, Share Extension, and Xcode AppIcon catalog.
- **Localization:** Full English and Arabic (RTL) localization on mobile.
- **License & Attribution Compliance:** Added [ATTRIBUTION.md](ATTRIBUTION.md), dual copyright notices, GPLv3 modification notices in README and in-app Settings screens, and distinct Android `applicationId` (`com.hwaitechnology.mdm`).

### Changed
- Calibrated mobile brand palette to Brand Blue (`#1F63D6`), True Emerald (`#22C55E`), and Neutral Slate across Android and iOS.
- Updated `README.md`, `Cargo.toml`, and `crates/mobile/Cargo.toml` to clearly distinguish upstream `anefzaoui/misterdownloadmanager` components from Hwai Technology's native mobile architecture and new features.

## [0.5.2-mobile] - 2026-11-23

### Added
- Native Android application (`android/`) built with Kotlin & Jetpack Compose, Foreground Service (`dataSync`), live progress notifications, clipboard link detection, and Android Sharesheet support.
- Zero-copy JNI and C-ABI mobile bridge crate (`crates/mobile`) with dedicated Tokio runtime and snapshot state serialization.
- Containerized mobile Docker build pipeline (`Dockerfile.mobile`, `compose.yaml`) and Android APK/AAB automation scripts.

### Changed
- Reused upstream `mdm-engine` (v0.5.2, `anefzaoui/misterdownloadmanager`) directly as the core multi-connection download acceleration engine for mobile targets.

## [0.5.2] - Upstream Base (`anefzaoui/misterdownloadmanager`)

- Derived from upstream **Mister Download Manager v0.5.2** by Ahmed Nefzaoui (`mdm-engine`, `mdm-app`, `mdm-torrent`, `mdm-cli`, `mdm-nmhost`, and Chromium/Firefox browser extensions) under `GPL-3.0-or-later`.
