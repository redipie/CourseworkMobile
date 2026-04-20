package com.example.courseworkmobile.ui.cities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.courseworkmobile.R
import com.example.courseworkmobile.domain.model.CityCandidate
import com.example.courseworkmobile.ui.components.CityWeatherCard
import com.example.courseworkmobile.ui.components.EmptyState
import com.example.courseworkmobile.ui.components.PrimaryAction

@Composable
fun CitiesRoute(
    viewModel: CitiesViewModel,
    onOpenDetails: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message.asString(context))
        }
    }

    CitiesScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onQueryChange = viewModel::updateQuery,
        onSearch = viewModel::searchCities,
        onDismissSearchResults = viewModel::dismissSearchResults,
        onAddCity = viewModel::addCity,
        onDeleteCity = viewModel::deleteCity,
        onRefresh = { viewModel.refreshAll() },
        onOpenDetails = { cityId ->
            viewModel.selectCity(cityId)
            onOpenDetails(cityId)
        },
        onOpenSettings = onOpenSettings,
        onOpenAbout = onOpenAbout,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CitiesScreen(
    uiState: CitiesUiState,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onDismissSearchResults: () -> Unit,
    onAddCity: (CityCandidate) -> Unit,
    onDeleteCity: (Long) -> Unit,
    onRefresh: () -> Unit,
    onOpenDetails: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.cities_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    TextButton(onClick = onOpenAbout) {
                        Text(stringResource(R.string.about_short))
                    }
                    TextButton(onClick = onOpenSettings) {
                        Text(stringResource(R.string.settings_short))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.searchResults.isNotEmpty()) {
                CityCandidatesDialog(
                    candidates = uiState.searchResults,
                    isAdding = uiState.isAdding,
                    onAddCity = onAddCity,
                    onDismiss = onDismissSearchResults,
                )
            }

            val wide = maxWidth >= 720.dp
            if (wide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    SearchPanel(
                        uiState = uiState,
                        onQueryChange = onQueryChange,
                        onSearch = onSearch,
                        onRefresh = onRefresh,
                        modifier = Modifier.width(320.dp),
                    )
                    CitiesList(
                        uiState = uiState,
                        onOpenDetails = onOpenDetails,
                        onDeleteCity = onDeleteCity,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        SearchPanel(
                            uiState = uiState,
                            onQueryChange = onQueryChange,
                            onSearch = onSearch,
                            onRefresh = onRefresh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        )
                    }

                    if (uiState.cities.isEmpty()) {
                        item {
                            EmptyState(
                                title = stringResource(R.string.empty_city_list_title),
                                body = stringResource(R.string.empty_city_list_body),
                            )
                        }
                    } else {
                        items(uiState.cities, key = { it.city.id }) { cityWeather ->
                            CityWeatherCard(
                                cityWeather = cityWeather,
                                unitSystem = uiState.unitSystem,
                                onOpen = { onOpenDetails(cityWeather.city.id) },
                                onDelete = { onDeleteCity(cityWeather.city.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CitiesList(
    uiState: CitiesUiState,
    onOpenDetails: (Long) -> Unit,
    onDeleteCity: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.cities.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.empty_city_list_title),
            body = stringResource(R.string.empty_city_list_body),
            modifier = modifier,
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(uiState.cities, key = { it.city.id }) { cityWeather ->
                CityWeatherCard(
                    cityWeather = cityWeather,
                    unitSystem = uiState.unitSystem,
                    onOpen = { onOpenDetails(cityWeather.city.id) },
                    onDelete = { onDeleteCity(cityWeather.city.id) },
                )
            }
        }
    }
}

@Composable
private fun SearchPanel(
    uiState: CitiesUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.city_input_label)) },
            placeholder = { Text(stringResource(R.string.city_input_placeholder)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PrimaryAction(
                text = stringResource(R.string.search),
                enabled = !uiState.isSearching && !uiState.isAdding,
                onClick = onSearch,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onRefresh,
                enabled = !uiState.isRefreshing,
            ) {
                Text(stringResource(R.string.refresh))
            }
        }
        if (uiState.isSearching || uiState.isRefreshing || uiState.isAdding) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CityCandidatesDialog(
    candidates: List<CityCandidate>,
    isAdding: Boolean,
    onAddCity: (CityCandidate) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.choose_city)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.choose_city_hint),
                    style = MaterialTheme.typography.bodyMedium,
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(candidates) { candidate ->
                        CandidateRow(
                            candidate = candidate,
                            enabled = !isAdding,
                            onClick = { onAddCity(candidate) },
                        )
                    }
                }
                if (isAdding) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun CandidateRow(
    candidate: CityCandidate,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = candidate.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = candidate.region?.let { "${candidate.country}, $it" } ?: candidate.country,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
