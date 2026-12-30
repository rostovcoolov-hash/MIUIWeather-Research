# Isolated original DEX / MGL bootstrap

The importer places the original APK's `classes.dex` at `app/src/main/assets/miui-original/classes.dex`, copies the original config/font assets to their original asset paths, and places the matching `libmglnative.so` in `app/src/main/jniLibs/arm64-v8a/`.

## Bootstrap helper

`OriginalMglRuntime.initialize(Context)`:

1. copies the original DEX from app assets into the app code-cache directory;
2. creates a `DexClassLoader` whose parent is the Android platform class loader, keeping original app/dependency classes isolated from the replacement app's Compose dependency versions;
3. supplies the app's native-library directory to that class loader;
4. creates the original `WeatherApplication` object, sets its public static singleton field `j`, and calls its `attachBaseContext` with a package-context wrapper;
5. loads `miuix.mgl.MglNative`, calls `init()` and reads `getVersion()`.

The original DEX confirms that `MglNative.init()` calls `System.loadLibrary("mglnative")`. The wrapper context reports package name `com.miui.weather2`, routes `getApplicationContext()` to the original Application object, uses the host's Resources object (whose raw IDs are kept stable by AAPT2), and exposes the original DEX class loader.

`createSurface(Context)` creates a host `GLSurfaceView` using this wrapper context. `attachRenderer(GLSurfaceView, View)` reflectively constructs original `u2.s`; its constructor installs `u2.m` as the GLSurfaceView renderer. The returned `SurfaceBridge` forwards resume, pause, release and weather-list calls to the original bridge.

## GL-thread constraint

The native MGL context is deliberately **not** created by `initialize()`. The original `MglContext.getInstance()` path must remain on the GL thread after EGL is current; the original renderer creates/accesses it from its `onSurfaceChanged` callback. Moving that call to the Activity/UI thread can fail before the surface exists.

## Remaining validation

This is a bootstrap path, not yet a verified weather-scene integration. Remaining requirements include:

- confirm `WeatherApplication.attachBaseContext` is sufficient for the renderer's global state without invoking the full app `onCreate()`;
- construct the original `u2.s` bridge on an ARM64 Android device and verify that `u2.m.onSurfaceCreated/onSurfaceChanged` complete;
- load the correct `SkyInstance` / `CloudInstance` list and weather/time parameters into `u2.s.C(List)`;
- verify pause/resume/release and GL-thread dispatch;
- validate visual output against the original APK.

The source helper is added, but no runtime success or exact visual parity is claimed until tested on-device.
