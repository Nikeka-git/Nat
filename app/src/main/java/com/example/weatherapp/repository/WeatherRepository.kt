package com.example.weatherapp.repository

import com.example.weatherapp.data.Location
import com.example.weatherapp.data.WeatherResponse
import com.example.weatherapp.network.WeatherApi
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class WeatherRepository(
    private val weatherApi: WeatherApi,  // weather
    private val geocodingApi: WeatherApi // search
) {
    private val weatherCache = ConcurrentHashMap<String, Pair<WeatherResponse?, Long>>()

    suspend fun searchCity(query: String): List<Location> {
        if (query.length < 3) return emptyList()
        return try {
            geocodingApi.searchCity(query).results
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getWeather(city: String, units: String = "celsius"): Result<WeatherResponse?> {
        return withContext(Dispatchers.IO) {
            try {
                val location = geocodingApi.searchCity(city).results.firstOrNull()
                    ?: return@withContext Result.failure(Exception("City not found"))

                val cacheKey = "${city}_${units}_${location.latitude}_${location.longitude}"

                // Check cache
                val cached = weatherCache[cacheKey]
                val now = System.currentTimeMillis()
                if (cached != null && now - cached.second < 5 * 60 * 1000) {
                    return@withContext Result.success(cached.first)
                }

                // Fetch new data
                val response = weatherApi.getWeather(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    temperature_unit = units
                )

                // Update cache
                weatherCache[cacheKey] = Pair(response, now)

                Result.success(response)
            } catch (e: Exception) {
                // Fallback to cache even on error
                val cacheKey = "${city}_celsius_${0.0}_${0.0}" // fallback key
                weatherCache[cacheKey]?.first?.let {
                    return@withContext Result.success(it)
                }
                Result.failure(e)
            }
        }
    }
}
