# Isolated original DEX / MGL bootstrap

The importer now places the original APK's `classes.dex` at `app/src/main/assets/miui-original/classes.dex` and the matching `libmglnative.so` in `app/src/main/jniLibs/arm64-v8a/`.

## Bootstrap helper

`OriginalMglRuntime.initialize(Context)`:

1. copies the original DEX from app assets into the app code-cache directory;
2. creates a `DexClassLoader` whose parent is the Android platform class loader, keeping original app/dependency classes isolated from the replacement app's Compose dependency versions;
3. supplies the app's native-library directory to that class loader;
4. loads `miuix.mgl.MglNative` and calls its `init()` method;
5. calls `MglNative.getVersion()`;
6. calls `MglContext.getInstance()` to force the first JNI context call.

The original DEX confirms that `MglNative.init()` calls `System.loadLibrary("mglnative")`, and `MglContext.getInstance()` calls the native context getter. The matching ARM64 library is required.

## Why this is only a bootstrap

Successfully loading the MGL JNI layer is a necessary test, not proof that the weather renderer is ready. The main renderer still requires:

- original `WeatherApplication` global state and context assumptions;
- the original `u2.s` view bridge and `u2.m` GLSurfaceView renderer;
- the original scene/configuration objects and lifecycle;
- compatible Android raw resource IDs (the AAPT2 stable-ID map now preserves them);
- correct renderer teardown and GL-thread dispatch.

The helper is intentionally not invoked from the main screen yet. The next validation step is to call it on an ARM64 Android device, then test construction of the original `u2.s` bridge with a host `GLSurfaceView`. No runtime success is claimed until that test is performed.

## Current state

- Original DEX import: implemented in the importer.
- Original raw resource ID mapping: recovered and wired into AAPT2 stable IDs.
- Isolated DEX/JNI bootstrap source: added.
- Original weather scene rendering: not yet integrated or verified.
