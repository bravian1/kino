# Kino

Android phone + TV movie app powered by TMDB and OMDB, with a cinematic dark UI.

## Setup

1. Copy `.env.example` to `.env` and add your API keys:
   - [TMDB API key](https://www.themoviedb.org/settings/api) → `TMDB_API_KEY`
   - [OMDB API key](https://www.omdbapi.com/apikey.aspx) → `OMDB_API_KEY`
2. Ensure `local.properties` exists with your Android SDK path (Android Studio creates this automatically), or copy from `local.properties.example`.
3. Build:

```bash
cp .env.example .env   # then edit .env with your keys
./gradlew assembleDebug
```

Keys from `.env` are baked into `BuildConfig` at compile time. `.env` is gitignored — never commit it.

## Features

- **Watch Now** dashboard with auto-advancing hero carousel, play button, and content shelves
- Bottom tab navigation on phone; top bar on TV
- Debounced search for movies and TV shows
- Detail pages with TMDB + OMDB ratings, cast, and season/episode browsing for TV
- Personal library (watchlist) stored locally via Room
- Genre browsing with paging for Movies and TV Shows tabs
- WebView embed playback with multiple servers, auto-fallback, ad blocking, and PiP on phone
- First-run tip to set up AdGuard DNS for a cleaner streaming experience

## Run targets

- Phone emulator or device (touch)
- Android TV emulator or device (D-pad / remote focus)

Single APK supports both via `LEANBACK_LAUNCHER` and standard launcher intents.
