package com.example.courseworkmobile.data.repository

import com.example.courseworkmobile.data.datastore.UserPreferencesDataStore
import com.example.courseworkmobile.data.local.dao.CityDao
import com.example.courseworkmobile.data.local.dao.WeatherCacheDao
import com.example.courseworkmobile.data.local.entity.CityEntity
import com.example.courseworkmobile.data.local.entity.WeatherCacheEntity
import com.example.courseworkmobile.data.local.entity.toDomain
import com.example.courseworkmobile.data.remote.api.GeoApiService
import com.example.courseworkmobile.data.remote.api.WeatherApiService
import com.example.courseworkmobile.data.remote.dto.WeatherResponseDto
import com.example.courseworkmobile.data.remote.mappers.toDomain
import com.example.courseworkmobile.data.remote.mappers.toDomainOrNull
import com.example.courseworkmobile.domain.model.CityCandidate
import com.example.courseworkmobile.domain.model.CityWeather
import com.example.courseworkmobile.domain.model.UnitSystem
import com.example.courseworkmobile.domain.model.WeatherForecast
import com.example.courseworkmobile.domain.repository.WeatherAppException
import com.example.courseworkmobile.domain.repository.WeatherRepository
import com.google.gson.Gson
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class WeatherRepositoryImpl(
    private val cityDao: CityDao,
    private val weatherCacheDao: WeatherCacheDao,
    private val geoApiService: GeoApiService,
    private val geoFallbackApiService: GeoApiService,
    private val weatherApiService: WeatherApiService,
    private val weatherFallbackApiService: WeatherApiService,
    private val userPreferences: UserPreferencesDataStore,
    private val gson: Gson,
    private val apiNinjasKey: String,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : WeatherRepository {

    override val unitSystem: Flow<UnitSystem> = userPreferences.unitSystem
    override val lastSelectedCityId: Flow<Long?> = userPreferences.lastSelectedCityId

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCitiesWithWeather(): Flow<List<CityWeather>> {
        return unitSystem.flatMapLatest { units ->
            combine(
                cityDao.observeCities(),
                weatherCacheDao.observeCaches(units.name),
            ) { cities, caches ->
                val cacheByCity = caches.associateBy { it.cityId }
                cities.map { city ->
                    CityWeather(
                        city = city.toDomain(),
                        forecast = cacheByCity[city.id]?.toForecast(units),
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCityWithWeather(cityId: Long): Flow<CityWeather?> {
        return unitSystem.flatMapLatest { units ->
            combine(
                cityDao.observeCity(cityId),
                weatherCacheDao.observeCache(cityId, units.name),
            ) { city, cache ->
                city?.let {
                    CityWeather(
                        city = it.toDomain(),
                        forecast = cache?.toForecast(units),
                    )
                }
            }
        }
    }

    override suspend fun searchCities(query: String): List<CityCandidate> = withContext(ioDispatcher) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) throw WeatherAppException.EmptyInput
        if (apiNinjasKey.isBlank()) throw WeatherAppException.MissingApiKey

        runCatching {
            fetchCityCandidates(geoApiService, cleanQuery)
        }.recoverCatching { throwable ->
            if (throwable is SSLException) {
                fetchCityCandidates(geoFallbackApiService, cleanQuery)
            } else {
                throw throwable
            }
        }.getOrElse { throwable ->
            throw throwable.toWeatherException()
        }.also { candidates ->
            if (candidates.isEmpty()) throw WeatherAppException.CityNotFound
        }
    }

    override suspend fun addCity(candidate: CityCandidate): Long = withContext(ioDispatcher) {
        val duplicate = cityDao.findDuplicate(
            name = candidate.name,
            country = candidate.country,
            latitude = candidate.latitude,
            longitude = candidate.longitude,
        )
        if (duplicate != null) throw WeatherAppException.DuplicateCity

        val cityId = cityDao.insert(
            CityEntity(
                name = candidate.name,
                country = candidate.country,
                region = candidate.region,
                latitude = candidate.latitude,
                longitude = candidate.longitude,
                addedAtMillis = System.currentTimeMillis(),
            ),
        )
        runCatching { refreshCity(cityId) }
        cityId
    }

    override suspend fun deleteCity(cityId: Long) = withContext(ioDispatcher) {
        val city = cityDao.getCity(cityId) ?: return@withContext
        weatherCacheDao.deleteForCity(cityId)
        cityDao.delete(city)
    }

    override suspend fun refreshCity(cityId: Long) = withContext(ioDispatcher) {
        val city = cityDao.getCity(cityId) ?: throw WeatherAppException.CityNotFound
        val units = currentUnitSystem()

        val response = runCatching {
            fetchForecast(
                apiService = weatherApiService,
                latitude = city.latitude,
                longitude = city.longitude,
                units = units,
            )
        }.recoverCatching { throwable ->
            if (throwable is SSLException) {
                fetchForecast(
                    apiService = weatherFallbackApiService,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    units = units,
                )
            } else {
                throw throwable
            }
        }.getOrElse { throwable ->
            throw throwable.toWeatherException()
        }

        val updatedAt = System.currentTimeMillis()
        response.toDomain(
            cityId = cityId,
            unitSystem = units,
            updatedAtMillis = updatedAt,
        ) ?: throw WeatherAppException.EmptyWeather

        weatherCacheDao.upsert(
            WeatherCacheEntity(
                cityId = cityId,
                unitSystem = units.name,
                payloadJson = gson.toJson(response),
                updatedAtMillis = updatedAt,
            ),
        )
    }

    override suspend fun refreshAll(): Unit = withContext(ioDispatcher) {
        var firstError: WeatherAppException? = null
        cityDao.getCities().forEach { city ->
            runCatching { refreshCity(city.id) }
                .onFailure { throwable ->
                    if (firstError == null) {
                        firstError = throwable as? WeatherAppException ?: WeatherAppException.Unknown(throwable)
                    }
                }
        }
        firstError?.let { throw it }
        Unit
    }

    override suspend fun setUnitSystem(unitSystem: UnitSystem) {
        userPreferences.setUnitSystem(unitSystem)
    }

    override suspend fun setLastSelectedCity(cityId: Long) {
        userPreferences.setLastSelectedCity(cityId)
    }

    private suspend fun currentUnitSystem(): UnitSystem {
        return userPreferences.unitSystem.first()
    }

    private suspend fun fetchCityCandidates(
        apiService: GeoApiService,
        query: String,
    ): List<CityCandidate> {
        return apiService.searchCities(apiKey = apiNinjasKey, name = query)
            .mapNotNull { it.toDomainOrNull() }
            .distinctBy { candidate ->
                "${candidate.name.lowercase()}|${candidate.country.lowercase()}|${candidate.latitude}|${candidate.longitude}"
            }
    }

    private suspend fun fetchForecast(
        apiService: WeatherApiService,
        latitude: Double,
        longitude: Double,
        units: UnitSystem,
    ): WeatherResponseDto {
        return apiService.getForecast(
            latitude = latitude,
            longitude = longitude,
            temperatureUnit = units.apiTemperatureUnit,
            windSpeedUnit = units.apiWindSpeedUnit,
        )
    }

    private fun WeatherCacheEntity.toForecast(unitSystem: UnitSystem): WeatherForecast? {
        return runCatching {
            gson.fromJson(payloadJson, WeatherResponseDto::class.java)
                .toDomain(
                    cityId = cityId,
                    unitSystem = unitSystem,
                    updatedAtMillis = updatedAtMillis,
                )
        }.getOrNull()
    }

    private fun Throwable.toWeatherException(): WeatherAppException {
        return when (this) {
            is WeatherAppException -> this
            is UnknownHostException -> WeatherAppException.DnsFailure
            is SocketTimeoutException -> WeatherAppException.Timeout
            is SSLException -> WeatherAppException.SecureConnection
            is IOException -> WeatherAppException.Network(this)
            is HttpException -> {
                if (code() == 400) {
                    WeatherAppException.BadCityRequest
                } else {
                    WeatherAppException.Api(code())
                }
            }
            else -> WeatherAppException.Unknown(this)
        }
    }
}
