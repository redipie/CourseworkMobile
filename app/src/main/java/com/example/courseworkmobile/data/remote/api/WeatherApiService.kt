package com.example.courseworkmobile.data.remote.api

import com.example.courseworkmobile.data.remote.dto.WeatherResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT,
        @Query("hourly") hourly: String = HOURLY,
        @Query("daily") daily: String = DAILY,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("temperature_unit") temperatureUnit: String,
        @Query("wind_speed_unit") windSpeedUnit: String,
    ): WeatherResponseDto

    companion object {
        private const val CURRENT = "temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m"
        private const val HOURLY = "temperature_2m,weather_code,precipitation_probability,relative_humidity_2m,wind_speed_10m"
        private const val DAILY = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max"
    }
}
