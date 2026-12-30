package com.rostovcoolov.miuweather

import android.content.Context
import dalvik.system.DexClassLoader
import java.io.File

/**
 * Loads the original MIUI Weather DEX in an isolated class loader and initializes
 * its bundled MGL JNI library. The APK must first be processed by
 * tools/import_original_engine.py so classes.dex and libmglnative.so are present.
 *
 * This is an engine bootstrap/probe only. It does not create the original weather
 * scene or replace the current Activity UI.
 */
object OriginalMglRuntime {
    data class LoadedEngine(
        val classLoader: ClassLoader,
        val nativeVersion: String
    )

    @Volatile
    private var cached: LoadedEngine? = null

    @Synchronized
    fun initialize(context: Context): LoadedEngine {
        cached?.let { return it }

        val appContext = context.applicationContext
        val engineDir = File(appContext.codeCacheDir, "miui-original").apply {
            mkdirs()
        }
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
            ClassLoader.getPlatformClassLoader()
        )

        val nativeClass = loader.loadClass("miuix.mgl.MglNative")
        nativeClass.getMethod("init").invoke(null)
        val version = nativeClass.getMethod("getVersion").invoke(null) as? String
            ?: "unknown"

        // Force creation of the original native context so JNI linkage is checked now.
        val contextClass = loader.loadClass("miuix.mgl.MglContext")
        contextClass.getMethod("getInstance").invoke(null)

        return LoadedEngine(loader, version).also { cached = it }
    }
}
