package com.tahsen.weatherglass.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tahsen.weatherglass.data.CurrentWeather
import com.tahsen.weatherglass.data.DayForecast
import com.tahsen.weatherglass.data.HourForecast
import com.tahsen.weatherglass.data.WeatherSnapshot
import com.tahsen.weatherglass.ui.components.GlassSurface
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val white = Color.White

@Composable
fun WeatherGlassApp(vm: WeatherViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val weather = state.snapshot
    val context = LocalContext.current
    val locationManager = remember { context.getSystemService(Context.LOCATION_SERVICE) as LocationManager }
    fun fetchDeviceLocation() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                locationManager.getCurrentLocation(LocationManager.NETWORK_PROVIDER, null, context.mainExecutor) { location ->
                    if (location != null) vm.loadCoordinates(location.latitude, location.longitude)
                }
            } else {
                @Suppress("DEPRECATION")
                val location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                if (location != null) vm.loadCoordinates(location.latitude, location.longitude)
            }
        } catch (_: SecurityException) { }
    }
    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> if (result.values.any { it }) fetchDeviceLocation() }
    fun requestDeviceLocation() {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) fetchDeviceLocation()
        else locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    val isDay = weather?.current?.isDay ?: true
    val weatherCode = weather?.current?.weatherCode ?: 0
    val sky = weatherPalette(weatherCode, isDay)
    val ambientTint = when (weatherCode) {
        0, 1 -> Color(0xFFFFD99A)
        2, 3, 45, 48 -> Color(0xFFD5E5F0)
        in 51..67, in 80..82 -> Color(0xFF8FC9E8)
        in 71..86 -> Color(0xFFE5F2FF)
        else -> Color(0xFFB8B6F2)
    }

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(sky)))
        WeatherAtmosphere(
            weatherCode = weatherCode,
            isDay = isDay,
            modifier = Modifier.fillMaxSize()
        )
        // Ambient colour fields reinforce the live weather scene.
        Box(Modifier.size(250.dp).offset(x = 190.dp, y = 85.dp).blur(80.dp).background(ambientTint.copy(alpha = if (isDay) .42f else .13f), CircleShape))
        Box(Modifier.size(220.dp).offset(x = (-75).dp, y = 390.dp).blur(85.dp).background(Color(0xFFB4E5E9).copy(alpha = .30f), CircleShape))
        Box(Modifier.size(260.dp).offset(x = (-115).dp, y = 690.dp).blur(100.dp).background(Color(0xFFE7B58E).copy(alpha = if (isDay) .20f else .075f), CircleShape))

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 21.dp).padding(top = 54.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("WEATHER GLASS", color = white.copy(.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, null, tint = white, modifier = Modifier.size(17.dp))
                        Text(weather?.place?.name ?: "Dhaka", color = white, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                        weather?.place?.country?.let { Text(" · $it", color = white.copy(.72f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
                IconButton(onClick = { requestDeviceLocation() }) {
                    Icon(Icons.Rounded.LocationOn, "Use current location", tint = white)
                }
                IconButton(onClick = { vm.refresh() }, enabled = !state.isLoading) {
                    Icon(Icons.Rounded.Refresh, "Refresh weather", tint = white)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = vm::updateQuery,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search city", color = white.copy(.58f), fontSize = 14.sp) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = white.copy(.7f)) },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = white, unfocusedTextColor = white,
                        focusedBorderColor = white.copy(.42f), unfocusedBorderColor = white.copy(.16f),
                        cursorColor = white, focusedContainerColor = white.copy(.12f),
                        unfocusedContainerColor = white.copy(.075f)
                    )
                )
                IconButton(onClick = vm::search, enabled = state.query.isNotBlank() && !state.isSearching) {
                    if (state.isSearching) CircularProgressIndicator(Modifier.size(20.dp), color = white, strokeWidth = 2.dp)
                    else Icon(Icons.Rounded.Search, "Search location", tint = white)
                }
            }

            if (state.isLoading && weather == null) {
                Box(Modifier.fillMaxWidth().padding(vertical = 50.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = white)
                }
            }

            state.error?.let { error ->
                GlassSurface(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Couldn't update weather", color = white, fontWeight = FontWeight.SemiBold)
                        Text(error, color = white.copy(.75f), fontSize = 13.sp)
                        TextButton(onClick = { vm.refresh() }) { Text("Try again", color = white) }
                    }
                }
            }

            if (weather != null) {
                AnimatedContent(weather.current, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "current-weather") { current ->
                    CurrentHero(current, weather)
                }
                GlassSurface(Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("NEXT 24 HOURS", color = white.copy(.68f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            weather.hourly.take(24).forEachIndexed { index, hour -> HourItem(hour, index == 0) }
                        }
                    }
                }

                Text("Weather details", color = white, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.3).sp)
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    MetricCard(Modifier.weight(1f), "FEELS LIKE", "${weather.current.feelsLike.roundToInt()}°", "Actual temperature ${weather.current.temperature.roundToInt()}°", Icons.Rounded.Thermostat)
                    MetricCard(Modifier.weight(1f), "HUMIDITY", "${weather.current.humidity}%", "Dew point ${weather.current.dewPoint.roundToInt()}°", Icons.Rounded.Opacity)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    MetricCard(Modifier.weight(1f), "WIND", "${weather.current.windSpeed.roundToInt()} km/h", direction(weather.current.windDirection), Icons.Rounded.Air)
                    MetricCard(Modifier.weight(1f), "RAIN", "${weather.current.precipitation} mm", "Current precipitation", Icons.Rounded.Cloud)
                }

                Text("Air quality", color = white, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.3).sp)
                GlassSurface(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("US AQI", color = white.copy(.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text(weather.air.aqi?.toString() ?: "—", color = white, fontSize = 34.sp, fontWeight = FontWeight.Medium)
                                Text(weather.air.aqi?.let { aqiLabel(it) } ?: "Air quality unavailable", color = white.copy(.78f), fontSize = 12.sp)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("PM2.5  ${weather.air.pm25?.let { "%.1f".format(it) } ?: "—"} µg/m³", color = white.copy(.88f), fontSize = 12.sp)
                                Text("PM10  ${weather.air.pm10?.let { "%.1f".format(it) } ?: "—"} µg/m³", color = white.copy(.88f), fontSize = 12.sp)
                                Text("UV  ${weather.air.uvIndex?.let { "%.1f".format(it) } ?: "—"}", color = white.copy(.88f), fontSize = 12.sp)
                            }
                        }
                        weather.air.aqi?.let { androidx.compose.material3.LinearProgressIndicator(progress = { (it.coerceIn(0, 300) / 300f) }, modifier = Modifier.fillMaxWidth().height(5.dp), color = aqiColor(it), trackColor = white.copy(.18f)) }
                    }
                }

                Text("7-day forecast", color = white, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.3).sp)
                GlassSurface(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                        weather.daily.forEachIndexed { index, day -> DayRow(day, index == 0) }
                    }
                }
                Text("Weather data by Open-Meteo · Forecasts are model-based", color = white.copy(.55f), fontSize = 10.sp)
            }
            if (state.isLoading && weather != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(15.dp), color = white, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Updating forecast…", color = white.copy(.7f), fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun CurrentHero(current: CurrentWeather, snapshot: WeatherSnapshot) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(38.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 23.dp, vertical = 21.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("CURRENT CONDITIONS", color = white.copy(.62f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                    Text(weatherDescription(current.weatherCode), color = white, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text("Feels like ${current.feelsLike.roundToInt()}°", color = white.copy(.72f), fontSize = 12.sp)
                }
                Box(
                    Modifier.size(66.dp).background(
                        Brush.radialGradient(listOf(white.copy(.25f), white.copy(.025f))),
                        CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        when (current.weatherCode) {
                            0, 1 -> Icons.Rounded.WbSunny
                            2, 3, 45, 48 -> Icons.Rounded.Cloud
                            else -> Icons.Rounded.Opacity
                        },
                        contentDescription = null,
                        tint = white,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                Text(
                    "${current.temperature.roundToInt()}°",
                    color = white,
                    fontSize = 88.sp,
                    lineHeight = 91.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-5).sp
                )
                Column(Modifier.padding(bottom = 13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("HIGH", color = white.copy(.58f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("${snapshot.daily.firstOrNull()?.high?.roundToInt() ?: "—"}°", color = white, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("LOW  ${snapshot.daily.firstOrNull()?.low?.roundToInt() ?: "—"}°", color = white.copy(.72f), fontSize = 11.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(white.copy(.16f)))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Air, null, tint = white.copy(.78f), modifier = Modifier.size(15.dp))
                Text("${current.windSpeed.roundToInt()} km/h wind", color = white.copy(.88f), fontSize = 11.sp)
                Box(Modifier.size(3.dp).background(white.copy(.55f), CircleShape))
                Icon(Icons.Rounded.Opacity, null, tint = white.copy(.78f), modifier = Modifier.size(15.dp))
                Text("${current.humidity}% humidity", color = white.copy(.88f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun HourItem(hour: HourForecast, isNow: Boolean) {
    GlassSurface(
        shape = RoundedCornerShape(23.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 13.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                if (isNow) "NOW" else formatHour(hour.time),
                color = white.copy(if (isNow) .98f else .72f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = .7.sp
            )
            Text(weatherEmoji(hour.code), fontSize = 23.sp)
            Text("${hour.temperature.roundToInt()}°", color = white, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("${hour.precipitationProbability}%", color = white.copy(.72f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun MetricCard(modifier: Modifier, label: String, value: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    GlassSurface(modifier, contentPadding = androidx.compose.foundation.layout.PaddingValues(15.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, null, tint = white.copy(.75f), modifier = Modifier.size(15.dp))
                Text(label, color = white.copy(.68f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
            }
            Text(value, color = white, fontSize = 24.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(detail, color = white.copy(.68f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DayRow(day: DayForecast, today: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(if (today) "Today" else formatDate(day.date), color = white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("${weatherDescription(day.code)} · Rain ${day.rainChance}%", color = white.copy(.66f), fontSize = 10.sp)
        }
        Text(weatherEmoji(day.code), fontSize = 20.sp)
        Spacer(Modifier.width(16.dp))
        Text("${day.high.roundToInt()}°", color = white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(12.dp))
        Text("${day.low.roundToInt()}°", color = white.copy(.62f), fontSize = 14.sp)
    }
}


private fun weatherPalette(code: Int, isDay: Boolean): List<Color> = when {
    !isDay -> when (code) {
        in 51..67, in 80..82 -> listOf(Color(0xFF101B35), Color(0xFF1D3558), Color(0xFF31516D), Color(0xFF596F83))
        95, 96, 99 -> listOf(Color(0xFF101326), Color(0xFF252B4A), Color(0xFF3B4268), Color(0xFF59627D))
        else -> listOf(Color(0xFF080F2B), Color(0xFF172B50), Color(0xFF304C70), Color(0xFF637B91))
    }
    code == 0 || code == 1 -> listOf(Color(0xFF17436D), Color(0xFF4389AA), Color(0xFF9CCBD2), Color(0xFFE8DCC8))
    code == 2 || code == 3 -> listOf(Color(0xFF294A69), Color(0xFF557D98), Color(0xFFA9C3CA), Color(0xFFE2E1D9))
    code == 45 || code == 48 -> listOf(Color(0xFF42586C), Color(0xFF718A9A), Color(0xFFB5C5C9), Color(0xFFE0E3DF))
    code in 51..67 || code in 80..82 -> listOf(Color(0xFF183A59), Color(0xFF315F80), Color(0xFF7099AC), Color(0xFFB6C9CA))
    code in 71..77 || code in 85..86 -> listOf(Color(0xFF38566F), Color(0xFF7897AD), Color(0xFFBED1D9), Color(0xFFE8EEF0))
    else -> listOf(Color(0xFF252B4A), Color(0xFF454D70), Color(0xFF777F9B), Color(0xFFD0C9C6))
}

private fun weatherDescription(code: Int): String = when (code) {
    0 -> "Clear sky"
    1 -> "Mainly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Fog"
    51, 53, 55 -> "Drizzle"
    56, 57 -> "Freezing drizzle"
    61, 63, 65 -> "Rain"
    66, 67 -> "Freezing rain"
    71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain showers"
    85, 86 -> "Snow showers"
    95 -> "Thunderstorm"
    96, 99 -> "Thunderstorm with hail"
    else -> "Weather conditions"
}
private fun weatherEmoji(code: Int) = when (code) {
    0 -> "☀️"
    1, 2 -> "🌤️"
    3 -> "☁️"
    45, 48 -> "🌫️"
    in 51..67 -> "🌧️"
    in 71..77 -> "❄️"
    in 80..82 -> "🌦️"
    in 85..86 -> "🌨️"
    else -> "⛈️"
}
private fun direction(degrees: Int): String {
    val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    return "From the ${dirs[((degrees + 22) % 360) / 45]}"
}
private fun aqiLabel(aqi: Int) = when {
    aqi <= 50 -> "Good"
    aqi <= 100 -> "Moderate"
    aqi <= 150 -> "Unhealthy for sensitive groups"
    aqi <= 200 -> "Unhealthy"
    aqi <= 300 -> "Very unhealthy"
    else -> "Hazardous"
}
private fun aqiColor(aqi: Int) = when {
    aqi <= 50 -> Color(0xFF80D8A3)
    aqi <= 100 -> Color(0xFFF3D36B)
    aqi <= 150 -> Color(0xFFFFAD68)
    aqi <= 200 -> Color(0xFFE97979)
    else -> Color(0xFFB78DE5)
}
private fun formatHour(value: String): String = try {
    LocalDateTime.parse(value).format(DateTimeFormatter.ofPattern("ha", Locale.getDefault()))
} catch (_: Exception) { value.takeLast(5) }
private fun formatDate(value: String): String = try {
    LocalDate.parse(value).format(DateTimeFormatter.ofPattern("EEE", Locale.getDefault()))
} catch (_: Exception) { value }
