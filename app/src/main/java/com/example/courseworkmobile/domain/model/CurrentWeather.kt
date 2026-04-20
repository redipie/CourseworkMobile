package com.example.courseworkmobile.domain.model

data class CurrentWeather(
    val time: String,
    val temperature: Double?,
    val weatherCode: Int?,
    val windSpeed: Double?,
    val humidity: Int?,
    val precipitation: Double?,
)
