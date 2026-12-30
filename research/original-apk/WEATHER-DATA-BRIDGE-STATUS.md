# Original weather-data bridge — verification status

Date: 2026-12-30

## Confirmed from the original DEX

The `u2.s` view bridge exposes these relevant methods:

- `e()`: calls `GLSurfaceView.onResume()` and queues renderer resume work.
- `a()`: calls `GLSurfaceView.onPause()` and renderer cleanup.
- `C(List)`: forwards the supplied list to `u2.m.G(List)`.
- `u2.m.G(List)` is the weather/cloud-data ingestion entry point.

The original renderer later constructs `SkyInstance` and `CloudInstance` objects through the configuration/cache path described in WEATHER-CONFIG-BOOTSTRAP.md.

## Not yet proven

The current Kotlin helper's assumptions about all of the following are not yet validated against exact DEX method definitions and constructor signatures:

- no-argument constructors for `RealTimeData` and `WeatherData`;
- setters `setWeatherType`, `setTemperature`, `setHumidity`, and `setRealTime`;
- field `WeatherData.mCityId`;
- the exact `u2.s.F(String,int,boolean)` call signature/semantics;
- a no-argument release method named `D`.

These calls are therefore provisional and must not be described as a working weather-data bridge.

## Integration status

`OriginalWeatherScene` exists as an isolated Compose host, but `MainActivity` still renders the previous Open-Meteo/Compose prototype and does not yet display the original renderer.

A successful Gradle build proves Kotlin/Android compilation only. It does not prove that the original Application can be bootstrapped, that MGL initializes on the device, or that any original weather scene is visible.

## Next reverse-engineering target

Recover the exact DEX definitions and call sites for:

1. `ActivityWeatherMain.A2()` and `T3(int,int)`;
2. `WeatherData`, `RealTimeData`, `CityData` constructors, fields, and accessors;
3. `u2.m.G(List)`, `u2.m.S(List)`, and `u2.s.F(String,int,boolean)` instruction bodies;
4. the exact city/weather model list assembled by the original activity before calling `u2.s.C(List)`.

Only after those signatures and object construction are established should the original renderer be wired into the primary screen.
