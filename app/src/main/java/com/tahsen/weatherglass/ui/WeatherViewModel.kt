package com.tahsen.weatherglass.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahsen.weatherglass.data.Place
import com.tahsen.weatherglass.data.WeatherRepository
import com.tahsen.weatherglass.data.WeatherUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {
    private val repository = WeatherRepository()
    private val _state = MutableStateFlow(WeatherUiState())
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()
    private var selectedPlace: Place = repository.defaultPlace()

    init { refresh() }

    fun updateQuery(value: String) { _state.update { it.copy(query = value) } }

    fun search() {
        val query = state.value.query.trim()
        if (query.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(isSearching = true, error = null) }
            try {
                val places = repository.search(query)
                val place = places.firstOrNull()
                if (place == null) {
                    _state.update { it.copy(isSearching = false, error = "No matching places found. Try a nearby city name.") }
                } else {
                    selectedPlace = place
                    load(place)
                }
            } catch (e: Exception) {
                _state.update { it.copy(isSearching = false, error = e.message ?: "Could not search for that place.") }
            }
        }
    }

    fun refresh() = load(selectedPlace)

    fun loadCoordinates(latitude: Double, longitude: Double) {
        val place = Place("Current location", null, "Nearby", latitude, longitude, null)
        selectedPlace = place
        load(place)
    }

    private fun load(place: Place) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, isSearching = false, error = null) }
            try {
                val result = repository.weather(place)
                _state.update { it.copy(isLoading = false, isSearching = false, snapshot = result, error = null, query = "") }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, isSearching = false,
                        error = e.message ?: "Unable to load weather. Check your connection.")
                }
            }
        }
    }
}
