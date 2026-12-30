# Original renderer pass → resource dependency graph

Source: `classes.dex` instruction scan and `resources.arsc` from the supplied APK. This document records static resource-ID references in DEX code; it is not a runtime trace.

## Coverage

- 139 entries were recovered from the original `R.raw` table.
- 111 of those IDs were found as integer constants in DEX code items.
- The remaining entries may be reached indirectly, via configuration, reflection, or code paths not represented as a simple constant; absence from this scan does not prove they are unused.
- The obfuscated ZIP filename is resolved through the resource table, not guessed from the descriptive `R.raw` field name.

## Scene/render resource loaders

| Original loader class | Observed raw resource dependencies | Role indicated by class/resource names |
|---|---|---|
| `a3.k` | `bg_transmittance` | Atmospheric transmittance shader |
| `a3.i` | `bg_skylut` | Sky lookup-table pass |
| `a3.b`, `a3.c`, `a3.j` | `bg_sky` | Sky/background rendering |
| `a3.n` | `cloud_earlyz_fragment_shader`, `cloud_fragment_shader`, `cloud_vertex_shader` | Main cloud material / depth prepass |
| `a3.l` | `cloud_lite_fragment_shader`, `cloud_lite_vertex_shader` | Lightweight cloud material |
| `a3.m` | `cloud_noise_fragment_shader`, `cloud_noise_vertex_shader`, `fbm` | Cloud noise generation |
| `a3.b0` | `particle_rain`, `particle_rain_frag_shader`, `particle_rain_line_emitter`, `particle_vertex_shader`, `particle_no_ssbo_vertex_shader`, `rain_drop_image` | Rain particle pipeline |
| `a3.m0` | `particle_snow`, `particle_snow_frag_shader`, `particle_snow_line_emitter`, `particle_uv_vertex_shader`, `particle_no_ssbo_uv_vertex_shader`, `snow_image3x3` | Snow particle pipeline |
| `a3.q0` | `particle_star`, `particle_star_area_emitter`, `particle_star_frag_shader`, `particle_vertex_shader` | Star particle pipeline |
| `a3.c0` | `rain_city_fragment_shader`, `rain_city_vertex_shader` | Rain overlay on city scene |
| `a3.d0` | `rain_screen_fragment_shader`, `rain_screen_vertex_shader` | Screen-space rain |
| `a3.i0` | `sand_fragment_shader`, `sand_vertex_shader` | Sand/dust effect |
| `a3.n0` | `snow_city_fragment_shader` | Snow overlay on city scene |
| `a3.o0` | `snow_screen_fragment_shader` | Screen-space snow |
| `a3.r0`, `a3.s0` | `star_screen_fragment_shader`, `star_screen_vertex_shader` | Screen-space stars |
| `a3.t0`, `a3.u0` | `sun_fragment_shader`, `sun_vertex_shader`, `annulus_new`, `obvious_line_new`, `sun_new` | Sun disc / corona / solar overlay |
| `a3.x0` | `thunder_fragment_shader`, `thunder0`–`thunder4` | Thunder/lightning visuals |
| `c3.a` | `blur`, `blur_fragment_shader`, `x_blur`, `y_blur` | Multi-pass blur |
| `f4.m` | `frost`, `rain_drop_new`, `snow` | Weather overlay/effect selection |

Cloud geometry/texture registration is also present in `com.miui.weather2.majestic.common.b.<clinit>()`, which references members of the cirrostratus, cumulus and nimbostratus cloud resource families.

## Important findings

1. Rain, snow, stars, sand, sun, thunder, city overlays and screen-space precipitation are separate shader/particle pipelines, not a single generic particle system.
2. Cloud rendering has distinct full, lite, noise and early-Z shader paths.
3. Sky rendering uses dedicated transmittance and sky lookup resources.
4. The original Android resource IDs are referenced directly in DEX code. Copying files into `assets/` is not sufficient unless the app supplies an ID-compatible resource resolver or rewrites those lookups.
5. The DEX references include actual constructors and loader methods, which narrows the recovery target to a manageable set of resource-wrapper classes under `a3`, `c3` and `f4`.

## Status

This dependency graph is recovered from static DEX references. It does not yet contain reconstructed implementations of these loader classes, and no claim is made that the replacement app currently renders these passes.
