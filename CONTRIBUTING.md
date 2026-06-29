# Contributing to Kino

Thanks for your interest in helping. Kino is open source under the [MIT License](LICENSE). By contributing, you agree that your contributions will be licensed under the same terms.

**Maintainer:** Bravian Nyatoro

---

## Ways to contribute

- **Bug reports** — crashes, playback issues, UI glitches on phone or TV
- **Feature ideas** — open an issue first for larger changes so we can align on approach
- **Code** — fixes, UI polish, tests, documentation
- **Docs** — improve README, install guides, or comments where behavior is non-obvious

---

## Before you start

1. **Fork** the repository and **clone** your fork:

```bash
git clone https://github.com/bravian1/kino.git kino
cd kino
```

2. Copy config templates (never commit secrets):

```bash
cp .env.example .env
cp local.properties.example local.properties   # set sdk.dir to your Android SDK
```

3. Add API keys to `.env` (see [README](README.md)):
   - [TMDB API key](https://www.themoviedb.org/settings/api)
   - [OMDB API key](https://www.omdbapi.com/apikey.aspx)

4. Build and run:

```bash
./gradlew assembleDebug
./gradlew installDebug          # optional, if device is connected via adb
```

For a signed release APK locally, see `keystore.properties.example` (gitignored files — do not commit keystores or passwords).

---

## Development workflow

1. Create a branch from `main`:

```bash
git checkout -b fix/player-pip
# or
git checkout -b feature/tv-detail-layout
```

2. Make focused changes — one logical fix or feature per pull request when possible.
3. Match existing style:
   - Kotlin, Jetpack Compose, Hilt, Room, Retrofit
   - Keep diffs small; reuse patterns already in the codebase
   - No unrelated refactors in the same PR
4. Verify the project builds:

```bash
./gradlew assembleDebug
```

5. Push to your fork and open a **Pull Request** against `main`.

---

## Pull request checklist

- [ ] Builds with `./gradlew assembleDebug` (or `:app:assembleRelease` if you touched signing/build config)
- [ ] No secrets committed (`.env`, `local.properties`, `keystore.properties`, `release.keystore`)
- [ ] UI changes tested on **phone** and/or **TV** when relevant
- [ ] PR description explains **what** and **why**

---

## What not to commit

These are gitignored and must stay local:

| File | Reason |
|------|--------|
| `.env` | API keys |
| `local.properties` | Machine-specific SDK path |
| `keystore.properties` / `release.keystore` | Release signing |
| `*.apk` / `build/` | Build outputs |

Do not embed personal API keys in code or commit screenshots with keys visible.

---

## Streaming and third-party sources

Kino uses public metadata APIs (TMDB, OMDB) and embeds third-party streaming pages in a WebView. Contributors should not add hardcoded credentials, pirate-specific tooling, or anything that violates upstream terms of service. Keep server lists configurable and document behavior in code comments when non-obvious.

---

## Code of conduct

Be respectful and constructive in issues and reviews. Harassment or spam will not be tolerated.

---

## Questions

Open an issue on [GitHub](https://github.com/bravian1/kino/issues) for bugs and feature discussion. For install help, see [docs/INSTALL.md](docs/INSTALL.md).
