# Disassemble the original MIUI Weather DEX

This script uses the pinned Smali/Baksmali disassembler to convert every `classes*.dex` file in the supplied APK into Smali assembly. It does not modify the APK.

## Run in Codespaces

Upload the original APK to the Codespace (for example, to `/workspaces/MIUIWeather-Research/MIUIWeatherGlobal.apk`), then run:

```bash
cd /workspaces/MIUIWeather-Research
chmod +x tools/disassemble_original_dex.sh
./tools/disassemble_original_dex.sh ./MIUIWeatherGlobal.apk
```

Output is written under `research/decompiled/smali/`, with one folder per DEX file. The script downloads Baksmali 2.5.2 from Maven Central on first use and reuses the JAR on later runs. Java, curl, and unzip are required.

## First files to inspect

- `classes/u2/m.smali` — actual `GLSurfaceView.Renderer`, including `onSurfaceCreated`, `onSurfaceChanged`, and `onDrawFrame`.
- `classes/u2/s.smali` — configures the GL view and attaches `u2.m` using `setRenderer`.
- `classes/u2/a1.smali` — scene/controller and render-pass orchestration.
- `classes/u2/o1.smali` — effect/uniform management.
- `classes/y2/a.smali` — renderer facade.
- `classes/w2/e.smali` — cloud/scene object construction.
- `classes/w2/c.smali` — texture/resource loading.

Smali preserves the original method instructions and resource/method references. It is not decompiled Java source, but it is a reproducible foundation for accurately translating the renderer. The current Compose prototype is not replaced by this script, and no original-renderer APK is claimed until integration and device comparison are complete.
