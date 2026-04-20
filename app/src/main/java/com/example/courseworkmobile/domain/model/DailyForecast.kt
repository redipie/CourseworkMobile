package com.example.courseworkmobile.domain.model

data class DailyForecast(
    val date: String,
    val weatherCode: Int?,
    val minTemperature: Double?,
    val maxTemperature: Double?,
    val precipitationProbability: Int?,
    val maxWindSpeed: Double?,
)
