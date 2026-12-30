# Original weather configuration bootstrap

Source: original DEX method bodies in `MIUIWeatherGlobal.apk/classes.dex`, inspected 2026-12-30.

## Configuration loader

The original GL renderer's Handler path invokes `w2.g.b()`. The method:

1. obtains `WeatherApplication.i()`;
2. opens `config/weather_android_data_OS2.json` through the application's AssetManager;
3. parses the sky definitions and creates `SkyInstance` objects;
4. registers sky instances in the `w2.h` cache;
5. parses each weather profile into `WeatherCfgData`;
6. stores the profiles in `w2.j` by weather-type key;
7. marks the configuration loader state through `w2.j.e(boolean)`.

The static initializer of `com.miui.weather2.majestic.common.c` separately creates the cloud type/layout definitions used by `w2.e`. These include altostratus, cirrostratus, cirrus, cumulonimbus, nimbostratus, cumulus and stratus variants.

## Scene construction path

The relevant method graph is:

`u2.m$a.handleMessage → w2.g.b → w2.h / w2.j caches`

Then the scene path uses:

- `u2.m.G(List)` to process the weather-data list and dispatch a handler message;
- `u2.m.S(List)` to build per-city `SkyInstance` cloud lists;
- `w2.a` to cache sky instances by numeric ID and city key;
- `w2.e.e(String, SkyInstance, SceneParam)` to construct `CloudInstance` objects from the cloud layout definitions;
- `SkyInstance.p(List)` to attach the generated cloud list;
- `u2.a1.T0(...)` to pass the selected sky into the render controller.

The Activity's `T3(int,int)` method forwards the result of `A2()` into `u2.s.C(List)`, then selects the city with `u2.s.F(String,int,boolean)`. `u2.s.C(List)` forwards to `u2.m.G(List)`.

## Asset-path requirement

The config loader opens the exact relative asset path:

`config/weather_android_data_OS2.json`

Therefore the importer copies the original `assets/config/` files into the host app's root `app/src/main/assets/config/` path (not only into a nested research folder). The renderer's font resources are also kept at the original `fonts/` path.

## Implication for the host bridge

The bridge must initialize the original `WeatherApplication` context before creating the `u2.s` view bridge. The wrapper context must return:

- package name `com.miui.weather2`;
- original `WeatherApplication` from `getApplicationContext()`;
- host Resources with the original raw resource IDs preserved;
- host AssetManager containing the original config/font paths;
- original DEX class loader from `getClassLoader()`.

The importer and `OriginalMglRuntime` now implement this bootstrap structure. The remaining data requirement is to provide valid original `CityData` / `WeatherData` objects and verify the renderer on an ARM64 device.

## Status

The config-loader path is recovered statically. It is not yet verified that the replacement app's minimal Application bootstrap satisfies every original startup dependency, and no visual rendering success is claimed.
