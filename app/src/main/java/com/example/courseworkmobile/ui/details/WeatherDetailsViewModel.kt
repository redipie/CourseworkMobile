package com.example.courseworkmobile.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.courseworkmobile.R
import com.example.courseworkmobile.domain.model.CityWeather
import com.example.courseworkmobile.domain.model.UnitSystem
import com.example.courseworkmobile.domain.repository.WeatherRepository
import com.example.courseworkmobile.util.UiText
import com.example.courseworkmobile.util.toUiText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherDetailsUiState(
    val cityWeather: CityWeather? = null,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val isLoading: Boolean = false,
)

sealed interface WeatherDetailsEvent {
    data class Message(val text: UiText) : WeatherDetailsEvent
    data object NavigateBack : WeatherDetailsEvent
}

class WeatherDetailsViewModel(
    private val repository: WeatherRepository,
    private val cityId: Long,
) : ViewModel() {
    private val isLoading = MutableStateFlow(false)
    private val _events = MutableSharedFlow<WeatherDetailsEvent>()

    val events: SharedFlow<WeatherDetailsEvent> = _events

    val uiState = combine(
        repository.observeCityWithWeather(cityId),
        repository.unitSystem,
        isLoading,
    ) { cityWeather, units, loading ->
        WeatherDetailsUiState(
            cityWeather = cityWeather,
            unitSystem = units,
            isLoading = loading,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeatherDetailsUiState(),
    )

    init {
        viewModelScope.launch {
            repository.setLastSelectedCity(cityId)
        }
        refresh(silent = true)
    }

    fun refresh(silent: Boolean = false) {
        viewModelScope.launch {
            isLoading.update { true }
            runCatching { repository.refreshCity(cityId) }
                .onSuccess {
                    if (!silent) {
                        _events.emit(WeatherDetailsEvent.Message(UiText.Resource(R.string.forecast_refreshed)))
                    }
                }
                .onFailure { throwable ->
                    if (!silent) {
                        _events.emit(WeatherDetailsEvent.Message(throwable.toUiText()))
                    }
                }
            isLoading.update { false }
        }
    }

    fun deleteCity() {
        viewModelScope.launch {
            runCatching { repository.deleteCity(cityId) }
                .onSuccess {
                    _events.emit(WeatherDetailsEvent.Message(UiText.Resource(R.string.city_deleted)))
                    _events.emit(WeatherDetailsEvent.NavigateBack)
                }
                .onFailure { throwable ->
                    _events.emit(WeatherDetailsEvent.Message(throwable.toUiText()))
                }
        }
    }

    companion object {
        fun factory(repository: WeatherRepository, cityId: Long): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WeatherDetailsViewModel(repository, cityId) as T
                }
            }
        }
    }
}
