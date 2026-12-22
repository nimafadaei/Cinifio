<div align="center">

<img src="app/src/main/res/drawable/cinifio_logo.png" alt="Cinifio logo" width="120">

# Cinifio (سینیفیو)

A bilingual (Persian and English) movie and series player for Android, iOS and the web

[![Release](https://img.shields.io/github/v/release/nimafadaei/Cinifio)](https://github.com/nimafadaei/Cinifio/releases/latest)
[![Web](https://github.com/nimafadaei/Cinifio/actions/workflows/web.yml/badge.svg)](https://github.com/nimafadaei/Cinifio/actions/workflows/web.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

</div>

Cinifio is based on [CCloud](https://github.com/code3-dev/CCloud) by Hossein Pira. It adds a new design, a Persian and English interface, and a web app that can be installed on iPhone and iPad.

> [!NOTE]
> Cinifio does not host any video. It lists and plays content from third-party servers, which this project does not control. You are responsible for following the copyright law that applies to you.

## Get it

| Platform | How |
| --- | --- |
| Android 7.0+ | [Universal APK](https://github.com/nimafadaei/Cinifio/releases/download/v2.0.0/Cinifio-universal-debug.apk) or [ARM64 APK](https://github.com/nimafadaei/Cinifio/releases/download/v2.0.0/Cinifio-arm64-v8a-debug.apk) (debug builds) |
| iPhone and iPad | Open [cinifio.nimaafadaei.ir](https://cinifio.nimaafadaei.ir) in Safari, then **Share > Add to Home Screen** ([Persian picture guide](docs/ios-install-guide-fa.png)) |
| Web | [cinifio.nimaafadaei.ir](https://cinifio.nimaafadaei.ir) |

## Features

- Movies, series with seasons and episodes, and search
- Choice of quality for each title, where the source offers it
- Favorites saved on the device
- Persian and English, with right-to-left and left-to-right layouts
- Open a stream in VLC or Infuse on iOS

## Build

### Android

Open the project in Android Studio with Android SDK 36 and JDK 17, or run:

```bash
./gradlew assembleDebug
```

The APKs are written to `app/build/outputs/apk/debug/`.

### Web

Requires Node.js 22.

```bash
cd web
npm install
npm run dev      # local server
npm run build    # output in web/dist
```

See [web/README.md](web/README.md) for hosting.

## Project structure

| Path | Purpose |
| --- | --- |
| `app/` | Android app (Kotlin, Jetpack Compose, ExoPlayer) |
| `web/` | Web app (Vite, plain JavaScript) and its PHP proxies |
| `scripts/` | Gradle and Android SDK helpers, and the iOS guide generator |
| `docs/` | Images used in the documentation |

## Credits

- [Nima Fadaei](https://nimaafadaei.ir): Cinifio
- [Hossein Pira](https://github.com/code3-dev): the original [CCloud](https://github.com/code3-dev/CCloud) project

## License

[MIT](LICENSE). Copyright © 2025 Hossein Pira, © 2026 Nima Fadaei.
