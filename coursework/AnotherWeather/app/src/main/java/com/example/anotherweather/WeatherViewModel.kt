package com.example.anotherweather

import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.PackageManager
import android.location.Location
import android.location.Geocoder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.Manifest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsDataStore = SettingsDataStore(application)

    var settings by mutableStateOf(AppSettings())
        private set

    var currentLocation by mutableStateOf<Location?>(null)
        private set

    var locationLoading by mutableStateOf(value = false)
        private set

    private val cityDataStore = CityDataStore(application)

    var favorites by mutableStateOf<List<SavedCity>>(emptyList())
        private set

    var isFavorite: Boolean = false
        get() = selectedCity?.let { city ->
            favorites.any { cityNamesMatch(it.name, city.name) }
        } ?: false
        private set

    var lastSearchWeather by mutableStateOf<WeatherData?>(null)
        private set

    var locationWeather by mutableStateOf<WeatherData?>(null)
        private set

    var favoriteWeather by mutableStateOf<Map<String, WeatherData>>(emptyMap())
        private set

    private var selectedCity: SavedCity? = null

    val selectedCityForUi: SavedCity?
        get() = selectedCity

    val currentLocationCityForUi: SavedCity?
        get() {
            val location = currentLocation ?: return null
            val cityName = locationWeather?.current?.city ?: return null
            return SavedCity(cityName, location.latitude, location.longitude)
        }

    var isLoading by mutableStateOf(true)
        private set

    var isError by mutableStateOf(false)
        private set

    var cityNotFound by mutableStateOf(false)
        private set

    var current by mutableStateOf<LocalCurrentWeather?>(null)
        private set

    var hourly by mutableStateOf<List<LocalHourlyItem>>(emptyList())
        private set

    var daily by mutableStateOf<List<LocalForecastItem>>(emptyList())
        private set

    private var lastCity = DEFAULT_CITY
    private var loadJob: Job? = null

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(
            getApplication()
        )

    @SuppressLint("MissingPermission")
    fun fetchLastKnownLocation() {
        val context = getApplication<Application>()
        val hasPermission =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission || locationLoading) return

        locationLoading = true
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                currentLocation = location
                if (location == null) {
                    locationLoading = false
                    return@addOnSuccessListener
                }

                viewModelScope.launch {
                    try {
                        updateLocationWeather(location)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        isError = true
                    } finally {
                        locationLoading = false
                    }
                }
            }
            .addOnFailureListener {
                locationLoading = false
            }
    }

    init {
        viewModelScope.launch {
            settingsDataStore.settings.collect { updated ->
                val languageChanged = settings.language != updated.language
                settings = updated
                if (languageChanged && current != null) {
                    changeCity(lastCity)
                }
            }
        }

        viewModelScope.launch {
            cityDataStore.savedCities.collect {
                favorites = it
                refreshFavoriteWeather()
            }
        }

        viewModelScope.launch {
            settings = settingsDataStore.settings.first()
            val savedCity = cityDataStore.lastCity.first()
            changeCity(savedCity?.takeIf { it.isNotBlank() } ?: DEFAULT_CITY)
        }
    }

    fun updateSettings(newSettings: AppSettings) {
        val languageChanged = settings.language != newSettings.language
        settings = newSettings
        viewModelScope.launch {
            settingsDataStore.updateSettings(newSettings)
        }
        if (languageChanged && current != null) {
            changeCity(lastCity)
        }
    }

    private suspend fun updateLocationWeather(location: Location) {
        val cityName = reverseGeocodeCityName(location)
            ?: getApplication<Application>().getString(R.string.current_location)
        locationWeather = fetchWeather(
            latitude = location.latitude,
            longitude = location.longitude,
            cityName = cityName
        )
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeCityName(location: Location): String? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null

            val geocoder = Geocoder(
                getApplication(),
                Locale.forLanguageTag(geocodingLanguage()),
            )
            runCatching {
                geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    ?.firstOrNull()
                    ?.let { address ->
                        address.locality
                            ?: address.subAdminArea
                            ?: address.adminArea
                    }
                    ?.takeIf { it.isNotBlank() }
            }.getOrNull()
        }

    private fun refreshFavoriteWeather() {
        viewModelScope.launch {
            val results = mutableMapOf<String, WeatherData>()

            favorites.forEach { city ->
                try {
                    results[savedCityKey(city)] = fetchWeather(
                        city.latitude,
                        city.longitude,
                        city.name
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                }
            }

            favoriteWeather = results
        }
    }

    private suspend fun fetchWeather(
        latitude: Double,
        longitude: Double,
        cityName: String
    ): WeatherData {

        val response = NetworkClient.weatherService.getWeather(
            latitude,
            longitude
        )

        return WeatherData(
            current = response.toCurrentWeather(cityName),
            hourly = response.toHourlyItems(),
            daily = response.toForecastItems()
        )
    }

    fun changeCity(newCity: String) {
        val name = newCity.trim()
        if (name.isEmpty()) return

        lastCity = name
        selectedCity = null
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            isLoading = true
            isError = false
            cityNotFound = false
            current = null
            hourly = emptyList()
            daily = emptyList()

            try {
                withTimeout(15_000L.milliseconds) {

                    val city = NetworkClient.geocodingService
                        .searchCity(name, language = geocodingLanguage())
                        .results
                        ?.firstOrNull()

                    if (city == null) {
                        cityNotFound = true
                    } else {
                        selectedCity = SavedCity(
                            name = city.name,
                            latitude = city.latitude,
                            longitude = city.longitude
                        )

                        val weatherData = fetchWeather(
                            city.latitude,
                            city.longitude,
                            city.name
                        )

                        lastSearchWeather = weatherData

                        current = weatherData.current
                        hourly = weatherData.hourly
                        daily = weatherData.daily

                        cityDataStore.saveLastCity(city.name)
                    }
                }

            } catch (_: TimeoutCancellationException) {
                isError = true

            } catch (e: CancellationException) {
                throw e

            } catch (_: Exception) {
                isError = true
            }

            isLoading = false
        }
    }

    fun selectCurrentLocation() {
        val weatherData = locationWeather ?: return
        val location = currentLocation ?: return
        val cityName = weatherData.current.city

        selectedCity = SavedCity(
            name = cityName,
            latitude = location.latitude,
            longitude = location.longitude
        )
        lastSearchWeather = weatherData
        current = weatherData.current
        hourly = weatherData.hourly
        daily = weatherData.daily
        isError = false
        cityNotFound = false
    }

    fun selectFavoriteCity(city: SavedCity) {
        lastCity = city.name
        selectedCity = city
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            isLoading = true
            isError = false
            cityNotFound = false
            current = null
            hourly = emptyList()
            daily = emptyList()

            try {
                withTimeout(15_000L.milliseconds) {
                    val weatherData = fetchWeather(
                        city.latitude,
                        city.longitude,
                        city.name
                    )
                    selectedCity = city
                    lastSearchWeather = weatherData
                    current = weatherData.current
                    hourly = weatherData.hourly
                    daily = weatherData.daily
                    cityDataStore.saveLastCity(city.name)
                }
            } catch (_: TimeoutCancellationException) {
                isError = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                isError = true
            }
            isLoading = false
        }
    }

    fun toggleFavorite() {
        selectedCity?.let { toggleFavorite(it) }
    }

    fun toggleFavorite(city: SavedCity) {
        viewModelScope.launch {
            val isAlreadyFavorite = favorites.any { cityNamesMatch(it.name, city.name) }

            val updated = if (isAlreadyFavorite) {
                favorites.filterNot { cityNamesMatch(it.name, city.name) }
            } else {
                favorites + city
            }

            cityDataStore.saveCities(updated)
        }
    }

    fun removeFavorite(city: SavedCity) {
        viewModelScope.launch {
            val updated = favorites.filterNot {
                (it.latitude == city.latitude) &&
                        (it.longitude == city.longitude)
            }

            cityDataStore.saveCities(updated)
        }
    }

    private fun geocodingLanguage(): String {
        if (settings.language != "system") return settings.language
        return getApplication<Application>()
            .resources.configuration.locales[0]
            ?.language
            ?.takeIf { it.isNotBlank() }
            ?: Locale.getDefault().language
    }

    fun retry() {
        val city = selectedCity
        if (city == null) {
            changeCity(lastCity)
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            isLoading = true
            isError = false
            cityNotFound = false

            try {
                withTimeout(15_000L.milliseconds) {
                    val weatherData = fetchWeather(
                        city.latitude,
                        city.longitude,
                        city.name
                    )
                    lastSearchWeather = weatherData
                    current = weatherData.current
                    hourly = weatherData.hourly
                    daily = weatherData.daily
                }
            } catch (_: TimeoutCancellationException) {
                isError = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                isError = true
            }

            isLoading = false
        }
    }

    companion object {
        const val DEFAULT_CITY = "New York"
    }
}