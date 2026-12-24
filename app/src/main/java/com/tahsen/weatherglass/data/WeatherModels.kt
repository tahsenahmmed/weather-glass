package com.tahsen.weatherglass.data

data class Place(val name: String, val admin1: String?, val country: String, val latitude: Double, val longitude: Double, val timezone: String?)

data class CurrentWeather(
    val time: String, val temperature: Double, val feelsLike: Double, val humidity: Int,
    val dewPoint: Double, val precipitation: Double, val rain: Double, val weatherCode: Int,
    val isDay: Boolean, val windSpeed: Double, val windDirection: Int, val pressure: Double,
    val cloudCover: Int
)

data class HourForecast(val time: String, val temperature: Double, val code: Int, val precipitationProbability: Int)
data class DayForecast(val date: String, val code: Int, val high: Double, val low: Double, val rainChance: Int, val sunrise: String, val sunset: String)
data class AirQuality(val aqi: Int?, val pm25: Double?, val pm10: Double?, val uvIndex: Double?)

data class WeatherSnapshot(
    val place: Place,
    val current: CurrentWeather,
    val hourly: List<HourForecast>,
    val daily: List<DayForecast>,
    val air: AirQuality
)

data class WeatherUiState(
    val isLoading: Boolean = true,
    val isSearching: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val snapshot: WeatherSnapshot? = null
)
