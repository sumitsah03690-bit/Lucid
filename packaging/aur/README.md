# Arch package

Lucid publishes no AUR packages itself. This directory keeps recipes a maintainer can adopt: `packaging/aur/lucid-music-bin/` repackages the release AppImages for x86_64 and aarch64, and the repository's `aur/` directory holds the `lucid-music-git` source recipe, desktop file and build check.

The packages are called `lucid-music` to distinguish the music player from other software named Lucid. Neither recipe has been built on Arch yet, and no Linux release exists so far: `lucid-music-bin` carries `SKIP` where its checksums go until the first one.

The distribution generator copies this file and emits `aur/release.json` with the stable version, public release URLs and verified Linux AppImage SHA-256 hashes. Use those values for `pkgver` and `sha256sums_*` in `lucid-music-bin` on each release, and reset `pkgrel` to 1. The source recipe's `pkgver()` follows `appVersion` and Git history, so stable asset updates must not replace it.

Nothing publishes to AUR automatically. Regenerate `.SRCINFO` with `makepkg --printsrcinfo`, then copy `PKGBUILD` and `.SRCINFO` (plus `lucid-music.desktop` for `lucid-music-git`) into the AUR checkout and push. Generate the `lucid-music-git` `.SRCINFO` outside this repository, because inside it the recipe switches to the local tree.
