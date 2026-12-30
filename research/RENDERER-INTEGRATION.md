# Original MIUI Weather renderer integration findings

Source APK: `base.zip` from release `Apk` (package `com.miui.weather2`, version `G-16.0.6.1`, versionCode `16000601`, minSdk 24, targetSdk 34).

Analysis artifact: GitHub Actions run [52761346173](https://github.com/rostovcoolov-hash/MIUIWeather-Research/actions/runs/52761346173), artifact `miui-jadx-decompiled`. JADX produced 4,587 Java source files; Apktool decoded the manifest and resources.

## Confirmed original screen structure

- Main activity: `com.miui.weather2.ActivityWeatherMain`.
- Layout: `res/layout/activity_main.xml`.
- The layout root contains `ActivityWeatherMainFrameLayout`; its first major child is `android.opengl.GLSurfaceView` with ID `gl_majestic_view`.
- The GL surface is layered with `gl_snap_view`, refreshable content, title bar, city pager, temperature card, view stubs, and click mask.
- The activity finds `gl_majestic_view` and calls `J2(surface, findViewById(R.id.gl_snap_view))`; `J2` constructs `new u2.s(surface, snapView)`.
- The same activity configures a `WeatherMainViewPager` with the original city-page adapter and the original title/temperature/refresh views. The renderer is one part of a larger Activity and resource graph, not a self-contained widget.

## Renderer bridge and lifecycle

Class `u2.s` is the bridge implementing `y2.c`. Its constructor:
1. Constructs `u2.m` with the GL surface and snapshot view.
2. Sets EGL client version 3.
3. Sets an 8/8/8 color configuration.
4. Registers `u2.m` as the `GLSurfaceView.Renderer`.
5. Uses render mode 0 (when-dirty) and configures the holder format.
6. Creates the frame-rate helper.

Bridge methods confirmed from decompiled source:
- `C(List<CityData>)` forwards the complete city list to `u2.m.G`.
- `F(String, int, boolean)` forwards city/scene selection to `u2.m.X`.
- `e()` resumes the GLSurfaceView and queues renderer resume.
- `a()` pauses the GLSurfaceView and renderer.
- `D()` releases renderer resources.
- `K(Bitmap)`, `G(Point, Point, Point)`, `H(int, boolean)`, `I(float)`, `J(float)`, and `L(float)` forward additional visual inputs.

The bridge drives rendering with `Choreographer` and calls `requestRender()` for the when-dirty surface. It is not a continuously animated Canvas view.

## Native MGL dependency

- Java binding package: `miuix.mgl` (classes are present in the original DEX).
- Native library: `lib/arm64-v8a/libmglnative.so`.
- `MglNative.init()` calls `System.loadLibrary("mglnative")`; `miuix.mgl.utils.NativeObject` invokes this during native-object initialization.
- `u2.u` creates an `MglContext`, attaches it to the weather scene helper, and creates a default transparent `RenderTexture`.
- Native exports include JNI bindings for `MglContext`, `RenderTexture`, `Camera`, `Material`, texture/mesh primitives, and physics bindings.

## Original weather-scene inputs

The renderer does not accept just a weather icon/code. `u2.m.G(List<CityData>)` validates the city list, obtains `WeatherData` and `RealtimeData`, maps weather types through `WeatherType.getBgV12WeatherType`, and loads/cache-selects `SkyInstance` scene data through the original `w2` and `majestic.common` pipeline. The selected scene is later configured by `u2.m.X` / `Q`.

This means a faithful integration must preserve the original data structures and scene/config/assets pipeline. Feeding a fabricated `CityData` object or a weather code alone is not a valid integration.

## Integration constraints and next implementation boundary

The current host app is a separate Compose app under package `com.rostovcoolov.miuweather`. Its current launcher is `MainActivity`; its Gradle dependencies are Compose-focused. It does not currently contain the original MIUI application graph, original resources/R IDs, original base Activity classes, data/network layers, or MIUIX appcompat stack.

Therefore, copying only `u2.s`, `u2.m`, or `libmglnative.so` into the host app cannot produce the original screen. The decompiled original Activity also depends on thousands of classes and resources, and the original package's manifest/components and app initialization.

Recommended next sequence:
1. Inventory exact class/resource dependencies reachable from `ActivityWeatherMain`, `u2.s`, `u2.m`, `w2`, and `miuix.mgl`.
2. Identify which dependencies are portable Android/AndroidX code and which require MIUI framework or privileged services.
3. Recover the original MGL scene assets/configs and map their resource IDs and asset paths.
4. Choose an integration boundary based on that inventory: a dedicated isolated renderer module with explicitly ported dependencies, or a full original-app reconstruction/repackage. Do not attempt to load the original DEX wholesale into the Compose app until classloader, resource, manifest, and package constraints are solved.
5. Build a minimal GL smoke test that loads `libmglnative.so`, creates/destroys `MglContext`, and creates the original render texture before attempting the full weather scene.
6. Only call the result an original-renderer integration after it runs on a real Android device and displays an original scene.

## Current verified state

- JADX decompilation workflow: success.
- Apktool manifest/resource decode: success.
- Android CI debug APK workflow: success.
- Original renderer: reverse-engineered statically; **not yet integrated or runtime-tested in the host app**.
