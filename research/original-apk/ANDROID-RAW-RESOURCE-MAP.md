# Original Android raw-resource ID map

Source: binary `resources.arsc` from the supplied `MIUIWeatherGlobal.apk`, cross-referenced with APK ZIP entries. Parsed locally on 2026-12-30.

This is a recovered mapping of the original `com.miui.weather2.R.raw` resource IDs to their descriptive resource names and obfuscated APK filenames. It is important for renderer recovery because original DEX code uses numeric resource IDs, while the APK ZIP stores obfuscated filenames.

- Package ID: `0x7f`
- Resource type: `raw` (`0x10`)
- Mapped raw entries: 139
- IDs are from this exact APK build; do not assume they remain stable across other MIUI Weather releases.

| Resource ID | Original `R.raw` name | APK ZIP entry |
|---|---|---|
| `0x7f100000` | `action_ddf_data` | `res/GG.json` |
| `0x7f100001` | `annulus_new` | `res/gE2.zstc` |
| `0x7f100002` | `bg_lut` | `res/3U1.glsl` |
| `0x7f100003` | `bg_sky` | `res/rs.glsl` |
| `0x7f100004` | `bg_skylut` | `res/3U.glsl` |
| `0x7f100005` | `bg_skylutvert` | `res/8t.glsl` |
| `0x7f100006` | `bg_transmittance` | `res/2a.glsl` |
| `0x7f100007` | `blur` | `res/ef.glsl` |
| `0x7f100008` | `blur_fragment_shader` | `res/P3.glsl` |
| `0x7f100009` | `cirrostratus_cloud_merged_0001` | `res/wE.zstc` |
| `0x7f10000a` | `cirrostratus_cloud_merged_0002` | `res/oK.zstc` |
| `0x7f10000b` | `cirrostratus_cloud_merged_0003` | `res/gE1.zstc` |
| `0x7f10000c` | `cirrostratus_cloud_merged_0004` | `res/o9.zstc` |
| `0x7f10000d` | `cirrostratus_cloud_merged_0005` | `res/Q_.zstc` |
| `0x7f10000e` | `cirrostratus_cloud_merged_0006` | `res/o1.zstc` |
| `0x7f10000f` | `cirrostratus_cloud_merged_0007` | `res/g_.zstc` |
| `0x7f100010` | `cirrostratus_cloud_merged_0008` | `res/oi.zstc` |
| `0x7f100011` | `cirrostratus_cloud_merged_0009` | `res/wk.zstc` |
| `0x7f100012` | `cirrostratus_cloud_merged_0010` | `res/ZG.zstc` |
| `0x7f100013` | `cirrostratus_cloud_merged_0011` | `res/ZC1.zstc` |
| `0x7f100014` | `cirrostratus_cloud_merged_0012` | `res/ZO.zstc` |
| `0x7f100015` | `cirrostratus_cloud_merged_0013` | `res/ZC.zstc` |
| `0x7f100016` | `cirrostratus_cloud_merged_0014` | `res/5-.zstc` |
| `0x7f100017` | `cirrostratus_cloud_merged_0015` | `res/561.zstc` |
| `0x7f100018` | `cirrostratus_cloud_merged_0016` | `res/52.zstc` |
| `0x7f100019` | `cirrostratus_cloud_merged_0017` | `res/56.zstc` |
| `0x7f10001a` | `cloud_earlyz_fragment_shader` | `res/fn.glsl` |
| `0x7f10001b` | `cloud_fragment_shader` | `res/PH.glsl` |
| `0x7f10001c` | `cloud_lite_fragment_shader` | `res/ug.glsl` |
| `0x7f10001d` | `cloud_lite_vertex_shader` | `res/1m.glsl` |
| `0x7f10001e` | `cloud_noise_fragment_shader` | `res/eN.glsl` |
| `0x7f10001f` | `cloud_noise_vertex_shader` | `res/ds.glsl` |
| `0x7f100020` | `cloud_vertex_shader` | `res/ke.glsl` |
| `0x7f100021` | `cumulus_cloud_merged_0001` | `res/VI.zstc` |
| `0x7f100022` | `cumulus_cloud_merged_0002` | `res/F1.zstc` |
| `0x7f100023` | `cumulus_cloud_merged_0003` | `res/k4.zstc` |
| `0x7f100024` | `cumulus_cloud_merged_0004` | `res/Vc.zstc` |
| `0x7f100025` | `cumulus_cloud_merged_0005` | `res/Gz.zstc` |
| `0x7f100026` | `cumulus_cloud_merged_0006` | `res/3X.zstc` |
| `0x7f100027` | `cumulus_cloud_merged_0007` | `res/S7.zstc` |
| `0x7f100028` | `cumulus_cloud_merged_0008` | `res/gE.zstc` |
| `0x7f100029` | `cumulus_cloud_merged_0009` | `res/zD.zstc` |
| `0x7f10002a` | `cumulus_cloud_merged_0010` | `res/mg.zstc` |
| `0x7f10002b` | `cumulus_cloud_merged_0011` | `res/VN.zstc` |
| `0x7f10002c` | `cumulus_cloud_merged_0012` | `res/Fo.zstc` |
| `0x7f10002d` | `cumulus_cloud_merged_0013` | `res/k9.zstc` |
| `0x7f10002e` | `cumulus_cloud_merged_0014` | `res/VR.zstc` |
| `0x7f10002f` | `cumulus_cloud_merged_0015` | `res/G0.zstc` |
| `0x7f100030` | `cumulus_cloud_merged_0016` | `res/3o.zstc` |
| `0x7f100031` | `cumulus_cloud_merged_0017` | `res/S4.zstc` |
| `0x7f100032` | `cumulus_cloud_merged_0018` | `res/gH.zstc` |
| `0x7f100033` | `cumulus_cloud_merged_0019` | `res/zC.zstc` |
| `0x7f100034` | `cumulus_cloud_merged_0020` | `res/m9.zstc` |
| `0x7f100035` | `cumulus_cloud_merged_0021` | `res/Vm.zstc` |
| `0x7f100036` | `cumulus_cloud_merged_0022` | `res/FD.zstc` |
| `0x7f100037` | `cumulus_cloud_merged_0023` | `res/kO.zstc` |
| `0x7f100038` | `cumulus_cloud_merged_0024` | `res/Vi.zstc` |
| `0x7f100039` | `cumulus_cloud_merged_0025` | `res/GZ.zstc` |
| `0x7f10003a` | `dot_screen_fragment_shader` | `res/ER.glsl` |
| `0x7f10003b` | `fbm` | `res/TQ.zstc` |
| `0x7f10003c` | `fog_fragment_shader` | `res/T_.glsl` |
| `0x7f10003d` | `frost` | `res/Dc.glsl` |
| `0x7f10003e` | `frost3` | `res/DL.glsl` |
| `0x7f10003f` | `galaxy` | `res/ww.glsl` |
| `0x7f100040` | `gaussianblur_fragment_shader` | `res/IK.glsl` |
| `0x7f100041` | `gradient_frag` | `res/FE.glsl` |
| `0x7f100042` | `gradient_fragment_shader` | `res/mD.glsl` |
| `0x7f100043` | `image` | `res/k0.glsl` |
| `0x7f100044` | `light_fragment_shader` | `res/Cn.glsl` |
| `0x7f100045` | `meteor` | `res/_D.zstc` |
| `0x7f100046` | `meteor_fragment_texture_shader` | `res/vq.glsl` |
| `0x7f100047` | `nimbostratus_cloud_merged_0001` | `res/jl.zstc` |
| `0x7f100048` | `nimbostratus_cloud_merged_0002` | `res/rh.zstc` |
| `0x7f100049` | `nimbostratus_cloud_merged_0003` | `res/jB.zstc` |
| `0x7f10004a` | `nimbostratus_cloud_merged_0004` | `res/YG.zstc` |
| `0x7f10004b` | `nimbostratus_cloud_merged_0005` | `res/gu.zstc` |
| `0x7f10004c` | `nimbostratus_cloud_merged_0006` | `res/oq.zstc` |
| `0x7f10004d` | `nimbostratus_cloud_merged_0007` | `res/gq.zstc` |
| `0x7f10004e` | `nimbostratus_cloud_merged_0008` | `res/4u.zstc` |
| `0x7f10004f` | `nimbostratus_cloud_merged_0009` | `res/gp.zstc` |
| `0x7f100050` | `nimbostratus_cloud_merged_0010` | `res/L6.zstc` |
| `0x7f100051` | `no_texture_f` | `res/48.glsl` |
| `0x7f100052` | `no_texture_v` | `res/4M.glsl` |
| `0x7f100053` | `noise` | `res/T3.zstc` |
| `0x7f100054` | `number_picker_value_change` | `res/2K.ogg` |
| `0x7f100055` | `obvious_line_new` | `res/SQ.zstc` |
| `0x7f100056` | `particle` | `res/1F.glsl` |
| `0x7f100057` | `particle_dot` | `res/A6.comp` |
| `0x7f100058` | `particle_dot_frag_shader` | `res/97.glsl` |
| `0x7f100059` | `particle_no_ssbo_uv_vertex_shader` | `res/Uh.glsl` |
| `0x7f10005a` | `particle_no_ssbo_vertex_shader` | `res/Nt.glsl` |
| `0x7f10005b` | `particle_rain` | `res/Eu.comp` |
| `0x7f10005c` | `particle_rain_frag_shader` | `res/Tn.glsl` |
| `0x7f10005d` | `particle_rain_line_emitter` | `res/gq.comp` |
| `0x7f10005e` | `particle_snow` | `res/5v.comp` |
| `0x7f10005f` | `particle_snow_frag_shader` | `res/a6.glsl` |
| `0x7f100060` | `particle_snow_line_emitter` | `res/v_.comp` |
| `0x7f100061` | `particle_star` | `res/IK.comp` |
| `0x7f100062` | `particle_star_area_emitter` | `res/Zj.comp` |
| `0x7f100063` | `particle_star_frag_shader` | `res/SR.glsl` |
| `0x7f100064` | `particle_uv_vertex_shader` | `res/o1.glsl` |
| `0x7f100065` | `particle_vertex_shader` | `res/vm.glsl` |
| `0x7f100066` | `perlin` | `res/bG.zstc` |
| `0x7f100067` | `rain_city_fragment_shader` | `res/Yk.glsl` |
| `0x7f100068` | `rain_city_vertex_shader` | `res/MZ.glsl` |
| `0x7f100069` | `rain_drop` | `res/Ya.glsl` |
| `0x7f10006a` | `rain_drop_image` | `res/vT.zstc` |
| `0x7f10006b` | `rain_drop_new` | `res/sM.glsl` |
| `0x7f10006c` | `rain_screen_fragment_shader` | `res/8s.glsl` |
| `0x7f10006d` | `rain_screen_vertex_shader` | `res/OA.glsl` |
| `0x7f10006e` | `rainbow` | `res/Ip.glsl` |
| `0x7f10006f` | `sand_fragment_shader` | `res/I1.glsl` |
| `0x7f100070` | `sand_vertex_shader` | `res/aj.glsl` |
| `0x7f100071` | `screen` | `res/QP.glsl` |
| `0x7f100072` | `snow` | `res/GK.glsl` |
| `0x7f100073` | `snow_city_fragment_shader` | `res/sn.glsl` |
| `0x7f100074` | `snow_image` | `res/kG.zstc` |
| `0x7f100075` | `snow_image3x3` | `res/lG.zstc` |
| `0x7f100076` | `snow_screen_fragment_shader` | `res/X6.glsl` |
| `0x7f100077` | `snow_screen_fragment_shader_v2` | `res/XM.glsl` |
| `0x7f100078` | `star_screen_fragment_shader` | `res/64.glsl` |
| `0x7f100079` | `star_screen_vertex_shader` | `res/uP.glsl` |
| `0x7f10007a` | `starmap_4k` | `res/W0.zstc` |
| `0x7f10007b` | `sun_fragment_shader` | `res/gQ.glsl` |
| `0x7f10007c` | `sun_new` | `res/zl.zstc` |
| `0x7f10007d` | `sun_vertex_shader` | `res/0I.glsl` |
| `0x7f10007e` | `text_temperature` | `res/BS.glsl` |
| `0x7f10007f` | `texture` | `res/fl.glsl` |
| `0x7f100080` | `thunder0` | `res/Ss.zstc` |
| `0x7f100081` | `thunder1` | `res/Sv.zstc` |
| `0x7f100082` | `thunder2` | `res/Su.zstc` |
| `0x7f100083` | `thunder3` | `res/Sp.zstc` |
| `0x7f100084` | `thunder4` | `res/So.zstc` |
| `0x7f100085` | `thunder_fragment_shader` | `res/vR.glsl` |
| `0x7f100086` | `up` | `res/yY.glsl` |
| `0x7f100087` | `vertex_shader` | `res/hZ.glsl` |
| `0x7f100088` | `water_particle` | `res/mh.glsl` |
| `0x7f100089` | `x_blur` | `res/sx.glsl` |
| `0x7f10008a` | `y_blur` | `res/p5.glsl` |

## Stable-ID import implementation

The repository now includes:

- `app/stable-ids.txt`: 139 mappings using AAPT2's `resource-name = resource-ID` format, under the app namespace.
- `app/build.gradle.kts`: passes `--stable-ids app/stable-ids.txt` through the Android Gradle Plugin's `androidResources.additionalParameters`.
- `tools/extract_raw_resource_map.py`: extracts the original raw resource IDs, names and APK paths from `resources.arsc`.
- `tools/import_original_engine.py`: imports raw files into `app/src/main/res/raw/` under descriptive names and regenerates the mapping and checksums.

This uses AAPT2's documented `--stable-ids` link option and Android Gradle Plugin's documented `additionalParameters` support. It creates the resource-ID compatibility foundation for the original DEX. It does not by itself restore the renderer classes.

## Integration consequence

The renderer expects the original Android resource table semantics, not merely an `assets/` folder containing copied files. A replacement build must either preserve the original resource IDs/table or provide a compatibility mapping from the original integer IDs to the extracted payloads. Renaming the obfuscated ZIP files or assigning new IDs without rewriting the DEX lookup path can cause shader/texture resolution failures.

The map provides the missing cross-reference needed to implement that compatibility layer. It does not itself restore the original renderer classes or prove a working scene render.
