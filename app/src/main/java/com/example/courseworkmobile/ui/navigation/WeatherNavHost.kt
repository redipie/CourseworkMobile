package com.example.courseworkmobile.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.courseworkmobile.domain.repository.WeatherRepository
import com.example.courseworkmobile.ui.cities.CitiesRoute
import com.example.courseworkmobile.ui.cities.CitiesViewModel
import com.example.courseworkmobile.ui.details.WeatherDetailsRoute
import com.example.courseworkmobile.ui.details.WeatherDetailsViewModel
import com.example.courseworkmobile.ui.settings.AboutScreen
import com.example.courseworkmobile.ui.settings.SettingsRoute
import com.example.courseworkmobile.ui.settings.SettingsViewModel

@Composable
fun WeatherNavHost(
    repository: WeatherRepository,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = WeatherDestination.Cities.route,
    ) {
        composable(WeatherDestination.Cities.route) {
            val viewModel: CitiesViewModel = viewModel(
                factory = CitiesViewModel.factory(repository),
            )
            CitiesRoute(
                viewModel = viewModel,
                onOpenDetails = { cityId ->
                    navController.navigate(WeatherDestination.Details.createRoute(cityId))
                },
                onOpenSettings = {
                    navController.navigate(WeatherDestination.Settings.route)
                },
                onOpenAbout = {
                    navController.navigate(WeatherDestination.About.route)
                },
            )
        }

        composable(
            route = WeatherDestination.Details.route,
            arguments = listOf(navArgument(WeatherDestination.Details.ARG_CITY_ID) {
                type = NavType.LongType
            }),
        ) { backStackEntry ->
            val cityId = backStackEntry.arguments?.getLong(WeatherDestination.Details.ARG_CITY_ID) ?: 0L
            val viewModel: WeatherDetailsViewModel = viewModel(
                key = "details-$cityId",
                factory = WeatherDetailsViewModel.factory(repository, cityId),
            )
            WeatherDetailsRoute(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(WeatherDestination.Settings.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.factory(repository),
            )
            SettingsRoute(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(WeatherDestination.About.route) {
            AboutScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}

sealed class WeatherDestination(val route: String) {
    data object Cities : WeatherDestination("cities")
    data object Settings : WeatherDestination("settings")
    data object About : WeatherDestination("about")

    data object Details : WeatherDestination("details/{cityId}") {
        const val ARG_CITY_ID = "cityId"

        fun createRoute(cityId: Long): String = "details/$cityId"
    }
}
