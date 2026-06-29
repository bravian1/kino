<div align="center">

<img src="kino.png" alt="Kino" width="120" />

# Kino

**Movies & TV for Android phone and Android TV — one app, cinematic everywhere.**

Browse metadata from TMDB & OMDB, build a local library, and play through embed providers with a dark, lean-back UI.

[![License: MIT](https://img.shields.io/github/license/bravian1/kino?style=for-the-badge)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Platform-Android%20%7C%20TV-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK 24](https://img.shields.io/badge/minSdk-24-555?style=for-the-badge)](app/build.gradle.kts)
[![Target SDK 35](https://img.shields.io/badge/targetSdk-35-555?style=for-the-badge)](app/build.gradle.kts)

<br />

[![Issues](https://img.shields.io/github/issues/bravian1/kino?style=flat-square)](https://github.com/bravian1/kino/issues)
[![Pull Requests](https://img.shields.io/github/issues-pr/bravian1/kino?style=flat-square)](https://github.com/bravian1/kino/pulls)
[![Last commit](https://img.shields.io/github/last-commit/bravian1/kino?style=flat-square)](https://github.com/bravian1/kino/commits/main)

<br />

`android` · `kotlin` · `jetpack-compose` · `android-tv` · `material-design` · `tmdb` · `omdb` · `room` · `hilt` · `retrofit`

<br />

[**Clone**](https://github.com/bravian1/kino.git) · [**Install**](docs/INSTALL.md) · [**Contributing**](CONTRIBUTING.md) · [**License**](LICENSE)

</div>

---

## Table of contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Quick start](#quick-start-developers)
- [Install on device](#installing-on-a-device)
- [Project structure](#project-structure)
- [Configuration](#configuration)
- [Contributing](#contributing)
- [Disclaimer](#disclaimer)
- [License](#license)

---

## Features

| | |
|---|---|
| 🎬 **Home** | Hero carousel with play, trending shelves, quick navigation |
| 🔍 **Browse & search** | Movies, TV shows, genres, debounced search |
| 🖼️ **Detail pages** | Cinematic full-screen layout on TV/wide screens; background trailers on movies |
| 📚 **Library** | Local watchlist (Room), watched / unwatched filters |
| ▶️ **Player** | Multi-server WebView embeds, ad blocking, immersive fullscreen, auto PiP on Home (phone) |
| 📺 **Android TV** | D-pad focus, top bar nav, episode sidebar with tap-to-play |

---

## Screenshots

<p align="center">
  <img src="1.jpeg" width="260" alt="Home — hero carousel, trending, and popular shelves" />
  <img src="2.jpeg" width="260" alt="Detail — cinematic layout with play, library, and episodes" />
  <img src="3.jpeg" width="260" alt="Player — immersive fullscreen with Nova source" />
</p>

<p align="center">
  <sub>Home · Detail · Player</sub>
</p>

---

## Quick start (developers)

### Requirements

- Android Studio Ladybug or newer (or **JDK 17** + **Android SDK 35**)
- Free [TMDB](https://www.themoviedb.org/settings/api) and [OMDB](https://www.omdbapi.com/apikey.aspx) API keys

### Setup

```bash
git clone https://github.com/bravian1/kino.git kino
cd kino

cp .env.example .env
# Edit .env — add TMDB_API_KEY and OMDB_API_KEY

cp local.properties.example local.properties
# Edit sdk.dir if Android Studio did not create local.properties for you
```

Keys from `.env` are compiled into `BuildConfig` at build time. **Never commit `.env`.**

### Build

```bash
# Debug (quick testing)
./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk

# Release (shareable, signed if keystore.properties exists)
cp keystore.properties.example keystore.properties   # optional
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```

Install on a connected device:

```bash
./gradlew installDebug
```

---

## Installing on a device

Kino is **sideloaded** (not on Play Store). Full guide: **[docs/INSTALL.md](docs/INSTALL.md)**

**Easiest:** copy `app-release.apk` to your phone — USB cable, **Xender**, ShareIt, Drive, Telegram, or any method you normally use — then tap the file and install. Enable **Install unknown apps** for your file manager if prompted.

**Or use ADB** from a computer (great for Android TV and dev workflows):

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

For ADB, enable **Developer options → USB debugging** (and **Wireless debugging** on Android 11+ for Wi‑Fi).

---

## Project structure

```
app/src/main/java/com/kino/app/
├── core/           # Device utils, stream sources, preferences, API helpers
├── data/           # Retrofit, Room, repositories
├── domain/         # Models
├── di/             # Hilt modules
└── ui/             # Compose screens (home, browse, detail, player, …)
```

**Stack:** Kotlin · Jetpack Compose · Material 3 · Hilt · Room · Retrofit · Coil · Navigation Compose

---

## Configuration

| File | Purpose |
|------|---------|
| `.env` | TMDB + OMDB API keys (from `.env.example`) |
| `local.properties` | Android SDK path |
| `keystore.properties` | Optional release signing (see `keystore.properties.example`) |

---

## Contributing

Contributions welcome! Read **[CONTRIBUTING.md](CONTRIBUTING.md)** first.

1. Fork [bravian1/kino](https://github.com/bravian1/kino)
2. Create a branch
3. Ensure `./gradlew assembleDebug` passes
4. Open a pull request

---

## Disclaimer

Kino is a client for public movie/TV **metadata** and third-party **embed** players. It does not host video. Streaming availability and quality depend on external services. Users are responsible for complying with applicable laws and terms of service in their region. This project is provided for educational and personal use.

---

## License

Copyright © 2026 [Bravian Nyatoro](https://github.com/bravian1)

Released under the [MIT License](LICENSE).
