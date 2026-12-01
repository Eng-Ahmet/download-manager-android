# Attribution, Provenance & Third-Party Notices

This repository (`Hwai-technology/download-manager-android`) is an **independent, mobile-focused derivative work (fork)** of **Mister Download Manager (MDM)**, distributed under the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**.

---

## 1. Copyright & Modification Notice (GPLv3 §4 & §5)

- **Upstream Core Engine & Desktop Foundation:**
  - **Project:** [Mister Download Manager (`anefzaoui/misterdownloadmanager`)](https://github.com/anefzaoui/misterdownloadmanager)
  - **Base Version:** `v0.5.2`
  - **Copyright:** `Copyright (c) 2026 Ahmed Nefzaoui`
  - **License:** GNU General Public License, version 3 or later (`GPL-3.0-or-later`)
  - **Covered Components:** Core download engine (`crates/engine`), desktop GUI (`crates/app`), CLI (`crates/cli`), BitTorrent integration (`crates/torrent`), archive extraction (`crates/extract`), geolocation (`crates/geo`), IPC/remote/debrid/MCP/nmhost crates, browser extensions (`extension/`), translation catalogs (`i18n/`), and inherited desktop assets.

- **Mobile Edition, Native Frontends & Extended Features (Modified & Added November–December 2026):**
  - **Organization & Maintainers:** [Hwai Technology](https://github.com/Hwai-technology) — **Eng. Ahmet Asaad Hammoud** ([@Eng-Ahmet](https://github.com/Eng-Ahmet)) & **Eng. Maya** ([@Eng-Maya](https://github.com/Eng-Maya))
  - **Repository:** [Hwai-technology/download-manager-android](https://github.com/Hwai-technology/download-manager-android)
  - **Copyright:** `Copyright (c) 2026 Hwai Technology`
  - **License:** GNU General Public License, version 3 or later (`GPL-3.0-or-later`)
  - **Original Additions & Modifications:**
    - Native Rust mobile FFI core (`crates/mobile`: JNI for Android, C-ABI for iOS, queue snapshot scheduler).
    - Complete **Playlist Download Management** engine & UI (`crates/mobile/src/playlist.rs`, Android, iOS).
    - **Video Metadata Extraction** engine & mobile integration (`crates/mobile/src/metadata.rs`, Android, iOS).
    - Built-in **High-Precision Internet Speed Test** (Ping, Jitter, Download & Upload in Mbps/MBps with speedometer gauge) for Android and iOS.
    - 100% native **Android** application (`android/` — Kotlin, Jetpack Compose, Foreground Service, Sharesheet, Clipboard detection, EN/AR localization).
    - 100% native **iOS** application (`ios/` — Swift, SwiftUI, Share Extension, 1-to-1 UI/feature parity).
    - Mobile Docker build pipelines (`Dockerfile.mobile`, `compose.yaml`) and Android APK/AAB automation scripts.

**Independence Notice:** This fork is developed and maintained independently by Hwai Technology. It is **not affiliated with, endorsed by, or officially signed by** Ahmed Nefzaoui or the upstream Mister Download Manager project.

**No Warranty:** In accordance with GNU GPL v3.0 Sections 15 and 16, this software is distributed in the hope that it will be useful, **WITHOUT ANY WARRANTY**; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See [LICENSE](LICENSE) for full terms.

---

## 2. Third-Party Bundled Assets (Inherited Desktop & Geo Assets)

The following third-party assets are present in this repository and retain their original licenses and copyright notices:

| Asset | Author / Source | License | Repository Path |
| :--- | :--- | :--- | :--- |
| **Lucide Icons** | Lucide Icons & Contributors | ISC (`LICENSE` included) | `crates/app/assets/icons/lucide/` |
| **Tango Icon Theme** | The Tango Desktop Project | Public Domain (`README.txt` included) | `crates/app/assets/icons/tango/` |
| **Silk Icon Set 1.3** | Mark James | Creative Commons Attribution 2.5 (`readme.txt` included) | `crates/app/assets/icons/silk/` |
| **flag-icons** | Panayiotis Lipiridis & Contributors | MIT (`LICENSE` included) | `crates/app/assets/flags/`, `crates/geo/data/flags.png` (`LICENSE-flag-icons`) |
| **DB-IP IP to Country Lite** | DB-IP (`https://db-ip.com`) | Creative Commons Attribution 4.0 International (CC BY 4.0) | `crates/geo/data/ipcountry.bin.xz` (`SOURCE.txt`) |
| **Fluent UI System Icons** (Metro theme) | Microsoft Corporation | MIT (`LICENSE` included) | `crates/app/assets/themes/metro/icons/` |
| **Adwaita Icon Theme** | The GNOME Project | LGPL-3.0 (`LICENSE`, `COPYING` included) | `crates/app/assets/themes/adwaita/icons/` |
| **Breeze Icons** | Uri Herrera & KDE Visual Design Group | LGPL-3.0 (`LICENSE` included) | `crates/app/assets/themes/breeze/icons/` |
| **Additional Desktop Themes** (Aero, Aqua, Luna) | See individual `SOURCES.txt` files | See individual `SOURCES.txt` files | `crates/app/assets/themes/` |

---

## 3. Core Open-Source Libraries & Dependencies

This project builds on open-source libraries under their respective licenses, including:

- **Rust Ecosystem:** `tokio` (MIT), `reqwest` (MIT/Apache-2.0), `rustls` (Apache-2.0/ISC/MIT), `serde` / `serde_json` (MIT/Apache-2.0), `jni` (MIT/Apache-2.0), `egui` / `eframe` via upstream/storytold forks (MIT/Apache-2.0), `craft-libs` (MIT/Apache-2.0), `librqbit` (Apache-2.0).
- **Android Ecosystem:** Kotlin, Jetpack Compose, AndroidX, Material 3 (Apache-2.0), Gson (Apache-2.0).
- **iOS Ecosystem:** Swift & SwiftUI (Apple SDK system libraries).

For the complete upstream attribution table for desktop assets and icons, see upstream [`ATTRIBUTION.md`](https://github.com/anefzaoui/misterdownloadmanager/blob/main/ATTRIBUTION.md).
