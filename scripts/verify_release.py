from pathlib import Path
import hashlib
import json
import sys

root = Path(sys.argv[1])
version = sys.argv[2]
assets = json.loads((root / "release.json").read_text()).get("assets", [])
by_name = {entry["name"]: entry for entry in assets}
expected = {
    "Lucid.apk", "Lucid.ipa", "Lucid-Desktop-Windows.zip", "Lucid-Desktop-Windows-arm64.zip",
    f"lucid-installer-windows-x64-{version}.exe", "lucid-altstore.json",
    *(f"lucid-desktop-macos-{arch}-{version}.dmg" for arch in ("x64", "arm64")),
    *(f"lucid-desktop-linux-{arch}-{version}.AppImage" for arch in ("x64", "arm64")),
}
missing = expected.difference(by_name)
if missing:
    raise SystemExit(f"Missing release assets: {', '.join(sorted(missing))}")
checksums = {}
for line in (root / "SHA256SUMS").read_text().splitlines():
    checksum, name = line.split(maxsplit=1)
    checksums[name.lstrip("*")] = checksum
if set(checksums) != expected:
    raise SystemExit("Checksum manifest does not match the package list")
for name in sorted(expected):
    entry = by_name[name]
    if entry["size"] <= 0 or entry["state"] != "uploaded":
        raise SystemExit(f"Asset not uploaded: {name}")
    digest = entry.get("digest")
    if digest and digest != f"sha256:{checksums[name]}":
        raise SystemExit(f"GitHub digest differs from build checksum: {name}")
    if (root / name).is_file() and hashlib.file_digest((root / name).open("rb"), "sha256").hexdigest() != checksums[name]:
        raise SystemExit(f"Download failed checksum verification: {name}")
    print(name, entry["size"])
