# Original weather scene/configuration catalog

Source: `assets/config/weather_android.json` and `assets/config/weather_android_data_OS2.json` from the supplied `MIUIWeatherGlobal.apk`. Parsed directly from the APK on 2026-12-30.

## Base scene inventory

The main configuration contains 29 cloud definitions, 8 sky presets and 14 lighting/weather profiles.

### Sky presets

| Preset | Cloud speed | Cloud instances |
|---|---:|---:|
| `SKY_CLOUDY_L` | 40 | 23 |
| `SKY_SNOWY` | 0 | 16 |
| `SKY_RAINY` | 100 | 21 |
| `SKY_SANDY` | 60 | 10 |
| `SKY_OVERCAST` | 30 | 20 |
| `SKY_SMOGGY` | 100 | 10 |
| `SKY_FOGGY` | 20 | 10 |
| `SKY_SUNNY_N` | 0 | 0 |

The scene config specifies individual cloud IDs, 3D positions and scale values. These are actual placement parameters, not just labels for generic particle effects.

### Weather/lighting profiles

The 14 profiles are:

- `WEATHER_SUNNY_N`
- `WEATHER_CLOUDY_L`
- `WEATHER_OVERCAST`
- `WEATHER_FOGGY`
- `WEATHER_SMOGGY`
- `WEATHER_RAINY_S`, `WEATHER_RAINY_M`, `WEATHER_RAINY_L`, `WEATHER_RAINY_XL`
- `WEATHER_SNOWY_S`, `WEATHER_SNOWY_M`, `WEATHER_SNOWY_L`
- `WEATHER_SANDY_L`, `WEATHER_SANDY_S`

These profiles contain time-indexed lighting values, including fog/cloud colors, light positions, color values and intensities. They drive a time-varying scene rather than a static background tint.

### Cloud definitions

The 29 cloud IDs are:

`cloud11`, `cloud12`, `cloud13`, `cloud14`, `cloud15`, `cloud16`, `cloud17`, `cloud18`, `cloud19`, `cloud20`, `cloud21`, `cloud22`, `cloud23`, `cloud31`, `cloud32`, `cloud33`, `cloud34`, `cloud35`, `cloud36`, `cloud37`, `cloud38`, `cloud41`, `cloud42`, `cloud43`, `cloud44`, `cloud45`, `cloud46`, `cloud47`, `cloud48`.

## OS2 configuration

`weather_android_data_OS2.json` contains the same eight sky names and time-sampled atmospheric/cloud-lighting parameters. Its sky entries are config variants and do not embed the explicit cloud instance lists found in the base `weather_android.json`.

## What this enables

This catalog provides a concrete checklist for validating scene parity:
1. each of the eight sky presets must resolve to the correct cloud arrangement;
2. each of the 14 weather profiles must select the matching lighting/atmosphere parameters;
3. time-of-day interpolation must affect fog, cloud color, light positions and intensity;
4. rain/snow/sand intensity variants must not collapse into one generic effect.

## Status and limitation

The data has been extracted and catalogued, but it is not yet connected to the replacement app's renderer. Exact visual parity still requires the original MGL renderer stack and its Java wrapper/lifecycle integration. This document does not claim a completed APK build.
