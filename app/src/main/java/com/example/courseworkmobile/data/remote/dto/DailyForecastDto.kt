package com.example.courseworkmobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DailyForecastDto(
    @SerializedName("time")
    val time: List<String>?,
    @SerializedName("weather_code")
    val weatherCode: List<Int?>?,
    @SerializedName("temperature_2m_max")
    val maxTemperature: List<Double?>?,
    @SerializedName("temperature_2m_min")
    val minTemperature: List<Double?>?,
    @SerializedName("precipitation_probability_max")
    val precipitationProbability: List<Int?>?,
    @SerializedName("wind_speed_10m_max")
    val maxWindSpeed: List<Double?>?,
)
