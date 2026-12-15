# Lucid

![Lucid icon](fastlane/metadata/android/en-US/images/icon.png)

Lucid is a YouTube Music client with Spotify library integration and local playback. Sign in under **Integrations → Spotify** to bring your saved albums, tracks and playlists into Lucid. Lucid searches YouTube Music for the matching audio.

## Downloads

Open [Lucid Releases](https://github.com/sumitsah03690-bit/Lucid/releases) and expand **Assets** to find the build for your platform. See the [installation guides](docs/install/README.md) for compatibility, package checksums and iOS signing.

## Features

- Spotify library, playlists and personalized rows
- YouTube Music streaming, offline playback and synced lyrics
- Listen Together rooms, Wrapped recaps and local audio
- Android and iOS playback controls, with desktop builds for Windows, macOS and Linux

Feature availability varies by platform.

## Build from source

Use JDK 25 and follow the [development guide](docs/development.md) to install the SDK for your target. Use a Git checkout with the two public submodules.

```sh
git submodule update --init --recursive metroproto opusDecoder/src/main/jni/libopus
./gradlew :androidApp:assembleDebug
./gradlew :desktopApp:createDistributable
```

Build the iOS target in Xcode following the [iOS instructions](docs/development.md#ios). See the [contributor guide](docs/README.md) for project structure and checks.

## Credits

Lucid builds on [Meld](https://github.com/FrancescoGrazioso/Meld) by Francesco Grazioso.

Meld builds on [Metrolist](https://github.com/MetrolistGroup/Metrolist), originally created by [Mo Agamy](https://github.com/mostafaalagamy).

### Upstream Projects

- **InnerTune** — [Zion Huang](https://github.com/z-huang) · [Malopieds](https://github.com/Malopieds)
- **OuterTune** — [Davide Garberi](https://github.com/DD3Boh) · [Michael Zh](https://github.com/mikooomich)

### Libraries and Integrations

- [**Kizzy**](https://github.com/dead8309/Kizzy) — Discord Rich Presence implementation
- [**Better Lyrics**](https://better-lyrics.boidu.dev) — Time-synced lyrics with word-by-word highlighting
- [**SimpMusic Lyrics**](https://github.com/maxrave-dev/SimpMusic) — Lyrics data through the SimpMusic Lyrics API
- [**metroserver**](https://github.com/MetrolistGroup/metroserver) — Listen Together implementation
- [**MusicRecognizer**](https://github.com/aleksey-saenko/MusicRecognizer) — Music recognition and Shazam API integration

## Disclaimer

This project and its contents are not affiliated with, funded, authorized, endorsed by, or in any way associated with YouTube, Google LLC, Spotify AB, Qobuz, or any of their affiliates and subsidiaries.

Any trademark, service mark, trade name, or other intellectual property rights used in this project are owned by the respective owners.
