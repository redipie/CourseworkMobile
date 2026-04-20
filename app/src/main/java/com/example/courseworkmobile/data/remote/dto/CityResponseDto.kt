package com.example.courseworkmobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CityResponseDto(
    @SerializedName("name")
    val name: String?,
    @SerializedName("latitude")
    val latitude: Double?,
    @SerializedName("longitude")
    val longitude: Double?,
    @SerializedName("country")
    val country: String?,
    @SerializedName("region")
    val region: String?,
)
