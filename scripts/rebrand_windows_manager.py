#!/usr/bin/env python3
"""Turns a checkout of MetrolistGroup/MetrolistManager into Lucid's installer.

The manager installs, updates, repairs and uninstalls the Windows desktop app, and every name it
goes by is written in its source: the registry keys, the installation directory, the launcher, the
release asset it downloads. Lucid's desktop app looks for its own (see DesktopUpdateManager.kt), so
the names are replaced before the build. Nothing else of the source changes.

Usage: rebrand_windows_manager.py <manager-source-directory>
"""

from __future__ import annotations

import sys
from pathlib import Path

# Go resolves the packages of the manager by this path; go.mod declares it and it stays.
MODULE = "github.com/MetrolistGroup/MetrolistManager"
KEPT = "\x00module\x00"

# In this order: the longer names first.
REPLACEMENTS = (
    ("com.metrolist.desktop", "com.sumitsah03690.lucid.desktop"),
    ("Metrolist-Desktop-windows.zip", "Lucid-Desktop-Windows.zip"),
    ("MetrolistGroup", "sumitsah03690-bit"),
    ("Metrolist", "Lucid"),
    ("metrolist", "lucid"),
    ("METROLIST", "LUCID"),
)

# What the desktop app and the release read, by the file that writes it. A manager whose source
# has moved on from the pinned commit fails here instead of building an installer the app ignores.
EXPECTED = {
    "internal/buildconfig/validate.go": ('"Lucid-Desktop-Windows.zip"',),
    "internal/installer/installer.go": ('"LucidManager.exe"', '"com.sumitsah03690.lucid.desktop"', '"Lucid.exe"'),
    "internal/payload/payload.go": ('"com.sumitsah03690.lucid.desktop"', '"Lucid.exe"'),
    "internal/winplatform/platform_windows.go": (
        r"`Software\Lucid\Desktop`",
        r"`Software\Microsoft\Windows\CurrentVersion\Uninstall\Lucid`",
        '"Programs", "Lucid"',
        '"Lucid.lnk"',
        '"DisplayName":          "Lucid Desktop"',
        '"Publisher":            "sumitsah03690-bit"',
        # Only Lucid's own data is removed with --purge-data, never Metrolist's.
        '"lucid"',
        'filepath.Join(localAppData, "Lucid", "WebView2")',
    ),
}


def rebrand(text: str) -> str:
    text = text.replace(MODULE, KEPT)
    for old, new in REPLACEMENTS:
        text = text.replace(old, new)
    return text.replace(KEPT, MODULE)


def main() -> int:
    if len(sys.argv) != 2:
        print(__doc__, file=sys.stderr)
        return 2
    root = Path(sys.argv[1])
    sources = sorted(p for p in root.rglob("*") if p.is_file() and p.suffix in {".go", ".manifest"})
    if not sources:
        print(f"No manager source in {root}", file=sys.stderr)
        return 1

    for path in sources:
        original = path.read_text(encoding="utf-8")
        changed = rebrand(original)
        if changed != original:
            path.write_text(changed, encoding="utf-8", newline="")
        if path.suffix == ".manifest" and "Metrolist" in path.name:
            path.rename(path.with_name(rebrand(path.name)))

    problems = []
    for path in sorted(p for p in root.rglob("*") if p.is_file() and p.suffix in {".go", ".manifest"}):
        left = path.read_text(encoding="utf-8").replace(MODULE, "")
        if "metrolist" in left.lower() or "metrolist" in path.name.lower():
            problems.append(f"{path.relative_to(root).as_posix()}: a Metrolist name is left")
    for name, wanted in EXPECTED.items():
        path = root / name
        text = path.read_text(encoding="utf-8") if path.is_file() else ""
        problems += [f"{name}: {item} is not there" for item in wanted if item not in text]
    if not (root / "LucidManager.exe.manifest").is_file():
        problems.append("LucidManager.exe.manifest is not there")

    for problem in problems:
        print(problem, file=sys.stderr)
    if problems:
        return 1
    print(f"Rebranded {len(sources)} files in {root}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
