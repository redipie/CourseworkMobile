package com.example.courseworkmobile.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.courseworkmobile.data.local.dao.CityDao
import com.example.courseworkmobile.data.local.dao.WeatherCacheDao
import com.example.courseworkmobile.data.local.entity.CityEntity
import com.example.courseworkmobile.data.local.entity.WeatherCacheEntity

@Database(
    entities = [
        CityEntity::class,
        WeatherCacheEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
    abstract fun weatherCacheDao(): WeatherCacheDao
}
