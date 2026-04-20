package com.example.courseworkmobile.ui.cities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.courseworkmobile.R
import com.example.courseworkmobile.domain.model.CityCandidate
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CitiesUiState(
    val query: String = "",
    val cities: List<CityWeather> = emptyList(),
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val searchResults: List<CityCandidate> = emptyList(),
    val isSearching: Boolean = false,
    val isAdding: Boolean = false,
    val isRefreshing: Boolean = false,
)

private data class CitiesOperationState(
    val query: String = "",
    val searchResults: List<CityCandidate> = emptyList(),
    val isSearching: Boolean = false,
    val isAdding: Boolean = false,
    val isRefreshing: Boolean = false,
)

class CitiesViewModel(
    private val repository: WeatherRepository,
) : ViewModel() {
    private val operationState = MutableStateFlow(CitiesOperationState())
    private val _messages = MutableSharedFlow<UiText>()

    val messages: SharedFlow<UiText> = _messages

    val uiState = combine(
        repository.observeCitiesWithWeather(),
        repository.unitSystem,
        operationState,
    ) { cities, units, operations ->
        CitiesUiState(
            query = operations.query,
            cities = cities,
            unitSystem = units,
            searchResults = operations.searchResults,
            isSearching = operations.isSearching,
            isAdding = operations.isAdding,
            isRefreshing = operations.isRefreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CitiesUiState(),
    )

    init {
        viewModelScope.launch {
            repository.observeCitiesWithWeather().first { it.isNotEmpty() }
            refreshAll(silent = true)
        }
    }

    fun updateQuery(query: String) {
        operationState.update { it.copy(query = query) }
    }

    fun searchCities() {
        viewModelScope.launch {
            val query = operationState.value.query
            operationState.update { it.copy(isSearching = true, searchResults = emptyList()) }

            runCatching { repository.searchCities(query) }
                .onSuccess { candidates ->
                    operationState.update {
                        it.copy(
                            searchResults = candidates,
                            isSearching = false,
                        )
                    }
                }
                .onFailure { throwable ->
                    operationState.update { it.copy(isSearching = false) }
                    _messages.emit(throwable.toUiText())
                }
        }
    }

    fun dismissSearchResults() {
        operationState.update { it.copy(searchResults = emptyList()) }
    }

    fun addCity(candidate: CityCandidate) {
        viewModelScope.launch {
            operationState.update { it.copy(isAdding = true) }
            runCatching { repository.addCity(candidate) }
                .onSuccess {
                    operationState.update {
                        it.copy(
                            query = "",
                            searchResults = emptyList(),
                            isAdding = false,
                        )
                    }
                    _messages.emit(UiText.Resource(R.string.city_added))
                }
                .onFailure { throwable ->
                    operationState.update { it.copy(isAdding = false) }
                    _messages.emit(throwable.toUiText())
                }
        }
    }

    fun deleteCity(cityId: Long) {
        viewModelScope.launch {
            runCatching { repository.deleteCity(cityId) }
                .onSuccess {
                    _messages.emit(UiText.Resource(R.string.city_deleted))
                }
                .onFailure { throwable ->
                    _messages.emit(throwable.toUiText())
                }
        }
    }

    fun selectCity(cityId: Long) {
        viewModelScope.launch {
            repository.setLastSelectedCity(cityId)
        }
    }

    fun refreshAll(silent: Boolean = false) {
        viewModelScope.launch {
            operationState.update { it.copy(isRefreshing = true) }
            runCatching { repository.refreshAll() }
                .onSuccess {
                    if (!silent) {
                        _messages.emit(UiText.Resource(R.string.forecast_refreshed))
                    }
                }
                .onFailure { throwable ->
                    if (!silent) {
                        _messages.emit(throwable.toUiText())
                    }
                }
            operationState.update { it.copy(isRefreshing = false) }
        }
    }

    companion object {
        fun factory(repository: WeatherRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CitiesViewModel(repository) as T
                }
            }
        }
    }
}
