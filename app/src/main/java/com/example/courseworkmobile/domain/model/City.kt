package com.example.courseworkmobile.domain.model

data class City(
    val id: Long,
    val name: String,
    val country: String,
    val region: String?,
    val latitude: Double,
    val longitude: Double,
)
