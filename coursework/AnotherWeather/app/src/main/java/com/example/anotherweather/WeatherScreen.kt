
package com.example.anotherweather

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anotherweather.ui.theme.glassCardBorder
import com.example.anotherweather.ui.theme.glassCardColors
import com.example.anotherweather.ui.theme.weatherGlassBackground
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    weather: LocalCurrentWeather?,
    hourly: List<LocalHourlyItem>,
    daily: List<LocalForecastItem>,
    settings: AppSettings,
    isLoading: Boolean,
    isError: Boolean,
    cityNotFound: Boolean,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onRetry: () -> Unit,
    onChangeCityClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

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
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        IconButton(onClick = onSettingsClick) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(R.string.settings),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    title = {
                        Text(weather?.city ?: stringResource(R.string.app_name))
                    },
                    actions = {
                        if (weather != null) {
                            IconButton(onClick = onFavoriteClick) {
                                Icon(
                                    imageVector = if (isFavorite) {
                                        Icons.Filled.Star
                                    } else {
                                        Icons.Outlined.StarBorder
                                    },
                                    contentDescription = stringResource(
                                        if (isFavorite) R.string.remove_favorite
                                        else R.string.add_favorite
                                    ),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        IconButton(
                            onClick = onRetry,
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.refresh_weather),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(onClick = onChangeCityClick) {
                            Icon(
                                imageVector = Icons.Default.EditLocationAlt,
                                contentDescription = stringResource(R.string.change_city),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (weather == null) {
                    item {
                        WeatherStatusCard(
                            message = when {
                                cityNotFound -> stringResource(R.string.city_not_found)
                                isError -> stringResource(R.string.weather_load_error)
                                else -> stringResource(R.string.weather_loading)
                            },
                            isLoading = isLoading,
                            actionLabel = when {
                                cityNotFound -> stringResource(R.string.find_another_city)
                                isError -> stringResource(R.string.retry)
                                else -> null
                            },
                            onAction = when {
                                cityNotFound -> onChangeCityClick
                                isError -> onRetry
                                else -> null
                            }
                        )
                    }
                } else {
                    if (isLoading) {
                        item {
                            WeatherStatusCard(
                                message = stringResource(R.string.weather_loading),
                                isLoading = true
                            )
                        }
                    }
                    if (isError) {
                        item {
                            WeatherStatusCard(
                                message = stringResource(R.string.weather_load_error),
                                actionLabel = stringResource(R.string.retry),
                                onAction = onRetry
                            )
                        }
                    }
                    if (cityNotFound) {
                        item {
                            WeatherStatusCard(
                                message = stringResource(R.string.city_not_found),
                                actionLabel = stringResource(R.string.find_another_city),
                                onAction = onChangeCityClick
                            )
                        }
                    }
                    item { HeaderSection(weather, daily.firstOrNull(), settings, locale) }
                    item { HourlyCard(hourly, settings, locale) }
                    item { DetailsCard(weather, settings, locale) }
                    item { DailyCard(daily, settings, locale) }
                }
            }
        }
    }
}

@Composable
private fun WeatherStatusCard(
    message: String,
    isLoading: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = glassCardColors(),
        border = glassCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(32.dp),
                    strokeWidth = 3.dp
                )
                Spacer(Modifier.height(12.dp))
            }
            Text(message, style = MaterialTheme.typography.bodyLarge)
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(8.dp))
                IconButton(onClick = onAction) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.retry),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    weather: LocalCurrentWeather,
    today: LocalForecastItem?,
    settings: AppSettings,
    locale: Locale
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                WeatherIcon(
                    code = weather.weatherCode,
                    size = 64.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    stringResource(weatherDescriptionRes(weather.weatherCode)),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    formatTemperature(weather.temperature, settings, locale),
                    style = MaterialTheme.typography.displayMedium
                )

                if (today != null) {
                    Spacer(Modifier.height(4.dp))

                    Text(
                        stringResource(
                            R.string.high_low_temp,
                            formatTemperature(today.maximumTemperature, settings, locale),
                            formatTemperature(today.minimumTemperature, settings, locale)
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyCard(hourly: List<LocalHourlyItem>, settings: AppSettings, locale: Locale) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = glassCardColors(),
        border = glassCardBorder()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(R.string.hourly),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))
            CardDivider()
            Spacer(Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                itemsIndexed(hourly) { index, item ->
                    val timeLabel = if (index == 0 || item.time == "Nyt") {
                        stringResource(R.string.now)
                    } else {
                        formatTime(item.time, settings, locale)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            timeLabel,
                            style = MaterialTheme.typography.bodySmall
                        )

                        WeatherIcon(
                            code = item.weatherCode,
                            size = 36.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        Text(
                            formatTemperature(item.temperature, settings, locale),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsCard(weather: LocalCurrentWeather, settings: AppSettings, locale: Locale) {
    val rows = buildList {
        add(
            stringResource(R.string.feels_like) to
                    formatTemperature(weather.feelsLike, settings, locale)
        )
        add(stringResource(R.string.humidity) to "${formatLocalizedNumber(weather.humidity.toDouble(), locale, maxFractionDigits = 0)} %")
        add(
            stringResource(R.string.wind) to
                    formatWindSpeed(weather.windSpeed, settings, locale)
        )
        weather.pressure?.let {
            add(
                stringResource(R.string.pressure) to
                    formatPressure(it, settings, locale)
            )
        }
        weather.windDirection?.let { add(stringResource(R.string.wind_direction) to "${formatLocalizedNumber(it.toDouble(), locale, maxFractionDigits = 0)}°") }
        weather.windGusts?.let {
            add(
                stringResource(R.string.wind_gusts) to
                        formatWindSpeed(it, settings, locale)
            )
        }
        weather.cloudCover?.let { add(stringResource(R.string.cloud_cover) to "${formatLocalizedNumber(it.toDouble(), locale, maxFractionDigits = 0)} %") }
        weather.precipitation?.let {
            add(
                stringResource(R.string.precipitation) to
                    formatPrecipitation(it, settings, locale)
            )
        }
        add(
            stringResource(R.string.sunrise) to
                    formatTime(weather.sunrise, settings, locale)
        )
        add(
            stringResource(R.string.sunset) to
                    formatTime(weather.sunset, settings, locale)
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = glassCardColors(),
        border = glassCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                stringResource(R.string.details),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))
            CardDivider()

            rows.forEachIndexed { index, (label, value) ->
                DetailRow(
                    label = label,
                    value = value,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
                if (index < rows.lastIndex) {
                    CardDivider()
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun DailyCard(daily: List<LocalForecastItem>, settings: AppSettings, locale: Locale) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = glassCardColors(),
        border = glassCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                stringResource(R.string.weekly_forecast),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))
            CardDivider()

            daily.forEachIndexed { index, day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (index == 0) stringResource(R.string.today) else formatDate(day.date, locale),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    WeatherIcon(
                        code = day.weatherCode,
                        size = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        "${formatTemperature(day.minimumTemperature, settings, locale)} / " +
                                formatTemperature(day.maximumTemperature, settings, locale),
                        modifier = Modifier.padding(start = 16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                if (index < daily.lastIndex) {
                    CardDivider()
                }
            }
        }
    }
}

@Composable
private fun CardDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

private fun weatherDescriptionRes(code: Int): Int = when (code) {
    0 -> R.string.weather_clear
    1 -> R.string.weather_mainly_clear
    2 -> R.string.weather_partly_cloudy
    3 -> R.string.weather_overcast
    45, 48 -> R.string.weather_fog
    51, 53, 55 -> R.string.weather_drizzle
    56, 57, 66, 67 -> R.string.weather_freezing_rain
    61, 63, 65 -> R.string.weather_rain
    71, 73, 75, 77, 85, 86 -> R.string.weather_snow
    80, 81, 82 -> R.string.weather_showers
    95, 96, 99 -> R.string.weather_thunderstorm
    else -> R.string.weather_cloudy
}
