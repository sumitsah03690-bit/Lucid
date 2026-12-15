<div align="center">
  <img src="assets/app-icons/lucid/desktop.png" width="144" alt="Lucid cyan and pink waveform">
  <h1>Lucid</h1>
  <p>Your Spotify library with playback from YouTube Music.</p>
  <p><a href="https://github.com/sumitsah03690-bit/Lucid/releases">Downloads</a> · <a href="docs/install/README.md">Installation</a> · <a href="#build-from-source">Build from source</a> · <a href="https://github.com/sumitsah03690-bit/Lucid/issues">Report a bug</a></p>
</div>

Lucid puts your saved albums, followed artists, liked tracks and Spotify playlists next to your YouTube Music library. It matches Spotify tracks to YouTube Music for audio. A free Spotify account works for library access.

## Downloads

### macOS 15+ · [Lucid 1.0.4 preview](https://github.com/sumitsah03690-bit/Lucid/releases/tag/macos-preview-v1.0.4)

| About This Mac shows | Download |
| --- | --- |
| Apple M-series chip | [Apple silicon DMG](https://github.com/sumitsah03690-bit/Lucid/releases/download/macos-preview-v1.0.4/lucid-desktop-macos-arm64-1.0.4.dmg) |
| Intel processor | [Intel DMG](https://github.com/sumitsah03690-bit/Lucid/releases/download/macos-preview-v1.0.4/lucid-desktop-macos-x64-1.0.4.dmg) |

[Verify checksums](https://github.com/sumitsah03690-bit/Lucid/releases/download/macos-preview-v1.0.4/SHA256SUMS) · [Installation guide](docs/install/macos.md)

This preview lacks Apple Developer ID signing and notarization. macOS may block it. New profiles start with history paused and account sync off. Existing settings may persist. Online features can still send data to providers.

### Android preview 1.0.2

[Release notes](https://github.com/sumitsah03690-bit/Lucid/releases/tag/android-preview-v1.0.2) · [SHA256SUMS](https://github.com/sumitsah03690-bit/Lucid/releases/download/android-preview-v1.0.2/SHA256SUMS)

> [!WARNING]
> This preview can send listening activity to YouTube Music and sync likes to Spotify when accounts are connected. It also supports manual crash log uploads. If you need read-only access, wait for a reviewed update. Keep Play Protect enabled.

**[Open Android release assets](https://github.com/sumitsah03690-bit/Lucid/releases/tag/android-preview-v1.0.2)** · [Download Lucid.apk](https://github.com/sumitsah03690-bit/Lucid/releases/download/android-preview-v1.0.2/Lucid.apk)

Windows, Linux and iOS downloads are pending. [All releases](https://github.com/sumitsah03690-bit/Lucid/releases)

## Features

### Library and discovery

- Browse Spotify playlists and folders, saved albums, liked tracks and followed artists.
- Create, reorder and edit Spotify playlists from the library. Those changes sync to your Spotify account.
- Browse Spotify recommendations on Home or switch to the Spotify-only view. Lucid can also build recommendations from listening history stored on your device.
- Search across services and pin favorite playlists, albums or artists for quick access.

### Playback

- Spotify tracks are matched to YouTube Music by title, artist, album and duration. Choose a different video from the track menu to correct a match.
- Shuffle large playlists, start a radio queue or resume a previous queue after reopening.
- Follow synced lyrics, download music for offline listening, cast to supported devices or start a Listen Together room.
- Browse local music on Android and desktop. You can add local tracks to the queue alongside streamed music.
- Explore your listening history in Wrapped. Android Auto, local files and certain download features vary by platform.

## Set up Spotify

1. Open the profile menu and go to **Integrations → Spotify**.
2. Sign in on Spotify's sign-in page. Your saved music appears in **Library** and recommendations appear in **Home**.
3. Use the Spotify filter in Library to see your Spotify collection. Open the integration settings to configure the Home feed and like synchronization.

Lucid stores your sign-in session locally. Backups omit session credentials, so sign in again after restoring a backup. YouTube Music sign-in is separate.

## Troubleshooting

| Situation | What to check |
| --- | --- |
| Spotify playlists are missing | Select the Spotify filter in Library and check whether the session has expired under Integrations. |
| A cover or live recording plays | Open the track menu and choose **Choose the YouTube version**. Your choice is saved for next time. |
| Playback stops when Android locks | Check Android's battery settings for Lucid and the playback guidance in the [Android guide](docs/install/android.md). |
| A build fails to open | Verify its checksum, confirm the OS version and architecture, then follow the platform guide. Include the asset filename and error in a [bug report](https://github.com/sumitsah03690-bit/Lucid/issues). |
| Moving from Meld on mobile | Export a backup in Meld, restore it in Lucid and sign in again. The apps have separate installation identities. |

## Build from source

Lucid is a Kotlin Multiplatform project. Install JDK 25 and the SDK for your platform, then run the commands for the target you want to build.

```sh
git clone --recurse-submodules https://github.com/sumitsah03690-bit/Lucid.git
cd Lucid
./gradlew :androidApp:assembleDebug
./gradlew :desktopApp:createDistributable
```

Build iOS with Xcode on macOS. See the [development guide](docs/development.md) for setup and [release documentation](docs/releasing.md) for packaging and signing. Lucid-specific code uses the `com.sumitsah03690.lucid` namespace. Inherited interoperability code keeps the upstream protocol identifiers.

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
