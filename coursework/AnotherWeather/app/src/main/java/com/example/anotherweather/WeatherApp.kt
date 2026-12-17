package com.example.anotherweather

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: WeatherViewModel = viewModel()
    val context = LocalContext.current
    val hasLocationPermission =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { it }) {
            viewModel.fetchLastKnownLocation()
        }
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            viewModel.fetchLastKnownLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    fun navigateTo(route: String) {
        if (navController.currentDestination?.route == route) return
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun returnToWeather() {
        if (navController.currentDestination?.route == "weather") return
        if (!navController.popBackStack("weather", inclusive = false)) {
            navController.navigate("weather") {
                launchSingleTop = true
            }
        }
    }

    fun navigateBack() {
        if (navController.currentDestination?.route == "weather") return
        if (!navController.popBackStack()) {
            returnToWeather()
        }
    }

    NavHost(navController = navController, startDestination = "weather") {
        composable("weather") {
            WeatherScreen(
                weather = viewModel.current,
                hourly = viewModel.hourly,
                daily = viewModel.daily,
                settings = viewModel.settings,
                isLoading = viewModel.isLoading,
                isError = viewModel.isError,
                cityNotFound = viewModel.cityNotFound,
                isFavorite = viewModel.isFavorite,
                onFavoriteClick = viewModel::toggleFavorite,
                onRetry = viewModel::retry,
                onChangeCityClick = { navigateTo("search") },
                onSettingsClick = { navigateTo("settings") }
            )
        }
        composable("settings") {
            SettingsScreen(
                settings = viewModel.settings,
                onSettingsChange = viewModel::updateSettings,
                onBack = ::navigateBack
            )
        }
        composable("search") {
            SearchScreen(
                favorites = viewModel.favorites,
                favoriteWeather = viewModel.favoriteWeather,
                currentLocationWeather = viewModel.locationWeather,
                selectedWeather = viewModel.lastSearchWeather.takeIf { viewModel.current != null },
                selectedCity = viewModel.selectedCityForUi,
                currentLocationCity = viewModel.currentLocationCityForUi,
                locationLoading = viewModel.locationLoading,
                settings = viewModel.settings,
                onSearch = { name ->
                    viewModel.changeCity(name)
                    returnToWeather()
                },
                onSelectFavorite = { city ->
                    viewModel.selectFavoriteCity(city)
                    returnToWeather()
                },
                onRemoveFavorite = viewModel::removeFavorite,
                onToggleFavorite = { city -> viewModel.toggleFavorite(city) },
                onLoadCurrentLocation = {
                    viewModel.fetchLastKnownLocation()
                },
                onSelectCurrentLocation = {
                    viewModel.selectCurrentLocation()
                    returnToWeather()
                },
                onBack = ::navigateBack
            )
        }
    }
}
