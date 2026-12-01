# Privacy Policy — MDM Mobile

**Effective Date:** December 1, 2026  
**Application Name:** MDM Mobile (`com.hwaitechnology.mdm`)  
**Developer / Organization:** Hwai Technology ([github.com/Hwai-technology](https://github.com/Hwai-technology))  
**Source Code:** [github.com/Hwai-technology/download-manager-android](https://github.com/Hwai-technology/download-manager-android)  
**License:** GNU General Public License v3.0 or later (`GPL-3.0-or-later`)

---

## 1. Overview

**MDM Mobile** is an open-source, privacy-first native download manager developed and maintained by **Hwai Technology**.

**Short version:** We do **not** collect, store, sell, rent, or share any of your personal data. MDM Mobile contains **no advertisements**, **no analytics or telemetry SDKs**, **no user accounts**, and operates **no backend servers** that track your activity.

---

## 2. Information We Do Not Collect

Hwai Technology does **not** collect or receive:
- Personal identifiers (name, email address, phone number, advertising ID, or device IDs)
- Your download history, downloaded file names, URLs, or file contents
- Your clipboard contents
- Location data, contacts, photos, or crash analytics sent to external tracking services

---

## 3. Data Stored Locally on Your Device

All operational data stays **strictly on your device**:
- **App Preferences:** Theme selection (System / Light / Dark), notification preference, and clipboard link detection toggle are stored locally in Android private `SharedPreferences` (or iOS `UserDefaults`).
- **Downloaded Files & Resume Checkpoints:** Downloaded files and partial resume metadata (`*.mdm.json`) are saved locally in your device storage so transfers can pause and resume reliably.
- **Deletion:** You can remove downloads and associated files directly inside the app, clear app data in Android System Settings, or uninstall the app at any time to permanently erase all local app data.

---

## 4. Clipboard Access (Optional & Local Only)

When the **Clipboard Link Detection** feature is enabled in **Settings** (you can turn it off at any time), MDM Mobile checks copied text **strictly locally in device memory** solely to recognize `http://` and `https://` links and offer a quick download prompt.
- Non-URL clipboard text is ignored.
- Clipboard contents are **never transmitted, logged, or shared** with Hwai Technology or any third party.

---

## 5. User-Initiated Network Connections

MDM Mobile only accesses the network when **you explicitly initiate an action**:

1. **Downloads, Playlists & Media Metadata:**  
   When you start a download, inspect media metadata, or load a playlist, the app connects **directly** to the third-party server(s) specified in the URL you provided. Those destination servers receive standard network request data (such as your IP address and HTTP headers) according to their own privacy policies.
2. **Built-In Internet Speed Test (Cloudflare):**  
   Only when you manually tap **Start Speed Test** (or **Test Again**), MDM Mobile sends test download/upload traffic to **Cloudflare's public speed test endpoints** (`https://speed.cloudflare.com/__down` and `https://speed.cloudflare.com/__up`) to measure Ping, Jitter, Download speed, and Upload speed. Cloudflare processes standard connection metadata (such as your IP address) to run the measurement in accordance with [Cloudflare's Privacy Policy](https://www.cloudflare.com/privacypolicy/). Test results are displayed locally and are not sent to Hwai Technology.
3. **External Repository Links:**  
   If you tap **Source Code (Hwai Technology)** or **Upstream Core Project** in **Settings → About & Legal**, your device opens the corresponding GitHub URL in your web browser.

---

## 6. Permissions Explained (Android)

MDM Mobile requests only the minimum permissions required for its core features:

| Permission | Purpose |
| :--- | :--- |
| `INTERNET` | Perform user-initiated file downloads, playlist/metadata retrieval, and internet speed tests. |
| `ACCESS_NETWORK_STATE` | Check whether a network connection is available before and during transfers. |
| `POST_NOTIFICATIONS` | Display live download progress, speed, completion/error alerts, and optional clipboard link prompts. |
| `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_DATA_SYNC` | Keep active downloads running reliably in the background in compliance with Android 14+ foreground service rules. |

---

## 7. Data Security

- All HTTPS downloads and speed tests use standard TLS certificate verification via `rustls` and Android's platform certificate verifier.
- Because the entire application is open-source under **GPL-3.0-or-later**, anyone can audit the exact network and storage behavior in the public repository.

---

## 8. Children's Privacy

MDM Mobile does not knowingly collect any personal information from anyone, including children under the age of 13 (or the applicable digital consent age in your jurisdiction).

---

## 9. Changes to This Privacy Policy

We may update this Privacy Policy if new features change how data or permissions are handled. Any updates will be published in this file with an updated **Effective Date**.

---

## 10. Contact Us

If you have any questions or privacy inquiries regarding **MDM Mobile**, please contact **Hwai Technology**:
- **Email:** `info@hwai-technology.com`
- **GitHub Issues / Security:** [https://github.com/Hwai-technology/download-manager-android/issues](https://github.com/Hwai-technology/download-manager-android/issues)
- **Organization:** [https://github.com/Hwai-technology](https://github.com/Hwai-technology)
