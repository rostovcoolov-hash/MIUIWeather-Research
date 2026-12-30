#!/usr/bin/env python3
"""Import the original MIUI Weather engine payload from a user-owned APK.

Usage:
  python tools/import_original_engine.py /path/to/MIUIWeatherGlobal.apk

Copies the original MGL native library into Android jniLibs and the original
weather configs, fonts, shader sources, and .zstc files into app assets.
It deliberately does not decompile or modify the source APK.
"""
from __future__ import annotations
import hashlib
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEST_ASSETS = ROOT / "app/src/main/assets/miui-original"
DEST_JNI = ROOT / "app/src/main/jniLibs/arm64-v8a"
NATIVE = "lib/arm64-v8a/libmglnative.so"

def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()

def main() -> int:
    if len(sys.argv) != 2:
        print("Usage: python tools/import_original_engine.py /path/to/MIUIWeatherGlobal.apk")
        return 2
    apk = Path(sys.argv[1]).expanduser().resolve()
    if not apk.is_file():
        print(f"APK not found: {apk}")
        return 2

    manifest = []
    with zipfile.ZipFile(apk) as z:
        names = set(z.namelist())
        if NATIVE not in names:
            raise SystemExit(f"Missing expected ARM64 MGL library: {NATIVE}")
        selected = [
            n for n in z.namelist()
            if n == NATIVE
            or (n.startswith("assets/config/") and n.endswith(".json"))
            or n.startswith("assets/fonts/")
            or (n.startswith("res/") and n.lower().endswith((".glsl", ".comp", ".zstc")))
        ]
        for name in selected:
            data = z.read(name)
            if name == NATIVE:
                target = DEST_JNI / "libmglnative.so"
            else:
                relative = name.removeprefix("assets/").removeprefix("res/")
                target = DEST_ASSETS / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)
            manifest.append({
                "apk_path": name,
                "project_path": str(target.relative_to(ROOT)),
                "size": len(data),
                "sha256": sha256(data),
            })

    report = {
        "source_apk": apk.name,
        "source_sha256": sha256(apk.read_bytes()),
        "files": manifest,
    }
    out = DEST_ASSETS / "IMPORT-MANIFEST.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Imported {len(manifest)} original engine files.")
    print(f"Native library: {DEST_JNI / 'libmglnative.so'}")
    print(f"Assets: {DEST_ASSETS}")
    print("Note: importing assets does not yet wire the original MajesticGL renderer.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
