package com.example.courseworkmobile.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.courseworkmobile.domain.model.UnitSystem
import com.example.courseworkmobile.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: WeatherRepository,
) : ViewModel() {
    val unitSystem = repository.unitSystem.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UnitSystem.METRIC,
    )

    fun setUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch {
            runCatching {
                repository.setUnitSystem(unitSystem)
                repository.refreshAll()
            }
        }
    }

    companion object {
        fun factory(repository: WeatherRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repository) as T
                }
            }
        }
    }
}
