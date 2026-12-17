package com.example.anotherweather

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anotherweather.ui.theme.glassCardBorder
import com.example.anotherweather.ui.theme.glassCardColors
import com.example.anotherweather.ui.theme.weatherGlassBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    favorites: List<SavedCity>,
    favoriteWeather: Map<String, WeatherData>,
    currentLocationWeather: WeatherData?,
    selectedWeather: WeatherData?,
    selectedCity: SavedCity?,
    currentLocationCity: SavedCity?,
    locationLoading: Boolean,
    settings: AppSettings,
    onSearch: (String) -> Unit,
    onSelectFavorite: (SavedCity) -> Unit,
    onRemoveFavorite: (SavedCity) -> Unit,
    onToggleFavorite: (SavedCity) -> Unit,
    onLoadCurrentLocation: () -> Unit,
    onSelectCurrentLocation: () -> Unit,
    onBack: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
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
        if (permissions.values.any { it }) onLoadCurrentLocation()
    }

    fun openCurrentLocation() {
        if (currentLocationWeather != null) {
            onSelectCurrentLocation()
        } else if (hasLocationPermission) {
            onLoadCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    fun submit() {
        if (query.isNotBlank()) onSearch(query.trim())
    }

    val selectedCityName = selectedWeather?.current?.city
    val selectedCityIsFavorite = favorites.any { cityNamesMatch(it.name, selectedCityName) }
    val selectedCityIsCurrentLocation =
        cityNamesMatch(currentLocationWeather?.current?.city, selectedCityName)
    val showSelectedCityCard =
        selectedWeather != null &&
            !selectedCityIsFavorite &&
            !selectedCityIsCurrentLocation

    Box(
        modifier = Modifier
            .fillMaxSize()
            .weatherGlassBackground()
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Text(stringResource(R.string.search_title))
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        placeholder = { Text(stringResource(R.string.search_hint)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            cursorColor = MaterialTheme.colorScheme.onBackground
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submit() }),
                        trailingIcon = {
                            IconButton(onClick = { submit() }) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = stringResource(R.string.search),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    )
                }

                item {
                    LocationsSectionHeader(
                        icon = Icons.Default.LocationOn,
                        title = stringResource(R.string.current_location)
                    )
                }

                item {
                    LocationWeatherCard(
                        title = currentLocationWeather?.current?.city
                            ?: stringResource(R.string.current_location),
                        weather = currentLocationWeather,
                        settings = settings,
                        isLoading = locationLoading,
                        isSelected = selectedCityIsCurrentLocation,
                        isFavorite = favorites.any {
                            cityNamesMatch(it.name, currentLocationCity?.name)
                        },
                        onFavoriteClick = currentLocationCity?.let { city ->
                            { onToggleFavorite(city) }
                        },
                        onClick = ::openCurrentLocation
                    )
                }

                if (showSelectedCityCard) {
                    item {
                        LocationsSectionHeader(
                            icon = Icons.Default.CheckCircle,
                            title = stringResource(R.string.selected_city)
                        )
                    }

                    item {
                        WeatherCityCard(
                            title = selectedCityName.orEmpty(),
                            weather = selectedWeather,
                            settings = settings,
                            onClick = null,
                            isSelected = true,
                            isFavorite = false,
                            onFavoriteClick = selectedCity?.let { city ->
                                { onToggleFavorite(city) }
                            }
                        )
                    }
                }

                if (favorites.isNotEmpty()) {
                    item {
                        LocationsSectionHeader(
                            icon = Icons.Default.Star,
                            title = stringResource(R.string.saved_cities)
                        )
                    }

                    items(
                        items = favorites,
                        key = { "${it.latitude},${it.longitude}" }
                    ) { city ->
                        FavoriteCityCard(
                            city = city,
                            weather = favoriteWeather[savedCityKey(city)],
                            settings = settings,
                            isSelected = cityNamesMatch(city.name, selectedCityName),
                            isFavorite = true,
                            onClick = { onSelectFavorite(city) },
                            onFavoriteClick = { onRemoveFavorite(city) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationsSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun LocationWeatherCard(
    title: String,
    weather: WeatherData?,
    settings: AppSettings,
    isLoading: Boolean,
    isSelected: Boolean,
    isFavorite: Boolean,
    onFavoriteClick: (() -> Unit)?,
    onClick: () -> Unit
) {
    WeatherCityCard(
        title = title,
        weather = weather,
        settings = settings,
        isLoading = isLoading,
        isSelected = isSelected,
        isFavorite = isFavorite,
        onFavoriteClick = onFavoriteClick,
        onClick = onClick
    )
}

@Composable
private fun FavoriteCityCard(
    city: SavedCity,
    weather: WeatherData?,
    settings: AppSettings,
    isSelected: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WeatherCityCard(
        title = city.name,
        weather = weather,
        settings = settings,
        isSelected = isSelected,
        isFavorite = isFavorite,
        onFavoriteClick = onFavoriteClick,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun WeatherCityCard(
    title: String,
    weather: WeatherData?,
    settings: AppSettings,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    isSelected: Boolean = false,
    isFavorite: Boolean = false,
    onFavoriteClick: (() -> Unit)? = null
) {
    val locale = LocalConfiguration.current.locales[0]
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick)),
        shape = RoundedCornerShape(18.dp),
        colors = glassCardColors(),
        border = glassCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (weather != null) {
                WeatherIcon(
                    code = weather.current.weatherCode,
                    size = 30.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                style = MaterialTheme.typography.bodyLarge
            )

            if (isSelected) {
                Text(
                    text = stringResource(R.string.selected_city_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = weather?.current?.let {
                            formatTemperature(it.temperature, settings, locale)
                        } ?: "—",
                        style = MaterialTheme.typography.titleMedium
                    )
                    weather?.daily?.firstOrNull()?.let { today ->
                        Text(
                            text = stringResource(
                                R.string.high_low_temp,
                                formatTemperature(today.maximumTemperature, settings, locale),
                                formatTemperature(today.minimumTemperature, settings, locale)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            if (onFavoriteClick != null) {
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.remove_favorite else R.string.add_favorite
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}


