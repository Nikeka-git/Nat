package com.example.weatherapp.data

import java.util.Date

data class FavoriteCity(
    val cityId: String = "",
    val cityName: String = "",
    val note: String = "",
    val createdAt: Long = Date().time,
    val createdBy: String = ""
)
