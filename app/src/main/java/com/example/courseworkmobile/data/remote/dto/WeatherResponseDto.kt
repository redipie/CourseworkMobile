package com.example.courseworkmobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WeatherResponseDto(
    @SerializedName("timezone")
    val timezone: String?,
    @SerializedName("current")
    val current: CurrentWeatherDto?,
    @SerializedName("daily")
    val daily: DailyForecastDto?,
    @SerializedName("hourly")
    val hourly: HourlyForecastDto?,
)
