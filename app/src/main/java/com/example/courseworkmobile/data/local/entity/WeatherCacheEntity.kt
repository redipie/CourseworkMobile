package com.example.courseworkmobile.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "weather_cache",
    primaryKeys = ["cityId", "unitSystem"],
    foreignKeys = [
        ForeignKey(
            entity = CityEntity::class,
            parentColumns = ["id"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("cityId")],
)
data class WeatherCacheEntity(
    val cityId: Long,
    val unitSystem: String,
    val payloadJson: String,
    val updatedAtMillis: Long,
)
