package com.tahsen.weatherglass.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class OpenMeteoService {
    private fun getJson(url: String): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 12000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "WeatherGlass/0.1 Android")
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Weather service returned HTTP ${connection.responseCode}")
            }
            return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    fun searchPlaces(name: String): List<Place> {
        val encoded = URLEncoder.encode(name, "UTF-8")
        val json = getJson("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=8&language=en&format=json")
        val results = json.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).mapNotNull { index ->
            val item = results.optJSONObject(index) ?: return@mapNotNull null
            Place(
                name = item.optString("name"),
                admin1 = item.optString("admin1").takeIf { it.isNotBlank() && it != "null" },
                country = item.optString("country"),
                latitude = item.optDouble("latitude"),
                longitude = item.optDouble("longitude"),
                timezone = item.optString("timezone").takeIf { it.isNotBlank() }
            )
        }
    }

    fun fetchWeather(place: Place): WeatherSnapshot {
        val currentFields = "temperature_2m,relative_humidity_2m,apparent_temperature,dew_point_2m,precipitation,rain,weather_code,is_day,wind_speed_10m,wind_direction_10m,pressure_msl,cloud_cover"
        val hourlyFields = "temperature_2m,weather_code,precipitation_probability"
        val dailyFields = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset"
        val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=${place.latitude}&longitude=${place.longitude}" +
            "&current=$currentFields&hourly=$hourlyFields&daily=$dailyFields&forecast_days=7&timezone=auto&timeformat=iso8601"
        val root = getJson(forecastUrl)
        val c = root.getJSONObject("current")
        val current = CurrentWeather(
            time = c.optString("time"),
            temperature = c.optDouble("temperature_2m"),
            feelsLike = c.optDouble("apparent_temperature"),
            humidity = c.optInt("relative_humidity_2m"),
            dewPoint = c.optDouble("dew_point_2m"),
            precipitation = c.optDouble("precipitation"),
            rain = c.optDouble("rain"),
            weatherCode = c.optInt("weather_code"),
            isDay = c.optInt("is_day", 1) == 1,
            windSpeed = c.optDouble("wind_speed_10m"),
            windDirection = c.optInt("wind_direction_10m"),
            pressure = c.optDouble("pressure_msl"),
            cloudCover = c.optInt("cloud_cover")
        )

        val h = root.getJSONObject("hourly")
        val hTimes = h.getJSONArray("time")
        val hTemps = h.getJSONArray("temperature_2m")
        val hCodes = h.getJSONArray("weather_code")
        val hRain = h.getJSONArray("precipitation_probability")
        val currentHour = current.time.take(13)
        val start = (0 until hTimes.length()).firstOrNull { hTimes.optString(it).take(13) >= currentHour } ?: 0
        val hourly = (start until minOf(start + 24, hTimes.length())).map { i ->
            HourForecast(hTimes.optString(i), hTemps.optDouble(i), hCodes.optInt(i), hRain.optInt(i))
        }

        val d = root.getJSONObject("daily")
        val dTimes = d.getJSONArray("time")
        val dCodes = d.getJSONArray("weather_code")
        val dHigh = d.getJSONArray("temperature_2m_max")
        val dLow = d.getJSONArray("temperature_2m_min")
        val dRain = d.getJSONArray("precipitation_probability_max")
        val dSunrise = d.getJSONArray("sunrise")
        val dSunset = d.getJSONArray("sunset")
        val daily = (0 until dTimes.length()).map { i ->
            DayForecast(dTimes.optString(i), dCodes.optInt(i), dHigh.optDouble(i), dLow.optDouble(i),
                dRain.optInt(i), dSunrise.optString(i), dSunset.optString(i))
        }

        val air = try {
            val airJson = getJson(
                "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=${place.latitude}&longitude=${place.longitude}" +
                    "&current=us_aqi,pm2_5,pm10&hourly=uv_index&timezone=auto"
            )
            val ac = airJson.optJSONObject("current")
            val hourlyAir = airJson.optJSONObject("hourly")
            val uvArray = hourlyAir?.optJSONArray("uv_index")
            val times = hourlyAir?.optJSONArray("time")
            val index = if (times != null) (0 until times.length()).firstOrNull { times.optString(it).take(13) >= currentHour } ?: 0 else 0
            AirQuality(
                aqi = ac?.optInt("us_aqi")?.takeIf { ac.has("us_aqi") && !ac.isNull("us_aqi") },
                pm25 = ac?.optDouble("pm2_5")?.takeIf { ac.has("pm2_5") && !ac.isNull("pm2_5") },
                pm10 = ac?.optDouble("pm10")?.takeIf { ac.has("pm10") && !ac.isNull("pm10") },
                uvIndex = uvArray?.optDouble(index)
            )
        } catch (_: Exception) {
            AirQuality(null, null, null, null)
        }
        return WeatherSnapshot(place, current, hourly, daily, air)
    }
}
