package com.example.weatherapp.data

data class CurrentWeather(
    val temperature_2m: Double?,
    val weathercode: Int?,
    val relative_humidity_2m: Double?,
    val wind_speed_10m: Double?,
    val time: String?
)