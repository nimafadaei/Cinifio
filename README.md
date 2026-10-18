# Cinifio (سینیفیو) • Cinema & Series Streaming Application

<p align="center">
  <img src="app/src/main/res/drawable/cinifio_logo.png" alt="Cinifio Logo" width="130" style="border-radius: 26px; box-shadow: 0 10px 30px rgba(255, 184, 0, 0.4);"/>
</p>

<h3 align="center">Next-Gen Cinema & Series Streaming Platform</h3>
<p align="center">
  <b>Android Native (Jetpack Compose) • iOS & Web Native PWA</b><br>
  <i>Designed & Developed with ❤️ by <b><a href="https://github.com/nimafadaei">Nima Fadaei</a></b></i><br>
  <sub>Forked & Extensively Enhanced from the open-source <a href="https://github.com/code3-dev/CCloud">CCloud</a> project by Hossein Pira</sub>
</p>

<div align="center">

  <!-- Platform -->
  <img src="https://img.shields.io/badge/Platform-Android%20%7C%20iOS%20PWA%20%7C%20Web-FFB800?style=for-the-badge&logo=android" alt="Platforms">

  <!-- Languages -->
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin" alt="Kotlin">
  <img src="https://img.shields.io/badge/Web-Vite%20%7C%20Vanilla%20JS-F7DF1E?style=for-the-badge&logo=javascript" alt="JavaScript">
  <img src="https://img.shields.io/badge/Proxy-PHP%20cURL%20Resilient-777BB4?style=for-the-badge&logo=php" alt="PHP">

  <!-- License -->
  <img src="https://img.shields.io/badge/License-GPL%20v3.0-blue?style=for-the-badge" alt="License">

  <br><br>

  <!-- Quick Download Actions -->
  <a href="https://github.com/nimafadaei/Cinifio/releases/latest">
    <img src="https://img.shields.io/github/v/release/nimafadaei/Cinifio?color=FFB800&label=Latest%20Release&style=for-the-badge" alt="Latest Release">
  </a>
  <a href="https://github.com/nimafadaei/Cinifio/releases/download/v2.0.0/Cinifio-universal-debug.apk">
    <img src="https://img.shields.io/badge/Download-Android%20APK%20(Universal)-00E5FF?style=for-the-badge&logo=android&logoColor=black" alt="Download Universal APK">
  </a>
  <a href="https://github.com/nimafadaei/Cinifio/releases/download/v2.0.0/Cinifio-arm64-v8a-debug.apk">
    <img src="https://img.shields.io/badge/Download-Android%20APK%20(ARM64)-00E5FF?style=for-the-badge&logo=android&logoColor=black" alt="Download ARM64 APK">
  </a>
  <a href="https://cinifio.nimaafadaei.ir" target="_blank">
    <img src="https://img.shields.io/badge/Launch-iOS%20%2F%20Web%20App-FF5252?style=for-the-badge&logo=apple&logoColor=white" alt="Launch iOS Web App">
  </a>

</div>

---

## 🌟 Overview & Highlights

**Cinifio** is a cutting-edge, high-performance streaming application designed to deliver an unforgettable cinematic experience on both Android devices and Apple iOS / Web platforms. 

Built upon the strong architectural foundations of **CCloud**, Cinifio has been completely reimagined with the **Obsidian Cinema Design System**, bringing glowing amber/cyan palettes, ultra-smooth micro-animations, animated cinema clapperboards, and a native **iOS Safari PWA** web experience to serve iPhone, iPad, and desktop users.

---

## ✨ Key Enhancements & New Features

### 🎨 Obsidian Cinema Design System & Visuals
- **Liquid Glass Floating Navigation Dock:** A sleek, blur-backed floating navigation bar with dynamic active-pill transitions and micro-spring bouncy animations.
- **Cinematic Clapperboard Loader:** Custom CSS and Compose animated clapperboard with clapping motion and director credits (`DIRECTOR: NIMA FADAEI`).
- **Typography & Font Engine:** Native Persian **Vazirmatn** font integration with configurable font sizes and subtitle styles.
- **Full Bilingual Localization:** Seamless instant switching between **Persian (فارسی)** and **English**, including layout direction (RTL/LTR) mirroring.

### 📱 Cross-Platform iOS & Web Experience
- **Native Progressive Web App (PWA):** Zero-install, full-screen standalone application for iPhone and iPad users without requiring the Apple App Store.
- **Persian iOS Installation Guide:** Step-by-step visual onboarding sheet and Persian infographic for adding Cinifio to the iOS Home Screen.
- **cPanel High-Resilience Proxy (`api.php`):** Multi-server fallback, automatic Gzip decompression, IPv4 resolution, and caching headers to bypass Iranian internet latency and DNS timeouts.
- **Secure Video Stream Proxy (`stream.php`):** Solves browser Mixed-Content blocking (HTTP to HTTPS) with full **HTTP Range Request** (`Accept-Ranges: bytes`) support for instant seeking and scrubbing.
- **1-Click External Player Integration for iOS:** Direct launch buttons for **VLC** (`vlc://`) and **Infuse** (`infuse://`) to play high-bitrate MKV video streams directly with native hardware decoders.

### 🎬 Content & Streaming Parity
- **Live Server Search:** Debounced instant query endpoint connecting to upstream database across tens of thousands of movies, series, and animations.
- **Infinite Scrolling & Pagination:** Automatic pagination with "Load More" controls and the "Obsidian Caught Up" footer.
- **Complete Series Seasons & Episodes:** Dynamic season tabs and episode lists with multi-quality source selector (4K UHD, 1080p, 720p, 480p, Dual Audio, Persian Subtitles).
- **Persistent Bookmarks:** Fast local storage bookmarking and favorites manager.

---

## 🛠️ Project Structure

```
Cinifio/
├── app/                              # Android Native Project (Kotlin + Jetpack Compose)
│   ├── src/main/java/com/pira/ccloud/
│   │   ├── components/               # Obsidian Cinema Bento Cards, Header, Clapper Loader
│   │   ├── navigation/               # Liquid Glass Navigation Dock
│   │   ├── screens/                  # Movies, Series, Search, Favorites, About Screens
│   │   ├── ui/theme/                 # Obsidian Canvas & Amber Palette Tokens
│   │   ├── utils/                    # LanguageUtils, StorageUtils, DownloadUtils
│   │   └── VideoPlayerActivity.kt    # ExoPlayer Cinema Engine
│   └── src/main/res/                 # Icons, Logos, Bilingual Strings (fa, en)
│
├── web/                              # iOS PWA & Web Platform (Vite + Vanilla JS)
│   ├── public/
│   │   ├── api.php                   # Multi-server upstream API proxy
│   │   ├── stream.php                # HTTPS video stream proxy with Range requests
│   │   ├── manifest.json             # PWA Webmanifest (standalone display)
│   │   ├── sw.js                     # Offline caching service worker
│   │   └── .htaccess                 # Apache / cPanel rewrite & gzip rules
│   ├── src/
│   │   ├── main.js                   # Web application state & streaming core
│   │   └── style.css                 # Obsidian Cinema CSS System
│   └── package.json
│
├── scripts/                          # Build & Deployment Utilities
│   └── generate_persian_guide.py    # Python headless browser infographic generator
└── README.md
```

---

## 🚀 Building & Running

### 📱 Android Application
1. Open the project in **Android Studio Ladybug** or newer.
2. Ensure Android SDK 34 (Android 14) is installed.
3. Build the debug or release APK:
   ```bash
   ./gradlew assembleDebug
   ```
4. Output APKs will be generated in `app/build/outputs/apk/debug/`.

### 🌐 Web / iOS PWA
1. Navigate to the `web` folder:
   ```bash
   cd web
   npm install
   ```
2. Start the local development server:
   ```bash
   npm run dev
   ```
3. Build for production (cPanel upload):
   ```bash
   npm run build
   ```
4. Upload contents of `web/dist/` directly into your web server's public root (`public_html` or subdomain folder).

---

## 👤 Author & Credits

- **Lead Designer & Developer:** **[Nima Fadaei](https://github.com/nimafadaei)**
  - Website: [nimaafadaei.ir](https://nimaafadaei.ir)
  - Gravatar: [gravatar.com/nimafadaei](https://gravatar.com/nimafadaei)
  - LinkedIn: [linkedin.com/in/nimafadaei](https://www.linkedin.com/in/nimafadaei)

- **Original Project Creator:** **[Hossein Pira](https://github.com/code3-dev)**
  - Original Repository: [code3-dev/CCloud](https://github.com/code3-dev/CCloud)

---

## 📄 License

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see the [LICENSE](LICENSE) file for details.
All upstream open-source licenses and attributions are respectfully preserved.
