package com.example.courseworkmobile.util

import com.example.courseworkmobile.domain.model.UnitSystem
import java.text.DateFormat
import java.util.Date
import java.util.Locale

fun Double?.formatTemperature(unitSystem: UnitSystem): String {
    return if (this == null) {
        "-"
    } else {
        String.format(Locale.getDefault(), "%.0f\u00B0%s", this, unitSystem.temperatureSuffix)
    }
}

fun Double?.formatWind(unitSystem: UnitSystem): String {
    return if (this == null) {
        "-"
    } else {
        String.format(Locale.getDefault(), "%.1f %s", this, unitSystem.windSpeedSuffix)
    }
}

fun Double?.formatMillimeters(): String {
    return if (this == null) {
        "-"
    } else {
        String.format(Locale.getDefault(), "%.1f mm", this)
    }
}

fun Long.formatDateTime(): String {
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(this))
}

fun String.shortHour(): String {
    return substringAfter('T', this).take(5).ifBlank { this }
}
