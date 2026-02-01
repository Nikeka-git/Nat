package com.example.weatherapp.data

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val elevation: Double,
    val current: CurrentWeather?,
    val current_units: CurrentUnits?,
    val daily: DailyWeather?,
    val daily_units: DailyUnits?,
    val timezone: String
)