package com.rostovcoolov.miuweather

import android.content.Context
import android.content.ContextWrapper
import android.opengl.GLSurfaceView
import android.view.View
import dalvik.system.DexClassLoader
import java.io.File

/**
 * Bootstraps the original MIUI Weather DEX and MGL JNI layer.
 *
 * The importer must first place classes.dex in assets/miui-original and the
 * matching libmglnative.so in jniLibs/arm64-v8a.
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

        /** The original u2.s.C method accepts List<CityData>, not List<WeatherData>. */
        fun setCityData(data: List<Any>) {
            val method = delegate.javaClass.getDeclaredMethod("C", List::class.java)
            method.isAccessible = true
            method.invoke(delegate, data)
        }

        /** cityIndex is the selected page index; u2.s.F converts it to a swipe direction. */
        fun selectCity(cityId: String, cityIndex: Int, animated: Boolean) {
            val method = delegate.javaClass.getDeclaredMethod(
                "F",
                String::class.java,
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
        val dexFile = File(engineDir, "classes.dex")

        if (!dexFile.isFile || dexFile.length() == 0L) {
            appContext.assets.open("miui-original/classes.dex").use { input ->
                dexFile.outputStream().use { output -> input.copyTo(output) }
            }
        }

        val optimizedDir = File(engineDir, "optimized").apply { mkdirs() }
        val loader = DexClassLoader(
            dexFile.absolutePath,
            optimizedDir.absolutePath,
            appContext.applicationInfo.nativeLibraryDir,
            ClassLoader.getSystemClassLoader()
        )

        // JADX confirms the actual DEX field name is f5293j (not the decompiler's
        // shortened comment label "j"). The original renderer calls WeatherApplication.i().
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
        val version = nativeClass.getMethod("getVersion").invoke(null) as? String ?: "unknown"

        // MglContext is created by the original u2.m renderer inside onSurfaceCreated,
        // when GLSurfaceView has made its EGL context current.
        return LoadedEngine(loader, version, originalApp).also { cached = it }
    }

    /**
     * Build the exact object shape expected by u2.m.G(): CityData -> WeatherData
     * -> RealTimeData. This is only a structural smoke-test payload, not live weather.
     */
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
        realtimeClass.getMethod("setWeatherType", String::class.java)
            .invoke(realtime, weatherTypeCode)
        realtimeClass.getMethod("setTemperature", String::class.java)
            .invoke(realtime, temperature)
        realtimeClass.getMethod("setHumidity", String::class.java)
            .invoke(realtime, humidity)

        val weatherClass = loader.loadClass("com.miui.weather2.structures.WeatherData")
        val weather = weatherClass.getDeclaredConstructor().newInstance()
        weatherClass.getMethod("setRealTime", realtimeClass).invoke(weather, realtime)
        weatherClass.getDeclaredField("mCityId").apply { isAccessible = true }
            .set(weather, cityId)

        val cityClass = loader.loadClass("com.miui.weather2.structures.CityData")
        val city = cityClass.getDeclaredConstructor().newInstance()
        cityClass.getMethod("setCityId", String::class.java).invoke(city, cityId)
        cityClass.getMethod("setName", String::class.java).invoke(city, cityName)
        cityClass.getMethod("setPosition", Int::class.javaPrimitiveType!!)
            .invoke(city, 0)
        cityClass.getMethod("setWeatherData", weatherClass).invoke(city, weather)
        return city
    }

    /** Create the GL surface with MIUI's package identity but host resources. */
    fun createSurface(context: Context): GLSurfaceView {
        val engine = initialize(context)
        val wrapped = OriginalPackageContext(
            context,
            engine.originalApplication,
            engine.classLoader
        )
        return GLSurfaceView(wrapped)
    }

    /** Attach the original u2.s bridge; its constructor installs u2.m as renderer. */
    fun attachRenderer(surface: GLSurfaceView, overlay: View): SurfaceBridge {
        val engine = initialize(surface.context)
        val bridgeClass = engine.classLoader.loadClass("u2.s")
        val constructor = bridgeClass.getDeclaredConstructor(
            GLSurfaceView::class.java,
            View::class.java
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
