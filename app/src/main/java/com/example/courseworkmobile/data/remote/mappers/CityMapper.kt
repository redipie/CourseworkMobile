package com.example.courseworkmobile.data.remote.mappers

import com.example.courseworkmobile.data.remote.dto.CityResponseDto
import com.example.courseworkmobile.domain.model.CityCandidate

fun CityResponseDto.toDomainOrNull(): CityCandidate? {
    val cityName = name?.takeIf { it.isNotBlank() } ?: return null
    val lat = latitude ?: return null
    val lon = longitude ?: return null

    return CityCandidate(
        name = cityName,
        country = country.orEmpty().ifBlank { "Unknown" },
        region = region?.takeIf { it.isNotBlank() },
        latitude = lat,
        longitude = lon,
    )
}
