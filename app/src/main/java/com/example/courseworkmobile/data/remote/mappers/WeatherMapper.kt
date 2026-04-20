package com.example.courseworkmobile.data.remote.mappers

import com.example.courseworkmobile.data.remote.dto.WeatherResponseDto
import com.example.courseworkmobile.domain.model.CurrentWeather
import com.example.courseworkmobile.domain.model.DailyForecast
import com.example.courseworkmobile.domain.model.HourlyForecast
import com.example.courseworkmobile.domain.model.UnitSystem
import com.example.courseworkmobile.domain.model.WeatherForecast

fun WeatherResponseDto.toDomain(
    cityId: Long,
    unitSystem: UnitSystem,
    updatedAtMillis: Long,
): WeatherForecast? {
    val currentDto = current ?: return null

    return WeatherForecast(
        cityId = cityId,
        updatedAtMillis = updatedAtMillis,
        timezone = timezone.orEmpty().ifBlank { "auto" },
        unitSystem = unitSystem,
        current = CurrentWeather(
            time = currentDto.time.orEmpty(),
            temperature = currentDto.temperature,
            weatherCode = currentDto.weatherCode,
            windSpeed = currentDto.windSpeed,
            humidity = currentDto.humidity,
            precipitation = currentDto.precipitation,
        ),
        daily = daily.toDailyForecasts(),
        hourly = hourly.toHourlyForecasts(),
    )
}

private fun com.example.courseworkmobile.data.remote.dto.DailyForecastDto?.toDailyForecasts(): List<DailyForecast> {
    val dto = this ?: return emptyList()
    val dates = dto.time.orEmpty()
    return dates.indices.map { index ->
        DailyForecast(
            date = dates[index],
            weatherCode = dto.weatherCode?.getOrNull(index),
            minTemperature = dto.minTemperature?.getOrNull(index),
            maxTemperature = dto.maxTemperature?.getOrNull(index),
            precipitationProbability = dto.precipitationProbability?.getOrNull(index),
            maxWindSpeed = dto.maxWindSpeed?.getOrNull(index),
        )
    }
}

private fun com.example.courseworkmobile.data.remote.dto.HourlyForecastDto?.toHourlyForecasts(): List<HourlyForecast> {
    val dto = this ?: return emptyList()
    val hours = dto.time.orEmpty()
    return hours.indices.take(24).map { index ->
        HourlyForecast(
            time = hours[index],
            temperature = dto.temperature?.getOrNull(index),
            weatherCode = dto.weatherCode?.getOrNull(index),
            precipitationProbability = dto.precipitationProbability?.getOrNull(index),
            humidity = dto.humidity?.getOrNull(index),
            windSpeed = dto.windSpeed?.getOrNull(index),
        )
    }
}
