package com.example.courseworkmobile.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.courseworkmobile.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY name COLLATE NOCASE")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities ORDER BY name COLLATE NOCASE")
    suspend fun getCities(): List<CityEntity>

    @Query("SELECT * FROM cities WHERE id = :cityId LIMIT 1")
    suspend fun getCity(cityId: Long): CityEntity?

    @Query("SELECT * FROM cities WHERE id = :cityId LIMIT 1")
    fun observeCity(cityId: Long): Flow<CityEntity?>

    @Query(
        """
        SELECT * FROM cities
        WHERE lower(name) = lower(:name)
            AND lower(country) = lower(:country)
            AND abs(latitude - :latitude) < 0.001
            AND abs(longitude - :longitude) < 0.001
        LIMIT 1
        """,
    )
    suspend fun findDuplicate(name: String, country: String, latitude: Double, longitude: Double): CityEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(city: CityEntity): Long

    @Delete
    suspend fun delete(city: CityEntity)
}
