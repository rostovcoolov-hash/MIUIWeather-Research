# Original MajesticGL resource inventory

Source: `MIUIWeatherGlobal.apk`, Android resource table/archive entries. Inspected 2026-12-30.

## Counts

| Resource group | Count | Total stored size |
|---|---:|---:|
| GLSL / compute shaders | 69 | 159,684 bytes |
| MGL ZSTC payloads | 68 | 12,313,583 bytes |
| Weather config JSON files in assets | 2 | 251,935 bytes |

Important: the renderer resources are primarily packaged under `res/`, not `assets/`. An importer that copies only `assets/` will omit the shader and ZSTC payloads.

## Shader resources

The 69 shader files are stored under obfuscated resource filenames. Their source/uniform signatures indicate these functional groups:

- Atmospheric scattering / sky: `2a.glsl`, `3U.glsl`, `rs.glsl`.
- Cloud material and cloud-edge/noise processing: `PH.glsl`, `fn.glsl`, `64.glsl`, `8s.glsl`, `Yk.glsl`.
- Rain / water drops / precipitation: `sM.glsl`, `ER.glsl`, `X6.glsl`, `XM.glsl`, `sn.glsl`, `T_.glsl`.
- Snow / frost overlays: `GK.glsl`, `Dc.glsl`.
- Sun / solar corona / sky decoration: `gQ.glsl`, `0I.glsl`, `ww.glsl`, `Ip.glsl`.
- Blur / texture composition / post-processing: `IK.glsl`, `ef.glsl`, `p5.glsl`, `sx.glsl`, `BS.glsl`, `mD.glsl`, `vR.glsl`.
- Simple matrix, texture and geometry shaders make up the remaining files.
- Seven compute shaders (`.comp`) are included among the 69 shader resources. Six shader files are zero-byte placeholders in the APK resource archive and should not be treated as executable shader source.

The filenames are resource-table identifiers, not descriptive names. The classification above is inferred from shader source and uniform names; it is not a vendor-provided resource taxonomy.

## ZSTC payloads

There are 68 resources with the `.zstc` extension. They are consumed by the original MGL texture/parser path. Their headers do not match the standard Zstandard frame magic, so they must not be passed directly to a generic `zstd -d` command. Use the original `miuix.mgl.ZstcParser` / `Texture2D` pathway or a compatible implementation.

The ZSTC filenames are obfuscated Android resource names. Preserve the original names and resource IDs when reconstructing the resource table; renaming files without updating the DEX/resource references can break lookup.

## Integration checklist

1. Extract both `assets/config/*.json` weather configurations.
2. Preserve all 69 shader files with original resource IDs/names.
3. Preserve all 68 ZSTC payloads and their original resource IDs/names.
4. Recover the DEX resource lookup path used by MGL texture/shader loaders.
5. Keep the matching `lib/arm64-v8a/libmglnative.so`.
6. Verify every shader and texture can be resolved before starting the GLSurfaceView renderer.

## Status

This is a static resource inventory, not a renderer port. The original APK and the previously prepared engine pack preserve the source resources. The replacement app still needs the original DEX wrapper/lifecycle code and matching resource lookup behavior before it can render the same scenes.
