#!/usr/bin/env python3
"""Import original MIUI Weather MGL assets with their R.raw ID mapping.

Usage:
  python tools/import_original_engine.py /path/to/MIUIWeatherGlobal.apk

Copies the native library, weather configs/fonts, and all 139 original raw
resources under descriptive names. It does not decompile or patch the APK.
"""
from __future__ import annotations
import hashlib
import json
import sys
import zipfile
from pathlib import Path

from extract_raw_resource_map import extract as extract_raw_resource_map

ROOT = Path(__file__).resolve().parents[1]
DEST_ASSETS = ROOT / "app/src/main/assets/miui-original"
DEST_RAW = ROOT / "app/src/main/res/raw"
STABLE_IDS = ROOT / "app/stable-ids.txt"
APP_NAMESPACE = "com.rostovcoolov.miuweather"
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
            or n == "classes.dex"
            or (n.startswith("assets/config/") and n.endswith(".json"))
            or n.startswith("assets/fonts/")
        ]
        for name in selected:
            data = z.read(name)
            if name == NATIVE:
                target = DEST_JNI / "libmglnative.so"
            elif name == "classes.dex":
                target = DEST_ASSETS / "classes.dex"
            else:
                target = ROOT / "app/src/main/assets" / name.removeprefix("assets/")
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)
            manifest.append({
                "apk_path": name,
                "project_path": str(target.relative_to(ROOT)),
                "size": len(data),
                "sha256": sha256(data),
            })

        raw_map = extract_raw_resource_map(apk)
        for item in raw_map["resources"]:
            source = item.get("apk_path")
            if not source or source not in names:
                continue
            data = z.read(source)
            suffix = Path(source).suffix
            target = DEST_RAW / f"{item['resource_name']}{suffix}"
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)
            item["project_path"] = str(target.relative_to(ROOT))
            item["size"] = len(data)
            item["sha256"] = sha256(data)
            manifest.append({
                "apk_path": source,
                "resource_id": item["resource_id"],
                "resource_name": item["resource_name"],
                "project_path": str(target.relative_to(ROOT)),
                "size": len(data),
                "sha256": item["sha256"],
            })

    stable_lines = [
        f"{APP_NAMESPACE}:raw/{item['resource_name']} = {item['resource_id']}"
        for item in raw_map["resources"]
    ]
    STABLE_IDS.write_text("\n".join(stable_lines) + "\n", encoding="utf-8")

    raw_out = DEST_ASSETS / "raw-resource-map.json"
    raw_out.parent.mkdir(parents=True, exist_ok=True)
    raw_out.write_text(json.dumps(raw_map, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    report = {
        "source_apk": apk.name,
        "source_sha256": sha256(apk.read_bytes()),
        "files": manifest,
        "raw_resource_count": raw_map["count"],
        "raw_resource_map": str(raw_out.relative_to(ROOT)),
    }
    out = DEST_ASSETS / "IMPORT-MANIFEST.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Imported {len(manifest)} files including {raw_map['count']} original raw resource mappings.")
    print(f"Native library: {DEST_JNI / 'libmglnative.so'}")
    print(f"Original DEX: {DEST_ASSETS / 'classes.dex'}")
    print(f"Raw Android resources: {DEST_RAW}")
    print(f"Stable AAPT2 IDs: {STABLE_IDS}")
    print(f"Resource ID map: {raw_out}")
    print("Original raw resource IDs are assigned by AAPT2 through app/stable-ids.txt.")
    print("Note: this imports engine payloads; it does not yet wire the original renderer classes.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
