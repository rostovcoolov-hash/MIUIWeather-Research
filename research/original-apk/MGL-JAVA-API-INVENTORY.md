# MGL Java API inventory recovered from the original DEX

Source: `MIUIWeatherGlobal.apk/classes.dex`, inspected locally. This is a signature inventory, not source decompilation. Native methods are marked by their `n...` names and are backed by `libmglnative.so`.

## Core context and object lifetime

- `MglNative.init()`, `MglNative.getVersion()`
- `MglContext.getInstance()`, `reset()`, `resetDefaultFBO(width,height)`, `destroy()`
- `MglObject.create(MglContext)`, `destroy(boolean)`, `getContext()`
- `Transform.create()`, `create(parent, position, rotation, scale)`, local position/scale/Euler setters, parent and matrix accessors.

## Camera

- `Camera.Builder.create()`, `fov(float)`, `nearClip(float)`, `farClip(float)`, `transform(Transform)`, `build()`
- `Camera.getProjectionMatrix()`, `getViewMatrix()`, `getVPMatrix()`, `getMVP(...)`, `lookAt(...)`, `setViewSize(...)`, clip/FOV setters, frustum/AABB tests.

## Shaders and materials

- `Shader.Builder.create()`, `type(ShaderType)`, `vertexSource(String)`, `fragmentSource(String)`, `computeSource(String)`, `build([MglContext])`
- `Material.active()`, `deActive()`, `activeTexture(...)`, and typed uniform setters for bool/float/int/uint, arrays, textures, uniform buffers, and shader-storage buffers.
- `ComputeMaterial.setDispatch(x,y,z)`, image binding and memory barriers.

## Geometry and buffers

- `Primitive.Builder.create(vertexCount)`, vertex attribute/index configuration, primitive type, and `build(...)`.
- `BufferObject`, `ShaderStorageBuffer.Builder`, and `UniformBuffer.Builder` expose data, size, usage, and typed property definitions.

## Textures and render targets

- `Texture2D.createFromBitmap(...)`
- PNG: `createFromPngBuffer/File/Res(...)`
- WebP: `createFromWebpBuffer/File/Res(...)`
- Original MGL ZSTC: `createFromZstcBuffer/File/Res(...)`
- `TextureParser.getWidth()`, `getHeight()`, `getTextureFormat()`
- `RenderTexture.active(...)`, `deActive()`, `blit(source,...)`, `resize(width,height)`, load/store controls.

## Parser types

The DEX includes `AssetParser`, `PngParser`, `WebpParser`, `ZstcParser`, `GLBParser`, and `GLTFBaseParser`. The GLTF parser is context-aware and can parse from buffer/file/resource and expose primitive data.

## Integration consequence

The MGL wrapper is a substantial Java API (camera, transform, shaders, materials, textures, render targets, parsers, buffers, and object lifetime). Copying only `libmglnative.so` cannot work: JNI symbol names and Java signatures must match, and native object lifetimes/context ownership must be preserved. The original APK's DEX contains these wrapper classes; the next viable engineering step is to recover their bytecode/source and package the required classes with the matching native library and resources, then wire `u2.s -> u2.m` into the app.

This inventory is not a finished integration or a verified APK.
