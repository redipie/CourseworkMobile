package com.example.courseworkmobile.domain.repository

sealed class WeatherAppException(message: String? = null, cause: Throwable? = null) : Exception(message, cause) {
    data object MissingApiKey : WeatherAppException()
    data object EmptyInput : WeatherAppException()
    data object CityNotFound : WeatherAppException()
    data object DuplicateCity : WeatherAppException()
    data object EmptyWeather : WeatherAppException()
    data object BadCityRequest : WeatherAppException()
    data object DnsFailure : WeatherAppException()
    data object Timeout : WeatherAppException()
    data object SecureConnection : WeatherAppException()
    data class Network(val original: Throwable) : WeatherAppException(cause = original)
    data class Api(val code: Int) : WeatherAppException()
    data class Unknown(val original: Throwable) : WeatherAppException(cause = original)
}
