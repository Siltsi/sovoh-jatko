package com.example.anotherweather

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SavedCity(
    val name: String,
    val latitude: Double,
    val longitude: Double,
)

private val Context.dataStore by preferencesDataStore(
    name = "weather_settings"
)

class CityDataStore(
    private val context: Context
) {

    private val json = Json

    private val citiesKey = stringPreferencesKey("saved_cities")
    private val lastCityKey = stringPreferencesKey("last_city")

    val savedCities: Flow<List<SavedCity>> =
        context.dataStore.data.map { preferences ->
            val saved = preferences[citiesKey] ?: "[]"

            runCatching {
                json.decodeFromString<List<SavedCity>>(saved)
            }.getOrDefault(emptyList())
        }

    val lastCity: Flow<String?> =
        context.dataStore.data.map { preferences ->
            preferences[lastCityKey]
        }

    suspend fun saveCities(cities: List<SavedCity>) {
        context.dataStore.edit { preferences ->
            preferences[citiesKey] =
                json.encodeToString(cities)
        }
    }

    suspend fun saveLastCity(city: String) {
        context.dataStore.edit { preferences ->
            preferences[lastCityKey] = city
        }
    }
}