package com.example.courseworkmobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class HourlyForecastDto(
    @SerializedName("time")
    val time: List<String>?,
    @SerializedName("temperature_2m")
    val temperature: List<Double?>?,
    @SerializedName("weather_code")
    val weatherCode: List<Int?>?,
    @SerializedName("precipitation_probability")
    val precipitationProbability: List<Int?>?,
    @SerializedName("relative_humidity_2m")
    val humidity: List<Int?>?,
    @SerializedName("wind_speed_10m")
    val windSpeed: List<Double?>?,
)
