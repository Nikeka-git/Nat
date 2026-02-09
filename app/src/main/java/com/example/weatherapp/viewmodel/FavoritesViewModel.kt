package com.example.weatherapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.FavoriteCity
import com.example.weatherapp.firebase.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val favorites: List<FavoriteCity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class FavoritesViewModel(private val repository: FavoritesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(FavoritesUiState())
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getFavorites().collect { favorites ->
                _uiState.value = _uiState.value.copy(favorites = favorites)
            }
        }
    }

    fun addFavorite(cityName: String) {
        viewModelScope.launch {
            try {
                Log.d("FavoritesVM", "Adding city: $cityName")
                val newCity = FavoriteCity(
                    cityId = System.currentTimeMillis().toString(),
                    cityName = cityName,
                    createdBy = repository.getCurrentUid()
                )
                repository.addFavorite(newCity)
                Log.d("FavoritesVM", "Favorite added OK")
            } catch (e: Exception) {
                Log.e("FavoritesVM", "Add failed: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    error = "Ошибка: ${e.message}"
                )
            }
        }
    }


    fun updateNote(cityId: String, note: String) {
        viewModelScope.launch {
            val current = _uiState.value.favorites.find { it.cityId == cityId } ?: return@launch
            val updated = current.copy(note = note)
            repository.updateFavorite(updated)
        }
    }

    fun deleteFavorite(cityId: String) {
        viewModelScope.launch {
            repository.deleteFavorite(cityId)
        }
    }
}
