# Exact renderer callback references from classes.dex

Source: `/mnt/data/files/MIUIWeatherGlobal.apk`, `classes.dex`. Parsed locally from the original DEX method tables and code items on 2026-12-30. This file records referenced methods, not a reconstructed Java implementation.

## `u2.m` — constructor

`u2.m(GLSurfaceView, View)` creates:

- `u2.o1` — effect/uniform manager;
- `u2.a1(GLSurfaceView)` — scene/render controller;
- weak references to the surface and overlay;
- internal collections used for render state/cache.

## `u2.s` — GL surface setup

The constructor's method references confirm the exact configuration operations:

- `GLSurfaceView.setEGLContextClientVersion(int)`
- `GLSurfaceView.setEGLConfigChooser(int,int,int,int,int,int)`
- `GLSurfaceView.setRenderMode(int)`
- `SurfaceHolder.setFormat(int)`
- `u2.m(GLSurfaceView, View)`
- `GLSurfaceView.setRenderer(Renderer)`

The setup also constructs `u2.b`, the view/size helper. The exact integer arguments should be read from the original instruction operands before hard-coding them in a port.

## `u2.m.onSurfaceCreated(GL10, EGLConfig)`

The call references in execution order include:

- `u2.m.e0()`
- `u2.u.b()`
- `GLSurfaceView.queueEvent(Runnable)`
- `w2.a.a()`
- `u2.m.B(boolean)`
- `u2.u()` constructor
- `u2.m.z(width,height)`
- constructors for `a3.k`, `a3.i`, `a3.j`, `a3.m`, and conditionally `a3.r`
- `y2.a.j(u2.u)`
- `Matrix.setIdentityM(float[], int)`

This is the GL-context initialization stage.

## `u2.m.onSurfaceChanged(GL10, int, int)`

The callback references:

- `u2.m.z(width,height)`
- `u2.u.n(width,height)`
- `u2.u.m(SceneParam)`
- `u2.u.g() -> MglContext`
- `SceneParam.e() -> Camera`
- `y2.a.c(float[], SceneParam, GlobalParam)`
- `u2.m.B(boolean)`
- several `z2.b(MglContext, width, height, ...)` render-target constructors.

The render targets are recreated/resized when the surface dimensions change.

## `u2.m.onDrawFrame(GL10)`

The callback references:

1. `u2.u.o()` — per-frame context update.
2. `a3.m.p(float[], boolean)` — atmospheric/background pass.
3. `u2.m.f0()` — scene/time update.
4. `u2.m.E(float)` and `u2.m.C(int)` — frame/render-state operations.
5. `z2.b.f() -> RenderTexture` and `RenderTexture.blit(...)` — intermediate composition.
6. `u2.a1.O0()` — scene/controller update.
7. `z2.b.a()` and `z2.b.k()` — render-target operations.
8. `y2.a.d(...)` — Majestic scene render call, receiving render targets, weather time/config, and render parameters.
9. another `RenderTexture.blit(...)` and `u2.m.I()` — final composition/cleanup.

This confirms a multi-pass scene renderer with intermediate render textures and a distinct scene draw call.

## `u2.s` lifecycle and GL-thread dispatch

- `e()`: `GLSurfaceView.onResume()`, then queues `u2.n(u2.m)`.
- `a()`: `GLSurfaceView.onPause()`, destroys drawing cache, then calls renderer cleanup.
- `G(Point,Point,Point)`: queues `u2.r` on the GL thread.
- `H(int,boolean)`: queues `u2.p`.
- `K(Bitmap)`: queues `u2.q`.
- `L(float)`: queues `u2.o`.
- `C(List)`: forwards weather/cloud data to `u2.m.G(List)`.

## Weather state and cloud graph

- `u2.m.A(int,String,boolean)` configures weather scene state and selects a `SkyInstance` through `w2.a.d(String)`.
- It obtains the sky's cloud list via `SkyInstance.e()` and calls `u2.a1.T0(SkyInstance, int, String)`.
- `SkyInstance` stores an ordered cloud list and sorts it with `CloudInstance.v()`.
- `CloudInstance` owns a `z2.a` renderer/effect object; cloud setters forward opacity/blur values to it.
- `CloudInstance.k(SceneParam)`, `p(SceneParam)`, and `q(SceneParam)` calculate scene-dependent values using camera/scene parameters.

## Integration status

The callback-level method reference graph is now mapped. The remaining hard work is instruction-level decoding of the methods and fields, mapping all resource IDs and configuration values, reconstructing the MGL Java wrapper layer, then integrating and validating on Android. Do not treat this reference map as a finished renderer port.
