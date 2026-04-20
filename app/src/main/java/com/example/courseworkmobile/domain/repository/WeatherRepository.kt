package com.example.courseworkmobile.domain.repository

import com.example.courseworkmobile.domain.model.CityCandidate
import com.example.courseworkmobile.domain.model.CityWeather
import com.example.courseworkmobile.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    val unitSystem: Flow<UnitSystem>
    val lastSelectedCityId: Flow<Long?>

    fun observeCitiesWithWeather(): Flow<List<CityWeather>>

    fun observeCityWithWeather(cityId: Long): Flow<CityWeather?>

    suspend fun searchCities(query: String): List<CityCandidate>

    suspend fun addCity(candidate: CityCandidate): Long

    suspend fun deleteCity(cityId: Long)

    suspend fun refreshCity(cityId: Long)

    suspend fun refreshAll()

    suspend fun setUnitSystem(unitSystem: UnitSystem)

    suspend fun setLastSelectedCity(cityId: Long)
}
