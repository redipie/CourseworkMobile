package com.example.courseworkmobile.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.courseworkmobile.domain.model.City

@Entity(
    tableName = "cities",
    indices = [
        Index(value = ["name", "country", "latitude", "longitude"], unique = true),
    ],
)
data class CityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val country: String,
    val region: String?,
    val latitude: Double,
    val longitude: Double,
    val addedAtMillis: Long,
)

fun CityEntity.toDomain(): City = City(
    id = id,
    name = name,
    country = country,
    region = region,
    latitude = latitude,
    longitude = longitude,
)
