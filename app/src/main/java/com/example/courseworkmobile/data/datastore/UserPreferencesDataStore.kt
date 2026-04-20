package com.example.courseworkmobile.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.courseworkmobile.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.weatherDataStore by preferencesDataStore(name = "weather_preferences")

class UserPreferencesDataStore(
    private val context: Context,
) {
    val unitSystem: Flow<UnitSystem> = context.weatherDataStore.data.map { preferences ->
        runCatching {
            UnitSystem.valueOf(preferences[UNIT_SYSTEM] ?: UnitSystem.METRIC.name)
        }.getOrDefault(UnitSystem.METRIC)
    }

    val lastSelectedCityId: Flow<Long?> = context.weatherDataStore.data.map { preferences ->
        preferences[LAST_SELECTED_CITY_ID]
    }

    suspend fun setUnitSystem(unitSystem: UnitSystem) {
        context.weatherDataStore.edit { preferences ->
            preferences[UNIT_SYSTEM] = unitSystem.name
        }
    }

    suspend fun setLastSelectedCity(cityId: Long) {
        context.weatherDataStore.edit { preferences ->
            preferences[LAST_SELECTED_CITY_ID] = cityId
        }
    }

    private companion object {
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val LAST_SELECTED_CITY_ID = longPreferencesKey("last_selected_city_id")
    }
}
