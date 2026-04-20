package com.example.courseworkmobile.util

import android.content.Context
import androidx.annotation.StringRes
import com.example.courseworkmobile.R
import com.example.courseworkmobile.domain.repository.WeatherAppException

sealed interface UiText {
    fun asString(context: Context): String

    data class Resource(
        @param:StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText {
        override fun asString(context: Context): String {
            return context.getString(id, *args.toTypedArray())
        }
    }
}

fun WeatherAppException.toUiText(): UiText {
    return when (this) {
        WeatherAppException.EmptyInput -> UiText.Resource(R.string.error_empty_input)
        WeatherAppException.MissingApiKey -> UiText.Resource(R.string.error_missing_api_key)
        WeatherAppException.CityNotFound -> UiText.Resource(R.string.error_city_not_found)
        WeatherAppException.DuplicateCity -> UiText.Resource(R.string.error_duplicate_city)
        WeatherAppException.EmptyWeather -> UiText.Resource(R.string.error_empty_weather)
        WeatherAppException.BadCityRequest -> UiText.Resource(R.string.error_bad_city_request)
        WeatherAppException.DnsFailure -> UiText.Resource(R.string.error_dns)
        WeatherAppException.Timeout -> UiText.Resource(R.string.error_timeout)
        WeatherAppException.SecureConnection -> UiText.Resource(R.string.error_ssl)
        is WeatherAppException.Network -> UiText.Resource(R.string.error_network)
        is WeatherAppException.Api -> UiText.Resource(R.string.error_api, listOf(code))
        is WeatherAppException.Unknown -> UiText.Resource(R.string.error_unknown)
    }
}

fun Throwable.toUiText(): UiText {
    return (this as? WeatherAppException)?.toUiText()
        ?: UiText.Resource(R.string.error_unknown)
}
