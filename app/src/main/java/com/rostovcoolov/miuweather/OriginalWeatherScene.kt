package com.rostovcoolov.miuweather

import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Compose host for the original MIUI GLSurfaceView renderer.
 *
 * This host is experimental: successful compilation does not prove that the
 * original DEX bootstrap or weather model signatures work on a device.
 * Requires a completed tools/import_original_engine.py import. Until the
 * original DEX/native/resources are imported, this composable reports the
 * missing engine instead of crashing the rest of the app.
 */
@Composable
fun OriginalWeatherScene(
    cityId: String = "101010100",
    weatherTypeCode: String = "0",
    temperature: String = "22",
    humidity: String = "55",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = context as? LifecycleOwner
    val bridgeState = remember { mutableStateOf<OriginalMglRuntime.SurfaceBridge?>(null) }
    val errorState = remember { mutableStateOf<String?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            try {
                val surface = OriginalMglRuntime.createSurface(viewContext)
                val container = FrameLayout(surface.context)
                val overlay = FrameLayout(surface.context).apply {
                    isClickable = false
                    isFocusable = false
                    setWillNotDraw(false)
                }
                container.addView(
                    surface,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )
                container.addView(
                    overlay,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )

                val bridge = OriginalMglRuntime.attachRenderer(surface, overlay)
                val sample = OriginalMglRuntime.createWeatherData(
                    viewContext,
                    cityId,
                    weatherTypeCode,
                    temperature,
                    humidity
                )
                bridge.setWeatherData(listOf(sample))
                bridge.selectCity(cityId, weatherTypeCode.toIntOrNull() ?: 0, true)
                bridgeState.value = bridge
                container
            } catch (error: Exception) {
                errorState.value = error.message ?: error.javaClass.simpleName
                FrameLayout(viewContext)
            }
        }
    )

    DisposableEffect(lifecycleOwner, bridgeState.value) {
        val bridge = bridgeState.value
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> bridge?.resume()
                Lifecycle.Event.ON_PAUSE -> bridge?.pause()
                Lifecycle.Event.ON_DESTROY -> bridge?.release()
                else -> Unit
            }
            Unit
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        if (lifecycleOwner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true) {
            bridge?.resume()
        }
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
            bridge?.release()
            if (bridgeState.value === bridge) bridgeState.value = null
        }
    }

    errorState.value?.let { message ->
        Box(modifier = Modifier.fillMaxSize()) {
            Text("Оригинальный движок пока недоступен: $message")
        }
    }
}
