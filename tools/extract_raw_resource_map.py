#!/usr/bin/env python3
"""Extract Android R.raw IDs, names and APK paths from resources.arsc."""
from __future__ import annotations
import argparse
import json
import struct
import zipfile
from pathlib import Path


def u16(data: bytes, off: int) -> int:
    return struct.unpack_from("<H", data, off)[0]


def u32(data: bytes, off: int) -> int:
    return struct.unpack_from("<I", data, off)[0]


def read_string_pool(data: bytes, off: int) -> tuple[list[str], int]:
    header_size = u16(data, off + 2)
    chunk_size = u32(data, off + 4)
    count = u32(data, off + 8)
    flags = u32(data, off + 16)
    strings_start = u32(data, off + 20)
    offsets = [u32(data, off + header_size + 4 * i) for i in range(count)]
    result = []
    for rel in offsets:
        p = off + strings_start + rel
        if flags & 0x100:  # UTF-8
            def length(pos: int) -> tuple[int, int]:
                first = data[pos]
                pos += 1
                if first & 0x80:
                    return (((first & 0x7f) << 8) | data[pos]), pos + 1
                return first, pos
            _, p = length(p)  # UTF-16 character count
            byte_count, p = length(p)
            result.append(data[p:p + byte_count].decode("utf-8", "replace"))
        else:  # UTF-16
            n = u16(data, p)
            result.append(data[p + 2:p + 2 + n * 2].decode("utf-16le", "replace"))
    return result, chunk_size


def extract(apk: Path) -> dict:
    with zipfile.ZipFile(apk) as z:
        arsc = z.read("resources.arsc")
        global_strings, _ = read_string_pool(arsc, 12)
        total_size = u32(arsc, 4)
        pos = 12
        records = []
        package_name = None
        while pos < total_size:
            chunk_type = u16(arsc, pos)
            chunk_header_size = u16(arsc, pos + 2)
            chunk_size = u32(arsc, pos + 4)
            if chunk_type == 0x0200:  # RES_TABLE_PACKAGE_TYPE
                package_id = u32(arsc, pos + 8)
                package_name = arsc[pos + 12:pos + 268].decode("utf-16le", "ignore").rstrip("\0")
                type_strings_off = u32(arsc, pos + 268)
                key_strings_off = u32(arsc, pos + 276)
                type_id_offset = u32(arsc, pos + 284)
                key_strings, _ = read_string_pool(arsc, pos + key_strings_off)
                child = pos + chunk_header_size
                end = pos + chunk_size
                while child < end:
                    child_type = u16(arsc, child)
                    child_header = u16(arsc, child + 2)
                    child_size = u32(arsc, child + 4)
                    if child_type == 0x0201:  # RES_TABLE_TYPE_TYPE
                        type_id = arsc[child + 8]
                        if type_id + type_id_offset == 16:  # raw resource type
                            entry_count = u32(arsc, child + 12)
                            entries_start = u32(arsc, child + 16)
                            for entry_index in range(entry_count):
                                entry_offset = u32(arsc, child + child_header + 4 * entry_index)
                                if entry_offset == 0xffffffff:
                                    continue
                                entry = child + entries_start + entry_offset
                                entry_size = u16(arsc, entry)
                                key_index = u32(arsc, entry + 4)
                                value = entry + entry_size
                                value_type = arsc[value + 3]
                                value_data = u32(arsc, value + 4)
                                if key_index >= len(key_strings):
                                    continue
                                apk_path = global_strings[value_data] if value_type == 3 and value_data < len(global_strings) else None
                                resource_id = (package_id << 24) | ((type_id + type_id_offset) << 16) | entry_index
                                records.append({
                                    "resource_id": f"0x{resource_id:08x}",
                                    "resource_name": key_strings[key_index],
                                    "apk_path": apk_path,
                                })
                    child += child_size
            pos += chunk_size
        if not package_name:
            raise ValueError("No Android resource package found")
        return {
            "source_apk": apk.name,
            "package": package_name,
            "resource_type": "raw",
            "count": len(records),
            "resources": records,
        }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("apk", type=Path)
    parser.add_argument("-o", "--output", type=Path, default=Path("raw-resource-map.json"))
    args = parser.parse_args()
    result = extract(args.apk)
    args.output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"{result['count']} {result['resource_type']} resources from {result['package']} -> {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
