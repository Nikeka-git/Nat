package com.example.weatherapp.repository

import android.content.Context
import com.example.weatherapp.data.Location
import com.example.weatherapp.data.WeatherResponse
import com.example.weatherapp.network.WeatherApi
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class WeatherRepository(
    private val weatherApi: WeatherApi,  // ← Только для погоды
    private val geocodingApi: WeatherApi, // ← Только для поиска
    private val context: Context
) {

    suspend fun searchCity(query: String): List<Location> {
        if (query.length < 3) return emptyList()
        return try {
            geocodingApi.searchCity(query).results  // ← geocodingApi!
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getWeather(city: String, units: String = "celsius"): Result<WeatherResponse?> {
        return withContext(Dispatchers.IO) {
            try {
                val location = geocodingApi.searchCity(city).results.firstOrNull()
                    ?: return@withContext Result.failure(Exception("City not found"))

                val cacheFile = File(context.cacheDir, "weather_cache.json")
                if (cacheFile.exists()) {
                    val cachedJson = cacheFile.readText()
                    val cachedWeather = Gson().fromJson(cachedJson, WeatherResponse::class.java)
                    return@withContext Result.success(cachedWeather)
                }

                val response = weatherApi.getWeather(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    temperature_unit = units
                )

                cacheFile.writeText(Gson().toJson(response))
                Result.success(response)
            } catch (e: Exception) {
                val cacheFile = File(context.cacheDir, "weather_cache.json")
                if (cacheFile.exists()) {
                    val cachedJson = cacheFile.readText()
                    val cachedWeather = Gson().fromJson(cachedJson, WeatherResponse::class.java)
                    return@withContext Result.success(cachedWeather)
                }
                Result.failure(e)
            }
        }
    }
}
