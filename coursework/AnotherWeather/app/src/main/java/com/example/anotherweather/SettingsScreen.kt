package com.example.anotherweather

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.RadioButton
import com.example.anotherweather.ui.theme.glassCardBorder
import com.example.anotherweather.ui.theme.glassCardColors
import com.example.anotherweather.ui.theme.weatherGlassBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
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
                    title = { Text(stringResource(R.string.settings)) },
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
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsSection(title = stringResource(R.string.theme_section)) {
                            SettingsOption(
                                stringResource(R.string.theme_system),
                                selected = settings.theme == "system"
                            ) {
                                onSettingsChange(settings.copy(theme = "system"))
                            }
                            SettingsDivider()
                            SettingsOption(
                                stringResource(R.string.theme_light),
                                selected = settings.theme == "light"
                            ) {
                                onSettingsChange(settings.copy(theme = "light"))
                            }
                            SettingsDivider()
                            SettingsOption(
                                stringResource(R.string.theme_dark),
                                selected = settings.theme == "dark"
                            ) {
                                onSettingsChange(settings.copy(theme = "dark"))
                            }
                        }

                        SettingsSection(title = stringResource(R.string.language_section)) {
                            SettingsOption(
                                stringResource(R.string.language_system),
                                selected = settings.language == "system"
                            ) {
                                onSettingsChange(settings.copy(language = "system"))
                            }
                            SettingsDivider()
                            SettingsOption(
                                stringResource(R.string.language_english),
                                selected = settings.language == "en"
                            ) {
                                onSettingsChange(settings.copy(language = "en"))
                            }
                            SettingsDivider()
                            SettingsOption(
                                stringResource(R.string.language_finnish),
                                selected = settings.language == "fi"
                            ) {
                                onSettingsChange(settings.copy(language = "fi"))
                            }
                        }

                        SettingsSection(title = stringResource(R.string.unit_section)) {
                            SettingsLabel(stringResource(R.string.temperature_unit))
                            SettingsOption("Celsius (°C)", settings.temperatureUnit == "celsius") {
                                onSettingsChange(settings.copy(temperatureUnit = "celsius"))
                            }
                            SettingsDivider()
                            SettingsOption("Fahrenheit (°F)", settings.temperatureUnit == "fahrenheit") {
                                onSettingsChange(settings.copy(temperatureUnit = "fahrenheit"))
                            }

                            SettingsDivider()
                            SettingsLabel(stringResource(R.string.wind_unit))
                            SettingsOption("m/s", settings.windUnit == "ms") {
                                onSettingsChange(settings.copy(windUnit = "ms"))
                            }
                            SettingsDivider()
                            SettingsOption("km/h", settings.windUnit == "kmh") {
                                onSettingsChange(settings.copy(windUnit = "kmh"))
                            }
                            SettingsDivider()
                            SettingsOption("mph", settings.windUnit == "mph") {
                                onSettingsChange(settings.copy(windUnit = "mph"))
                            }

                            SettingsDivider()
                            SettingsLabel(stringResource(R.string.pressure))
                            SettingsOption("hPa", settings.pressureUnit == "hpa") {
                                onSettingsChange(settings.copy(pressureUnit = "hpa"))
                            }
                            SettingsDivider()
                            SettingsOption("inHg", settings.pressureUnit == "inhg") {
                                onSettingsChange(settings.copy(pressureUnit = "inhg"))
                            }

                            SettingsDivider()
                            SettingsLabel(stringResource(R.string.precipitation))
                            SettingsOption("mm", settings.precipitationUnit == "mm") {
                                onSettingsChange(settings.copy(precipitationUnit = "mm"))
                            }
                            SettingsDivider()
                            SettingsOption("in", settings.precipitationUnit == "inch") {
                                onSettingsChange(settings.copy(precipitationUnit = "inch"))
                            }
                        }

                        SettingsSection(title = stringResource(R.string.time_section)) {
                            SettingsOption("24 h", settings.timeFormat == "24h") {
                                onSettingsChange(settings.copy(timeFormat = "24h"))
                            }
                            SettingsDivider()
                            SettingsOption("12 h", settings.timeFormat == "12h") {
                                onSettingsChange(settings.copy(timeFormat = "12h"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = glassCardColors(),
            border = glassCardBorder()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsOption(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        RadioButton(
            selected = selected,
            onClick = onClick
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

@Composable
private fun SettingsLabel(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 16.dp)
    )
}