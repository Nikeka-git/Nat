package com.example.weatherapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.Location
import com.example.weatherapp.data.WeatherResponse
import com.example.weatherapp.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val isLoading: Boolean = false,
    val weather: WeatherResponse? = null,
    val suggestions: List<Location> = emptyList(),
    val error: String? = null,
    val isOffline: Boolean = false,
    val searchQuery: String = "",
    val units: String = "celsius",
    val currentCity: String = ""
)

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        if (query.length >= 2) {
            searchCities(query)
        } else {
            _uiState.value = _uiState.value.copy(suggestions = emptyList())
        }
    }

    private fun searchCities(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val cities = repository.searchCity(query)
                _uiState.value = _uiState.value.copy(
                    suggestions = cities,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    suggestions = emptyList(),
                    isLoading = false
                )
            }
        }
    }

    fun loadWeather(city: String) {
        Log.d("WeatherVM", "Loading weather for: $city, units: ${_uiState.value.units}")
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    error = null,
                    isOffline = false,
                    currentCity = city
                )

                val result = repository.getWeather(city, _uiState.value.units)
                Log.d("WeatherVM", "Weather result: ${result.isSuccess}, city: $city")

                result.fold(
                    { weather ->
                        Log.d("WeatherVM", "Weather loaded successfully: ${weather?.current?.temperature_2m}")
                        _uiState.value = _uiState.value.copy(
                            weather = weather,
                            isLoading = false
                        )
                    },
                    { error ->
                        Log.e("WeatherVM", "Weather load failed: ${error.message}", error)
                        _uiState.value = _uiState.value.copy(
                            error = error.message ?: "Loading error",
                            isLoading = false
                        )
                    }
                )
            } catch (e: Exception) {
                Log.e("WeatherVM", "Unexpected error in loadWeather", e)
                _uiState.value = _uiState.value.copy(
                    error = "Critical error: ${e.message}",
                    isLoading = false
                )
            }
        }
    }


    fun toggleUnits() {
        val newUnits = if (_uiState.value.units == "celsius") "fahrenheit" else "celsius"
        _uiState.value = _uiState.value.copy(units = newUnits)

        if (_uiState.value.currentCity.isNotEmpty()) {
            loadWeather(_uiState.value.currentCity)
        }
    }

    fun selectCity(location: Location) {
        _uiState.value = _uiState.value.copy(
            suggestions = emptyList(),
            searchQuery = location.name
        )
        loadWeather(location.name)
    }
}
