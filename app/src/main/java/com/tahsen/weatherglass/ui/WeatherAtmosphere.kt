package com.tahsen.weatherglass.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Animated weather artwork painted behind the glass UI.
 * The soft atmospheric layer is deliberately blurred; precipitation stays
 * on a separate crisp layer so rain and snow remain legible.
 */
@Composable
fun WeatherAtmosphere(
    weatherCode: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier
) {
    val motion = rememberInfiniteTransition(label = "weather-atmosphere")
    val drift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000), RepeatMode.Restart),
        label = "cloud-drift"
    )
    val fall by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Restart),
        label = "precipitation-fall"
    )
    val stormPulse by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "storm-pulse"
    )

    val rainy = weatherCode in 51..67 || weatherCode in 80..82
    val snowy = weatherCode in 71..77 || weatherCode in 85..86
    val foggy = weatherCode == 45 || weatherCode == 48
    val stormy = weatherCode >= 95

    Canvas(modifier = modifier.fillMaxSize().blur(26.dp)) {
        val w = size.width
        val h = size.height
        val cloudColor = if (isDay) Color(0xFFEAF5FF) else Color(0xFFB9CDE4)
        val cloudAlpha = when {
            stormy -> .24f
            rainy -> .31f
            foggy -> .34f
            weatherCode >= 2 -> .43f
            else -> .16f
        }
        if (weatherCode <= 1 && !stormy) {
            val sun = Offset(w * .78f, h * .19f)
            drawCircle(Color(0xFFFFE2A6).copy(alpha = if (isDay) .30f else .10f), w * .17f, sun)
            drawCircle(Color(0xFFFFE9C5).copy(alpha = .42f), w * .075f, sun)
        } else if (!foggy) {
            val shift = drift * w * .30f
            val cloudCenters = listOf(
                Offset((w * .23f + shift) % (w * 1.2f), h * .22f),
                Offset((w * .75f - shift * .45f + w) % w, h * .37f),
                Offset((w * .38f + shift * .55f) % w, h * .67f)
            )
            cloudCenters.forEachIndexed { index, center ->
                val scale = if (index == 1) 1.18f else 1f
                val radius = w * .105f * scale
                drawCircle(cloudColor.copy(alpha = cloudAlpha * .52f), radius * 1.22f, center)
                drawCircle(cloudColor.copy(alpha = cloudAlpha), radius, center + Offset(-radius * .55f, radius * .12f))
                drawCircle(cloudColor.copy(alpha = cloudAlpha * .92f), radius * .78f, center + Offset(radius * .45f, -radius * .26f))
                drawCircle(cloudColor.copy(alpha = cloudAlpha * .72f), radius * .64f, center + Offset(radius, radius * .12f))
            }
        }
        if (foggy) {
            repeat(5) { index ->
                val y = h * (.27f + index * .105f)
                drawLine(cloudColor.copy(alpha = .16f), Offset(0f, y), Offset(w, y + sin(drift * 2f * PI + index) .toFloat() * 13f), strokeWidth = 32f)
            }
        }
        if (stormy) {
            drawCircle(Color(0xFFB8C9FF).copy(alpha = .035f + stormPulse * .07f), w * .42f, Offset(w * .72f, h * .31f))
        }
    }

    if (rainy || snowy || stormy) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val count = if (snowy) 42 else 64
            repeat(count) { index ->
                val seedX = ((index * 73) % 101) / 101f
                val seedY = ((index * 47) % 97) / 97f
                val x = seedX * w + if (snowy) sin((fall * 2f * PI + index).toDouble()).toFloat() * 12f else 0f
                val y = ((seedY * h + fall * h * (if (snowy) .35f else .9f)) % h)
                if (snowy) {
                    drawCircle(Color.White.copy(alpha = .52f), if (index % 4 == 0) 3.2f else 1.8f, Offset(x, y))
                } else {
                    drawLine(
                        Color(0xFFD8EDFF).copy(alpha = if (stormy) .34f else .27f),
                        Offset(x, y),
                        Offset(x - 8f, y + if (stormy) 25f else 17f),
                        strokeWidth = if (stormy) 2.1f else 1.35f,
                        cap = StrokeCap.Round
                    )
                }
            }
            if (stormy && stormPulse > .88f) {
                val bolt = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * .72f, h * .27f)
                    lineTo(w * .66f, h * .36f)
                    lineTo(w * .71f, h * .36f)
                    lineTo(w * .64f, h * .47f)
                }
                drawPath(bolt, Color(0xFFFFF2C4).copy(alpha = (stormPulse - .88f) * 7f), style = Stroke(width = 5f))
            }
        }
    }
}
