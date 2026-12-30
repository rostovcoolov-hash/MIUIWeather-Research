# Original MIUI Weather renderer map

Source: user-provided `MIUIWeatherGlobal.apk` (package `com.miui.weather2`).

## Confirmed original rendering path

The APK's DEX contains a dedicated weather-scene package, not just generic weather icons:

- `com.miui.weather2.majesticgl.anim.AnimGLTextureView` — GL-backed animated view.
- `com.miui.weather2.majesticgl.object.SkyInstance` — sky scene object.
- `com.miui.weather2.majesticgl.object.CloudInstance` — cloud scene object.
- `com.miui.weather2.majesticgl.object.GlobalParam` — global scene/lightning parameters.
- `com.miui.weather2.majesticgl.object.SceneParam` — scene parameters.
- `com.miui.weather2.majesticgl.object.LightInfo` — lighting proportion.
- `com.miui.weather2.majesticgl.object.uniform.CloudLiteUniform`, `EffectUniform`, `SunUniform` — shader uniform parameter blocks.
- `com.miui.weather2.majestic.light.LightWeatherDrawable` — separate drawable weather effect path.

The original MGL Java package is `miuix.mgl`; the APK also includes `lib/arm64-v8a/libmglnative.so`.

## Confirmed JNI surface

The native library exports, among others:

- `Java_miuix_mgl_ZstcParser_nCreateZstcParser`
- `Java_miuix_mgl_ZstcParser_nParseZstc`
- `Java_miuix_mgl_TextureParser_nGetTextureFormat`
- `Java_miuix_mgl_TextureParser_nGetWidth`
- `Java_miuix_mgl_TextureParser_nGetHeight`
- `Java_miuix_mgl_Texture2D_nSetDataFromParser`
- `Java_miuix_mgl_ComputeMaterial_nSetDispatch`
- `Java_miuix_mgl_MglContext_nCreateMglContext`

DEX signatures confirm that `ZstcParser.parseFromBuffer(ByteBuffer)` invokes the native parser, and `Texture2D` has `createFromZstcBuffer`, `createFromZstcFile`, and `createFromZstcRes` entry points. The texture parser exposes decoded width, height, and format.

## Asset findings

- 68 `.zstc` resources are present.
- 69 shader source files (`.glsl` / `.comp`) are present.
- The two weather configuration JSON files define 8 sky presets and 14 weather/light profiles.
- Original Mitype font files are present.
- `.zstc` payloads do not begin with the standard Zstandard frame magic `28 b5 2f fd`; do not treat them as ordinary Zstandard archives. They must be passed to the original MGL parser on Android.

## Integration status

The Compose `WeatherScene.kt` is a temporary prototype and is **not** the original MIUI renderer. The successful CI build only confirms that this prototype compiles; it does not establish renderer parity.

The original resource tree and engine payload have been extracted into the companion archive `MIUIWeather-original-engine-pack.zip`. It contains the APK's `res/` tree, `resources.arsc`, `AndroidManifest.xml`, `assets/`, ARM64 MGL library, and `classes.dex`, with per-file SHA-256 hashes in its manifest.

A true integration still requires reconstruction of the original `majesticgl` scene lifecycle and the exact MGL Java wrapper API, then wiring those objects into the app's GL surface. Copying the native library, shaders, or textures alone is insufficient. Until that work is completed and visually compared against the original APK on-device, the app must not be described as an exact copy.
