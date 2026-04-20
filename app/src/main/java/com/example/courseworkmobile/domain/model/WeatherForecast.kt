package com.example.courseworkmobile.domain.model

data class WeatherForecast(
    val cityId: Long,
    val updatedAtMillis: Long,
    val timezone: String,
    val unitSystem: UnitSystem,
    val current: CurrentWeather,
    val daily: List<DailyForecast>,
    val hourly: List<HourlyForecast>,
)
