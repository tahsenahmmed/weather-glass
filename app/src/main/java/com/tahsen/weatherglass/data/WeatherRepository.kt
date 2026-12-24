package com.tahsen.weatherglass.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository(private val service: OpenMeteoService = OpenMeteoService()) {
    suspend fun search(query: String): List<Place> = withContext(Dispatchers.IO) { service.searchPlaces(query) }
    suspend fun weather(place: Place): WeatherSnapshot = withContext(Dispatchers.IO) { service.fetchWeather(place) }
    fun defaultPlace() = Place("Dhaka", "Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka")
}
