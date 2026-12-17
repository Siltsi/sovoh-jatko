package com.example.anotherweather

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

data class AppSettings(
    val theme: String = "system",
    val language: String = "system",
    val temperatureUnit: String = "celsius",
    val windUnit: String = "ms",
    val pressureUnit: String = "hpa",
    val precipitationUnit: String = "mm",
    val timeFormat: String = "24h"
)

private val Context.settingsDataStore by preferencesDataStore(
    name = "app_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val LANGUAGE = stringPreferencesKey("language")
        val TEMPERATURE = stringPreferencesKey("temperature")
        val WIND = stringPreferencesKey("wind")
        val PRESSURE = stringPreferencesKey("pressure_unit")
        val PRECIPITATION = stringPreferencesKey("precipitation_unit")
        val TIME = stringPreferencesKey("time")
    }

    val settings = context.settingsDataStore.data.map { preferences ->
        AppSettings(
            theme = preferences[Keys.THEME] ?: "system",
            language = preferences[Keys.LANGUAGE] ?: "system",
            temperatureUnit = preferences[Keys.TEMPERATURE] ?: "celsius",
            windUnit = preferences[Keys.WIND] ?: "ms",
            pressureUnit = preferences[Keys.PRESSURE] ?: "hpa",
            precipitationUnit = preferences[Keys.PRECIPITATION] ?: "mm",
            timeFormat = preferences[Keys.TIME] ?: "24h"
        )
    }

    suspend fun updateSettings(settings: AppSettings) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.THEME] = settings.theme
            preferences[Keys.LANGUAGE] = settings.language
            preferences[Keys.TEMPERATURE] = settings.temperatureUnit
            preferences[Keys.WIND] = settings.windUnit
            preferences[Keys.PRESSURE] = settings.pressureUnit
            preferences[Keys.PRECIPITATION] = settings.precipitationUnit
            preferences[Keys.TIME] = settings.timeFormat
        }
    }
}