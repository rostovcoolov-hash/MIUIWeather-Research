#!/usr/bin/env bash
set -euo pipefail

APK_PATH="${1:-}"
OUT_DIR="${2:-research/decompiled/smali}"
BAKSMALI_VERSION="2.5.2"
TOOLS_DIR=".tools"
JAR="$TOOLS_DIR/baksmali-$BAKSMALI_VERSION.jar"

if [[ -z "$APK_PATH" || ! -f "$APK_PATH" ]]; then
  echo "Usage: $0 /path/to/MIUIWeatherGlobal.apk [output-directory]" >&2
  exit 2
fi

mkdir -p "$TOOLS_DIR" "$OUT_DIR"
if [[ ! -s "$JAR" ]]; then
  curl -fL --retry 3 \
    "https://repo.maven.apache.org/maven2/org/smali/baksmali/$BAKSMALI_VERSION/baksmali-$BAKSMALI_VERSION.jar" \
    -o "$JAR"
fi

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

mapfile -t DEX_FILES < <(unzip -Z1 "$APK_PATH" | grep -E '^classes([0-9]+)?\.dex$' | sort -V)
if [[ ${#DEX_FILES[@]} -eq 0 ]]; then
  echo "No classes*.dex files found in APK" >&2
  exit 1
fi

for DEX_ENTRY in "${DEX_FILES[@]}"; do
  STEM="${DEX_ENTRY%.dex}"
  DEST="$OUT_DIR/$STEM"
  mkdir -p "$DEST"
  unzip -p "$APK_PATH" "$DEX_ENTRY" > "$TMP_DIR/$DEX_ENTRY"
  echo "Disassembling $DEX_ENTRY -> $DEST"
  java -jar "$JAR" disassemble "$TMP_DIR/$DEX_ENTRY" -o "$DEST"
done

echo
echo "Done. Smali output: $OUT_DIR"
echo "Primary renderer classes to inspect:"
echo "  u2/m.smali       (GLSurfaceView.Renderer callbacks)"
echo "  u2/s.smali       (GLSurfaceView setup/lifecycle bridge)"
echo "  u2/a1.smali      (scene renderer/controller)"
echo "  u2/o1.smali      (effect/uniform manager)"
echo "  y2/a.smali       (renderer facade)"
