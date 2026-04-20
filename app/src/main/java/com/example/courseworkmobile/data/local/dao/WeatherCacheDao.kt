package com.example.courseworkmobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.courseworkmobile.data.local.entity.WeatherCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE unitSystem = :unitSystem")
    fun observeCaches(unitSystem: String): Flow<List<WeatherCacheEntity>>

    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId AND unitSystem = :unitSystem LIMIT 1")
    fun observeCache(cityId: Long, unitSystem: String): Flow<WeatherCacheEntity?>

    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId AND unitSystem = :unitSystem LIMIT 1")
    suspend fun getCache(cityId: Long, unitSystem: String): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cache: WeatherCacheEntity)

    @Query("DELETE FROM weather_cache WHERE cityId = :cityId")
    suspend fun deleteForCity(cityId: Long)
}
