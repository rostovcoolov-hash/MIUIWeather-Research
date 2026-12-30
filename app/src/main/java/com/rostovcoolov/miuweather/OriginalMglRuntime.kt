package com.rostovcoolov.miuweather

import android.content.Context
import android.content.ContextWrapper
import android.opengl.GLSurfaceView
import android.view.View
import dalvik.system.DexClassLoader
import java.io.File

/**
 * Experimental bootstrap for the original MIUI Weather DEX and MGL JNI layer.
 * This does not recreate the original Activity or its complete Android resource environment.
 */
object OriginalMglRuntime {
    data class LoadedEngine internal constructor(
        val classLoader: ClassLoader,
        val nativeVersion: String,
        internal val originalApplication: Context
    )

    class SurfaceBridge internal constructor(private val delegate: Any) {
        fun resume() = invokeNoArgs("e")
        fun pause() = invokeNoArgs("a")

        fun setCityData(data: List<Any>) {
            val method = delegate.javaClass.getDeclaredMethod("C", List::class.java)
            method.isAccessible = true
            method.invoke(delegate, data)
        }

        fun selectCity(cityId: String, cityIndex: Int, animated: Boolean) {
            val method = delegate.javaClass.getDeclaredMethod(
                "F", String::class.java,
                Int::class.javaPrimitiveType!!,
                Boolean::class.javaPrimitiveType!!
            )
            method.isAccessible = true
            method.invoke(delegate, cityId, cityIndex, animated)
        }

        fun release() {
            runCatching { invokeNoArgs("D") }
            runCatching { pause() }
        }

        private fun invokeNoArgs(name: String) {
            val method = delegate.javaClass.getDeclaredMethod(name)
            method.isAccessible = true
            method.invoke(delegate)
        }
    }

    @Volatile
    private var cached: LoadedEngine? = null

    @Synchronized
    fun initialize(context: Context): LoadedEngine {
        cached?.let { return it }

        val appContext = context.applicationContext
        val engineDir = File(appContext.codeCacheDir, "miui-original").apply { mkdirs() }
        val sourceDex = File(engineDir, "classes-source.dex")
        val dexFile = File(engineDir, "classes-readonly.dex")

        // Android 14+ rejects dynamically loaded DEX files that remain writable.
        // Copy to a dedicated file, flush it, then remove write permissions BEFORE loading.
        if (!dexFile.isFile || dexFile.length() == 0L) {
            sourceDex.delete()
            appContext.assets.open("miui-original/classes.dex").use { input ->
                sourceDex.outputStream().use { output ->
                    input.copyTo(output)
                    output.fd.sync()
                }
            }
            if (dexFile.exists() && !dexFile.delete()) {
                throw IllegalStateException("Не удалось заменить DEX-файл")
            }
            if (!sourceDex.renameTo(dexFile)) {
                sourceDex.copyTo(dexFile, overwrite = true)
                sourceDex.delete()
            }
        }
        if (!dexFile.setReadable(true, true) || !dexFile.setWritable(false, false)) {
            throw IllegalStateException("Не удалось сделать classes.dex доступным только для чтения")
        }
        if (dexFile.canWrite()) {
            throw IllegalStateException("classes.dex всё ещё доступен для записи")
        }

        val optimizedDir = File(engineDir, "optimized").apply { mkdirs() }
        val loader = DexClassLoader(
            dexFile.absolutePath,
            optimizedDir.absolutePath,
            appContext.applicationInfo.nativeLibraryDir,
            appContext.classLoader
        )

        val appClass = loader.loadClass("com.miui.weather2.WeatherApplication")
        val originalApp = appClass.getDeclaredConstructor().newInstance() as Context
        val singleton = appClass.getDeclaredField("f5293j").apply { isAccessible = true }
        singleton.set(null, originalApp)

        val originalContext = OriginalPackageContext(appContext, originalApp, loader)
        val attach = appClass.getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
        attach.invoke(originalApp, originalContext)

        val nativeClass = loader.loadClass("miuix.mgl.MglNative")
        nativeClass.getMethod("init").invoke(null)
        val version = runCatching {
            nativeClass.getMethod("getVersion").invoke(null) as? String
        }.getOrNull() ?: "unknown"

        return LoadedEngine(loader, version, originalApp).also { cached = it }
    }

    fun createCityData(
        context: Context,
        cityId: String,
        weatherTypeCode: String = "0",
        temperature: String = "22",
        humidity: String = "55",
        cityName: String = "Test city"
    ): Any {
        val loader = initialize(context).classLoader
        val realtimeClass = loader.loadClass("com.miui.weather2.structures.RealTimeData")
        val realtime = realtimeClass.getDeclaredConstructor().newInstance()
        realtimeClass.getMethod("setWeatherType", String::class.java).invoke(realtime, weatherTypeCode)
        realtimeClass.getMethod("setTemperature", String::class.java).invoke(realtime, temperature)
        realtimeClass.getMethod("setHumidity", String::class.java).invoke(realtime, humidity)

        val weatherClass = loader.loadClass("com.miui.weather2.structures.WeatherData")
        val weather = weatherClass.getDeclaredConstructor().newInstance()
        weatherClass.getMethod("setRealTime", realtimeClass).invoke(weather, realtime)
        weatherClass.getDeclaredField("mCityId").apply { isAccessible = true }.set(weather, cityId)

        val cityClass = loader.loadClass("com.miui.weather2.structures.CityData")
        val city = cityClass.getDeclaredConstructor().newInstance()
        cityClass.getMethod("setCityId", String::class.java).invoke(city, cityId)
        cityClass.getMethod("setName", String::class.java).invoke(city, cityName)
        cityClass.getMethod("setPosition", Int::class.javaPrimitiveType!!).invoke(city, 0)
        cityClass.getMethod("setWeatherData", weatherClass).invoke(city, weather)
        return city
    }

    fun createSurface(context: Context): GLSurfaceView {
        val engine = initialize(context)
        val wrapped = OriginalPackageContext(context, engine.originalApplication, engine.classLoader)
        return GLSurfaceView(wrapped)
    }

    fun attachRenderer(surface: GLSurfaceView, overlay: View): SurfaceBridge {
        val engine = initialize(surface.context)
        val bridgeClass = engine.classLoader.loadClass("u2.s")
        val constructor = bridgeClass.getDeclaredConstructor(
            GLSurfaceView::class.java, View::class.java
        ).apply { isAccessible = true }
        return SurfaceBridge(constructor.newInstance(surface, overlay))
    }

    private class OriginalPackageContext(
        base: Context,
        private val originalApp: Context,
        private val originalLoader: ClassLoader
    ) : ContextWrapper(base) {
        override fun getPackageName(): String = "com.miui.weather2"
        override fun getApplicationContext(): Context = originalApp
        override fun getClassLoader(): ClassLoader = originalLoader
    }
}
