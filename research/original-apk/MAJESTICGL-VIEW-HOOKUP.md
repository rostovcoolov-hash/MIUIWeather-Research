# MIUI Weather — primary GL view hookup

Date: 2026-12-30  
Source: static DEX analysis of the user-supplied `MIUIWeatherGlobal.apk`.

## Confirmed screen wiring

The main screen uses a standard `android.opengl.GLSurfaceView` path:

1. `com.miui.weather2.ActivityWeatherMain.P2()` retrieves the GL view and overlay view with `Activity.findViewById(...)`.
2. `ActivityWeatherMain.P2()` calls `ActivityWeatherMain.J2(GLSurfaceView, View)`.
3. `ActivityWeatherMain.J2(...)` constructs `u2.s(GLSurfaceView, View)`.
4. `u2.s` constructs `u2.m(GLSurfaceView, View)`.
5. `u2.s` configures the GL surface:
   - `setEGLContextClientVersion(...)`
   - `setEGLConfigChooser(...)`
   - `setRenderer(u2.m)`
   - `setRenderMode(...)`
   - surface holder format
6. `u2.m` is the class implementing `GLSurfaceView.Renderer`; its callbacks are `onSurfaceCreated`, `onSurfaceChanged`, and `onDrawFrame`.

The resource table contains the main-view ID name `gl_majestic_view` (alongside `gl_snap_view` and `gl_texture_view`). This ties the renderer to the main weather screen rather than only to an isolated demo widget.

## Role split

| Class | Confirmed role |
|---|---|
| `ActivityWeatherMain` | Main weather screen; resolves the GL view and creates the renderer controller |
| `u2.s` | View/controller bridge; owns lifecycle, frame scheduling, and calls into `u2.m` |
| `u2.m` | Actual `GLSurfaceView.Renderer`; GL lifecycle and rendering |
| `u2.a1` | Scene renderer/controller and cloud/effect orchestration |
| `u2.o1` | Effect/uniform manager |
| `u2.u` | MGL render context and scene state |
| `y2.a` | Rendering facade called by `u2.m` |
| `z2.b` | Render-target wrapper |
| `w2.c` | MGL texture/resource loader |

## Why AnimGLTextureView is not the first integration target

`com.miui.weather2.majesticgl.anim.AnimGLTextureView` wraps the CanvasGL texture-view abstraction and exposes `setRender(CanvasGLRenderer)`. However, the main Activity's recovered construction path explicitly creates `u2.s`, which configures a normal `GLSurfaceView` with `u2.m` as its renderer. Therefore, the initial port should follow the `ActivityWeatherMain -> u2.s -> u2.m` path, not assume that `AnimGLTextureView` is the main weather scene.

## Integration implications

For a faithful implementation, preserve the lifecycle contract:

- create the MGL context only when the GL surface is created;
- rebuild camera and render targets on surface-size changes;
- issue scene/resource mutations on the GL thread (the original uses `GLSurfaceView.queueEvent`);
- keep pause/resume and cleanup behavior aligned with the original controller;
- preserve the original render mode and EGL configuration once their integer constants are fully decoded.

This report confirms the class wiring but does not yet decode every resource ID, EGL integer, or scene-loading branch. No APK with the original renderer has been built from this research yet.
