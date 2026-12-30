package com.rostovcoolov.miuweather

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Animated first-pass weather scene.
 * The original APK's GLSL programs and binary .zstc resources are preserved
 * separately for renderer-level porting; this Compose scene is a safe fallback
 * and maps live Open-Meteo weather codes to visible effects.
 */
@Composable
fun WeatherScene(
    weatherCode: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "weather-scene")
    val drift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "cloud-drift"
    )
    val particles by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "precipitation"
    )
    val flash by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "storm-flash"
    )

    Canvas(modifier = modifier.fillMaxWidth().height(190.dp)) {
        val w = size.width
        val h = size.height
        val storm = weatherCode >= 95
        val snow = weatherCode in 71..77 || weatherCode in 85..86
        val rain = weatherCode in 51..67 || weatherCode in 80..82 || storm
        val fog = weatherCode == 45 || weatherCode == 48
        val cloudy = weatherCode >= 2 || fog

        val top = when {
            storm -> Color(0xFF17283D)
            rain || snow -> Color(0xFF29445F)
            !isDay -> Color(0xFF101B38)
            else -> Color(0xFF3985B9)
        }
        val bottom = when {
            storm -> Color(0xFF43556A)
            rain || snow -> Color(0xFF7895A9)
            !isDay -> Color(0xFF293A64)
            else -> Color(0xFFB9D9E8)
        }
        drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, h))

        if (!cloudy && isDay) {
            val sun = Offset(w * .72f, h * .30f)
            drawCircle(Color(0xFFFFE9A6).copy(alpha = .16f), h * .20f, sun)
            drawCircle(Color(0xFFFFE6A0), h * .105f, sun)
            drawCircle(Color.White.copy(alpha = .25f), h * .105f, sun, style = Stroke(h * .008f))
        } else if (!isDay && !rain && !snow) {
            val moon = Offset(w * .72f, h * .29f)
            drawCircle(Color(0xFFFFF2C6), h * .09f, moon)
            drawCircle(top, h * .082f, Offset(moon.x + h * .035f, moon.y - h * .025f))
            for (i in 0..14) {
                val x = ((i * 73f) % w)
                val y = ((i * 37f) % (h * .55f))
                drawCircle(Color.White.copy(alpha = .55f), 1.4f, Offset(x, y))
            }
        }

        val cloudColor = if (storm) Color(0xFF394B5D) else Color(0xFFE9F1F5)
        drawCloud(w * (.25f + drift * .10f), h * .38f, h * .18f, cloudColor.copy(alpha = .94f))
        drawCloud(w * (.70f - drift * .12f), h * .49f, h * .22f, cloudColor.copy(alpha = if (rain || snow) .98f else .78f))
        if (cloudy) drawCloud(w * (.48f + drift * .08f), h * .27f, h * .14f, cloudColor.copy(alpha = .58f))

        if (fog) {
            for (i in 0..3) {
                val y = h * (.62f + i * .075f)
                drawLine(Color.White.copy(alpha = .28f), Offset(0f, y), Offset(w, y), h * .025f)
            }
        }

        if (rain || snow) {
            val count = if (snow) 42 else 64
            for (i in 0 until count) {
                val seedX = ((i * 47.3f) % w)
                val phase = (particles + i * .137f) % 1f
                val x = if (snow) (seedX + sin((phase * 2f * PI).toFloat() + i) * 18f) else seedX - phase * 24f
                val y = ((i * 29.7f + phase * h * 1.35f) % h)
                if (snow) {
                    drawCircle(Color.White.copy(alpha = .75f), 1.5f + (i % 3), Offset(x, y))
                } else {
                    drawLine(Color(0xFFD7EAF5).copy(alpha = .55f), Offset(x, y), Offset(x - 5f, y + 15f), 1.6f)
                }
            }
        }
        if (storm && flash > .965f) {
            val bolt = Path().apply {
                moveTo(w * .55f, h * .49f); lineTo(w * .49f, h * .68f)
                lineTo(w * .54f, h * .67f); lineTo(w * .47f, h * .88f)
                lineTo(w * .61f, h * .62f); lineTo(w * .55f, h * .63f); close()
            }
            drawPath(bolt, Color(0xFFFFE9A0))
        }
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF10243A).copy(alpha = .35f)), h * .62f, h))
    }
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, radius: Float, color: Color) {
    drawCircle(color.copy(alpha = .72f), radius * .74f, Offset(cx - radius * .48f, cy + radius * .10f))
    drawCircle(color, radius, Offset(cx, cy))
    drawCircle(color.copy(alpha = .96f), radius * .78f, Offset(cx + radius * .58f, cy + radius * .16f))
    drawRoundRect(color, Offset(cx - radius * 1.05f, cy + radius * .12f), Size(radius * 2.1f, radius * .72f), androidx.compose.ui.geometry.CornerRadius(radius * .34f))
}