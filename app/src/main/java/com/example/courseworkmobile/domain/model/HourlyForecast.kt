package com.example.courseworkmobile.domain.model

data class HourlyForecast(
    val time: String,
    val temperature: Double?,
    val weatherCode: Int?,
    val precipitationProbability: Int?,
    val humidity: Int?,
    val windSpeed: Double?,
)
