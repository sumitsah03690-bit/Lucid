# Install Lucid

Choose [Android](android.md), [iOS and iPadOS](ios.md), [Windows](windows.md), [macOS](macos.md) or [Linux](linux.md).

## Get the package

Download published packages from [Lucid Releases](https://github.com/sumitsah03690-bit/Lucid/releases). Expand **Assets** and choose the file for your device.

| Platform | Release asset or expected format |
| --- | --- |
| Android | [Lucid.apk](https://github.com/sumitsah03690-bit/Lucid/releases/download/android-preview-v1.0.2/Lucid.apk) |
| iPhone and iPad | `Lucid.ipa` |
| Windows x64 | EXE installer or x64 portable ZIP |
| Windows ARM64 | ARM64 portable ZIP |
| macOS 15+ | [Apple silicon DMG](https://github.com/sumitsah03690-bit/Lucid/releases/download/macos-preview-v1.0.4/lucid-desktop-macos-arm64-1.0.4.dmg) · [Intel DMG](https://github.com/sumitsah03690-bit/Lucid/releases/download/macos-preview-v1.0.4/lucid-desktop-macos-x64-1.0.4.dmg) |
| Linux | AppImage for x64 or ARM64 |

Choose the desktop package for your system architecture and check its checksum before opening it.

## Verify a download

Download `SHA256SUMS` from the same release. Calculate the package's SHA-256 digest before opening it. Enter the full path when prompted.

On Linux:

```sh
printf 'Downloaded file path: '
read -r package
sha256sum -- "$package"
```

On macOS:

```sh
printf 'Downloaded file path: '
read -r package
shasum -a 256 -- "$package"
```

On Windows, use PowerShell:

```powershell
$package = Read-Host 'Downloaded file path'
Get-FileHash -Algorithm SHA256 -LiteralPath $package
```

Compare all 64 hexadecimal characters with the matching entry in the checksum file. Letter case does not matter.

A mismatch means you should download the file again. Do not install a mismatched file. A checksum confirms that the file matches the published copy; it is not a code-signing certificate.

For Android or iOS, you can verify the APK or IPA on a computer before transferring it unchanged to the device. After installation, check the version in Lucid’s settings, open a song and confirm audible playback. Platform guides add checks for login and signing.

## Before updating or uninstalling

Export a backup from Lucid’s settings and keep it outside the installation directory or mobile app storage. Keep downloaded music separately if you need it. Do not assume a backup includes every downloaded audio file.

Use the same platform, architecture and installation method for updates. Avoid downgrading a database created by a newer version; see [downgrade safety](../crash-recovery.md). Uninstalling a mobile app deletes its local data. Removing a desktop application can leave settings, credentials, caches and downloaded music behind.

Lucid has separate Android and iOS app IDs. If you are moving from Meld, export a backup before installing Lucid and sign in again after restoring it.

If installation or startup still fails, include the package filename, app version, OS version, CPU architecture and exact error in a report to the [issue tracker](https://github.com/sumitsah03690-bit/Lucid/issues). For desktop failures, collect the [application log](../desktop.md#logs-and-profiling). Remove account details and tokens before sharing logs.
