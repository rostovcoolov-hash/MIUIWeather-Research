# Original MIUI Weather asset research

Source: `MIUIWeatherGlobal.apk` (25,555,870 bytes), package previously identified as `com.miui.weather2`.

## Extracted structure

- `assets/config/weather_android.json`: 29 cloud parameter sets, 8 sky layouts, 14 lighting profiles.
- `assets/config/weather_android_data_OS2.json`: 8 sky presets and 14 weather profiles with time-of-day atmosphere/cloud parameters.
- Weather profiles include SUNNY_N, CLOUDY_L, OVERCAST, FOGGY, SMOGGY, RAINY_S/M/L/XL, SNOWY_S/M/L and SANDY_S/L.
- Fonts: Mitype-DemiBold.otf, Mitype-Medium.otf, Mitype-Normal.otf, WeatherF-Regular.ttf.
- Shader resources: 62 GLSL files and 7 compute shader files.
- Compressed resources: 68 .zstc files.
- Image resources: 595 PNG and 278 WebP files.

## Shader families identified by source inspection

- `3U.glsl` and `2a.glsl`: atmospheric scattering (Rayleigh/Mie/Ozone).
- `64.glsl`: procedural noise/star-field layer.
- `8s.glsl`: noise-driven cloud layer.
- `PH.glsl`: physically based cloud lighting.
- `FE.glsl` and `BS.glsl`: weather color/light blending.

## Current first-pass implementation

`WeatherScene.kt` provides a Compose Canvas fallback with animated cloud drift, rain/snow particles, fog bands, day/night sky and storm flash, driven by Open-Meteo WMO codes.

Important: the original shader files are not yet wired into a compatible GL renderer. The proprietary .zstc payloads and Android resource table must be decoded/mapped before claiming pixel-identical rendering. This first build is a functional visual prototype, not an exact MIUI renderer port.
