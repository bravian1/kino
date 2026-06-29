# Kino

Android phone and TV app for browsing movies and TV shows, powered by [TMDB](https://www.themoviedb.org/) and [OMDB](https://www.omdbapi.com/). One APK works on touch devices and Android TV.

**Author:** Bravian Nyatoro  
**License:** [MIT](LICENSE)

---

## Features

- **Home** — hero carousel with play, trending shelves, and quick navigation
- **Browse & search** — movies, TV shows, genres, debounced search
- **Detail pages** — cinematic full-screen layout on TV/wide screens; trailers auto-play in the background after a few seconds on movies
- **Library** — local watchlist (Room), watched / unwatched filters
- **Player** — WebView embeds with multi-server fallback, ad blocking, immersive fullscreen, optional auto PiP on Home (phone)
- **TV** — D-pad focus, top navigation bar, episode sidebar with tap-to-play

---

## Screenshots

_Add screenshots via PR if you like — keep them in `docs/images/`._

---

## Quick start (developers)

### Requirements

- Android Studio Ladybug or newer (or JDK 17 + Android SDK 35)
- TMDB and OMDB API keys (free tiers)

### Setup

```bash
git clone <repository-url> kino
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
cp keystore.properties.example keystore.properties   # optional, for local release builds
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```

Run on a connected device:

```bash
./gradlew installDebug
```

---

## Installing on a device

Kino is sideloaded. Full step-by-step guides:

- **[Install via USB or Wi‑Fi (ADB)](docs/INSTALL.md)** — phones, tablets, and Android TV

Short version:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

Enable **Developer options → USB debugging** (and **Wireless debugging** for Wi‑Fi on Android 11+).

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

Stack: Kotlin, Jetpack Compose, Material 3, Hilt, Room, Retrofit, Coil, Navigation Compose.

---

## Configuration

| File | Purpose |
|------|---------|
| `.env` | TMDB + OMDB API keys (from `.env.example`) |
| `local.properties` | Android SDK path |
| `keystore.properties` | Optional release signing (see `keystore.properties.example`) |

---

## Contributing

Contributions are welcome. Please read **[CONTRIBUTING.md](CONTRIBUTING.md)** before opening a PR.

1. Fork the repo  
2. Create a branch  
3. Make your change and ensure `./gradlew assembleDebug` passes  
4. Open a pull request with a clear description  

---

## Disclaimer

Kino is a client for public movie/TV **metadata** and third-party **embed** players. It does not host video. Streaming availability and quality depend on external services. Users are responsible for complying with applicable laws and terms of service in their region. This project is provided for educational and personal use.

---

## License

Copyright © 2026 Bravian Nyatoro

Released under the [MIT License](LICENSE).
