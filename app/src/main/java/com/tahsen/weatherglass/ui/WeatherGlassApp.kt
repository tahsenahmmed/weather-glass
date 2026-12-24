package com.tahsen.weatherglass.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tahsen.weatherglass.ui.components.GlassSurface

@Composable
fun WeatherGlassApp() {
    val transition = rememberInfiniteTransition(label = "sky")
    val drift = transition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud-drift"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xFF193B63), Color(0xFF397BA1), Color(0xFF9BC6D1), Color(0xFFE3D9C8))
                )
            )
        )
        Box(
            Modifier
                .size(250.dp)
                .offset(x = 190.dp + drift.value.dp, y = 90.dp)
                .blur(70.dp)
                .background(Color(0xFFFFD99A).copy(alpha = 0.52f), CircleShape)
        )
        Box(
            Modifier
                .size(210.dp)
                .offset(x = (-65).dp, y = 390.dp)
                .blur(80.dp)
                .background(Color(0xFFB4E5E9).copy(alpha = 0.35f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(top = 58.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TUESDAY, DECEMBER 24", color = Color.White.copy(.72f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, null, tint = Color.White.copy(.9f), modifier = Modifier.size(16.dp))
                        Text("Dhaka", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                GlassSurface(contentPadding = androidx.compose.foundation.layout.PaddingValues(11.dp), shape = CircleShape) {
                    Icon(Icons.Rounded.Cloud, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Mostly clear", color = Color.White.copy(.86f), fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Text("28°", color = Color.White, fontSize = 104.sp, lineHeight = 108.sp, fontWeight = FontWeight.Light, letterSpacing = (-5).sp)
                Text("H 30°   ·   L 21°", color = Color.White.copy(.78f), fontSize = 14.sp, letterSpacing = .4.sp)
            }

            GlassSurface(modifier = Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    Text("TODAY'S OUTLOOK", color = Color.White.copy(.68f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        HourForecast("NOW", "28°", "☀")
                        HourForecast("3 PM", "29°", "☀")
                        HourForecast("4 PM", "28°", "🌤")
                        HourForecast("5 PM", "26°", "🌤")
                        HourForecast("6 PM", "25°", "☾")
                    }
                }
            }

            Text("Conditions", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(Modifier.weight(1f), "FEELS LIKE", "31°", "A little warmer", Icons.Rounded.WbSunny)
                MetricCard(Modifier.weight(1f), "HUMIDITY", "68%", "Comfortable", Icons.Rounded.Opacity)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(Modifier.weight(1f), "WIND", "12 km/h", "From the south", Icons.Rounded.Air)
                MetricCard(Modifier.weight(1f), "AIR QUALITY", "Good", "AQI · 32", Icons.Rounded.Cloud)
            }
            Text("10-day forecast", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    DayForecast("Today", "Mostly clear", "30°", "21°")
                    DayForecast("Wednesday", "Partly cloudy", "29°", "20°")
                    DayForecast("Thursday", "Sunny", "30°", "20°")
                    DayForecast("Friday", "Cloudy", "28°", "19°")
                }
            }
            Text(
                "Weather Glass  ·  Preview",
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                color = Color.White.copy(.55f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun HourForecast(time: String, temp: String, symbol: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(time, color = Color.White.copy(.7f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Text(symbol, fontSize = 21.sp)
        Text(temp, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier,
    label: String,
    value: String,
    detail: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    GlassSurface(modifier = modifier, contentPadding = androidx.compose.foundation.layout.PaddingValues(15.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, null, tint = Color.White.copy(.75f), modifier = Modifier.size(15.dp))
                Text(label, color = Color.White.copy(.68f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
            }
            Text(value, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(detail, color = Color.White.copy(.68f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun DayForecast(day: String, condition: String, high: String, low: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(day, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(condition, color = Color.White.copy(.7f), fontSize = 11.sp, modifier = Modifier.weight(1.25f))
        Text(high, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.size(14.dp))
        Text(low, color = Color.White.copy(.62f), fontSize = 14.sp)
    }
}
