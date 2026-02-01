package com.example.weatherapp.network

import retrofit2.http.GET
import retrofit2.http.Query
import com.example.weatherapp.data.GeocodingResponse
import com.example.weatherapp.data.WeatherResponse

interface WeatherApi {
    @GET("v1/search")
    suspend fun searchCity(@Query("name") name: String, @Query("count") count: Int = 1): GeocodingResponse

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "temperature_2m,weathercode,relative_humidity_2m,wind_speed_10m",
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,weathercode",
        @Query("timezone") timezone: String = "auto",
        @Query("temperature_unit") unit: String
    ): WeatherResponse
}