package com.example.courseworkmobile.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.courseworkmobile.R
import com.example.courseworkmobile.domain.model.UnitSystem
import com.example.courseworkmobile.domain.model.WeatherForecast
import com.example.courseworkmobile.ui.components.DailyForecastRow
import com.example.courseworkmobile.ui.components.EmptyState
import com.example.courseworkmobile.ui.components.HourlyForecastCard
import com.example.courseworkmobile.ui.components.WeatherMetric
import com.example.courseworkmobile.util.formatDateTime
import com.example.courseworkmobile.util.formatMillimeters
import com.example.courseworkmobile.util.formatTemperature
import com.example.courseworkmobile.util.formatWind
import com.example.courseworkmobile.util.weatherDescriptionRes

@Composable
fun WeatherDetailsRoute(
    viewModel: WeatherDetailsViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is WeatherDetailsEvent.Message -> {
                    snackbarHostState.showSnackbar(event.text.asString(context))
                }

                WeatherDetailsEvent.NavigateBack -> onBack()
            }
        }
    }

    WeatherDetailsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRefresh = { viewModel.refresh() },
        onDelete = viewModel::deleteCity,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherDetailsScreen(
    uiState: WeatherDetailsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDelete: () -> Unit,
) {
    val cityWeather = uiState.cityWeather

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = cityWeather?.city?.name ?: stringResource(R.string.current_weather),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.back))
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !uiState.isLoading) {
                        Text(stringResource(R.string.refresh))
                    }
                    TextButton(onClick = onDelete, enabled = cityWeather != null) {
                        Text(stringResource(R.string.delete))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when {
                cityWeather == null -> EmptyState(
                    title = stringResource(R.string.error_city_not_found),
                    body = stringResource(R.string.empty_city_list_body),
                )

                cityWeather.forecast == null -> EmptyState(
                    title = cityWeather.city.name,
                    body = stringResource(R.string.no_forecast),
                )

                else -> WeatherDetailsContent(
                    forecast = cityWeather.forecast,
                    unitSystem = uiState.unitSystem,
                )
            }
        }
    }
}

@Composable
private fun WeatherDetailsContent(
    forecast: WeatherForecast,
    unitSystem: UnitSystem,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.current_weather),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = forecast.current.temperature.formatTemperature(unitSystem),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(weatherDescriptionRes(forecast.current.weatherCode)),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.updated_at, forecast.updatedAtMillis.formatDateTime()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.timezone, forecast.timezone),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WeatherMetric(
                        label = stringResource(R.string.humidity_label),
                        value = forecast.current.humidity?.let { "$it%" } ?: "-",
                        modifier = Modifier.weight(1f),
                    )
                    WeatherMetric(
                        label = stringResource(R.string.wind_label),
                        value = forecast.current.windSpeed.formatWind(unitSystem),
                        modifier = Modifier.weight(1f),
                    )
                }
                WeatherMetric(
                    label = stringResource(R.string.precipitation_label),
                    value = forecast.current.precipitation.formatMillimeters(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            Text(
                text = stringResource(R.string.daily_forecast),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        items(forecast.daily, key = { it.date }) { daily ->
            DailyForecastRow(
                forecast = daily,
                unitSystem = unitSystem,
            )
        }

        item {
            Text(
                text = stringResource(R.string.hourly_forecast),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(forecast.hourly, key = { it.time }) { hourly ->
                    HourlyForecastCard(
                        forecast = hourly,
                        unitSystem = unitSystem,
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}
