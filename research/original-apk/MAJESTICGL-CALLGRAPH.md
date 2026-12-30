# MIUI Weather MajesticGL renderer — DEX call-graph findings

Date: 2026-12-30  
Source: user-supplied `MIUIWeatherGlobal.apk`, package `com.miui.weather2`.  
This is static analysis of the APK's DEX tables and method references; it is not a claim that the reconstructed app has already been integrated or visually validated.

## Main discovery

The primary Majestic weather renderer is **not** `AnimGLTextureView` by itself. The key runtime classes are obfuscated:

- `u2.m` — the actual Android GL renderer. Its DEX class definition implements `android.opengl.GLSurfaceView.Renderer` and `y2.c`. It exposes the real callbacks `onSurfaceCreated`, `onSurfaceChanged`, and `onDrawFrame`.
- `u2.a1` — renderer/controller and scene orchestration object. It owns the weather scene update/draw operations and invokes the MGL render pipeline.
- `u2.o1` — effect/uniform collection and post-processing manager.
- `u2.u` — render-context holder: `MglContext`, `RenderTexture`, `SceneParam`, dimensions, and matrices.
- `y2.a` — renderer facade used by `u2.m`; delegates the weather draw and lifecycle operations to the Majestic pipeline.
- `z2.b` — render-target wrapper. It constructs with `MglContext` and dimensions and exposes `RenderTexture`/texture access.
- `z2.a` — cloud instance render/effect object, owned by `CloudInstance`.
- `w2.e` — scene/cloud construction helper; creates `CloudInstance` values from scene/configuration data.
- `w2.a` and `w2.h` — sky-instance cache/lookup helpers.
- `w2.c` — MGL texture/resource loader; includes a method returning `miuix.mgl.Texture2D`.

## GL lifecycle recovered from DEX method references

### `u2.m.onSurfaceCreated(GL10, EGLConfig)`

The method references show this setup sequence:

1. Initialize main-thread/handler work and reset scene/cache state.
2. Construct `u2.u` render context.
3. Read device/configuration values through `WeatherApplication` utility methods.
4. Initialize the scene camera/parameters via `u2.m.z(width,height)`.
5. Construct GL render passes: `a3.k`, `a3.i`, `a3.j`, `a3.m`, and `a3.r`.
6. Initialize `y2.a` with the render context.
7. Reset the model matrix.

### `u2.m.onSurfaceChanged(GL10, width, height)`

- Recomputes `SceneParam` and camera projection for the new dimensions.
- Updates `u2.u` dimensions and context.
- Calls `MglContext.reset()`.
- Obtains `Camera.getVPMatrix()`.
- Rebuilds multiple `z2.b` render targets at scaled dimensions.
- Updates the `y2.a` renderer facade.

### `u2.m.onDrawFrame(GL10)`

The draw loop references:

- atmospheric/background rendering (`a3.m`, `a3.i`, `a3.j`, `a3.k`);
- weather scene update and draw (`u2.m.f0()`, `u2.m.C(int)`);
- render-target composition and `RenderTexture.blit(...)`;
- Majestic scene drawing through `y2.a.d(...)`;
- final pass and frame completion.

The draw path is therefore a multi-pass GL renderer, not a 2D Canvas animation.

## Weather scene/configuration path

- `u2.m.A(int, String, boolean)` configures weather type and scene state.
- `u2.m.G(List)` processes city/weather data, obtains a `SkyInstance`, and uses `w2.e` to build clouds.
- `SkyInstance` owns an ordered list of `CloudInstance` objects.
- `CloudInstance` delegates its per-cloud render state to `z2.a`.
- `SceneParam` owns a `miuix.mgl.Camera` and scene projection parameters.
- `GlobalParam` includes lightning state (cloud, fade, light, process).
- `u2.o1` creates uniform/effect objects including cloud-lite, rain-front, and snow-front effects.

## Native asset path

The APK's `lib/arm64-v8a/libmglnative.so` exports JNI entrypoints for `miuix.mgl`, including context, camera, shader/material, texture, and ZSTC parser operations.

The Java API exposes:

- `ZstcParser.create()` / `parseFromBuffer(ByteBuffer)`
- `Texture2D.createFromZstcBuffer(ByteBuffer)`
- `Texture2D.createFromZstcFile(String)`
- `Texture2D.createFromZstcRes(int, Resources)`

The bundled `.zstc` files are MGL-specific assets; their headers do not match the standard Zstandard frame magic. Do not feed them to a generic `zstd -d` pipeline.

## What this changes in the reconstruction plan

The correct route is to port/reuse the original renderer stack, not to keep refining `WeatherScene.kt`:

1. Recover the complete `u2.m` / `u2.a1` / `y2.a` / `a3.*` call graph and the associated resource IDs.
2. Identify the exact renderer view construction path in the activity/layout layer.
3. Bring the required MGL Java classes and native library into a compatible Android module (including ABI and dependency checks).
4. Import the matching shaders, configs, textures, and scene assets.
5. Recreate the view lifecycle and weather-config inputs.
6. Build and compare on a real Android device against the original APK.

## Important distinction

`com.miui.weather2.majesticgl.anim.AnimGLTextureView` is a GL texture-view wrapper over the CanvasGL package. The DEX evidence identifies `u2.m` as a separate class implementing the standard `GLSurfaceView.Renderer` interface. Do not assume the wrapper is the primary renderer without tracing the actual layout/inflation and constructor path.

## Current status

- Confirmed: primary GL renderer class and callbacks; MGL context and render-target pipeline; weather scene/configuration path; original native library and ZSTC Java parser.
- Not yet done: complete decompilation, exact resource-ID mapping, full renderer port/integration, APK build with original renderer, and device screenshot parity testing.
