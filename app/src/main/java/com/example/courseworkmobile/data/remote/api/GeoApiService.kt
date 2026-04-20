package com.example.courseworkmobile.data.remote.api

import com.example.courseworkmobile.data.remote.dto.CityResponseDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface GeoApiService {
    @GET("v1/city")
    suspend fun searchCities(
        @Header("X-Api-Key") apiKey: String,
        @Query("name") name: String,
    ): List<CityResponseDto>
}
