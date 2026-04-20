package com.example.courseworkmobile.domain.model

enum class UnitSystem(
    val apiTemperatureUnit: String,
    val apiWindSpeedUnit: String,
    val temperatureSuffix: String,
    val windSpeedSuffix: String,
) {
    METRIC(
        apiTemperatureUnit = "celsius",
        apiWindSpeedUnit = "kmh",
        temperatureSuffix = "C",
        windSpeedSuffix = "km/h",
    ),
    IMPERIAL(
        apiTemperatureUnit = "fahrenheit",
        apiWindSpeedUnit = "mph",
        temperatureSuffix = "F",
        windSpeedSuffix = "mph",
    ),
}
