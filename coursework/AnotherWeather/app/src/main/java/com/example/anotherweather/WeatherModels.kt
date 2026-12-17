package com.example.anotherweather

data class LocalCurrentWeather(
    val city: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val weatherCode: Int,
    val pressure: Double?,
    val sunrise: String,
    val sunset: String,
    val windDirection: Int? = null,
    val windGusts: Double? = null,
    val cloudCover: Int? = null,
    val precipitation: Double? = null,
)
data class LocalHourlyItem(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
)

data class LocalForecastItem(
    val date: String,
    val minimumTemperature: Double,
    val maximumTemperature: Double,
    val weatherCode: Int,
    val sunrise: String = "-",
    val sunset: String = "-"
)

data class WeatherData(
    val current: LocalCurrentWeather,
    val hourly: List<LocalHourlyItem>,
    val daily: List<LocalForecastItem>
)

private val whitespace = Regex("\\s+")

fun cityNamesMatch(first: String?, second: String?): Boolean {
    val normalizedFirst = first?.trim()?.replace(whitespace, " ") ?: return false
    val normalizedSecond = second?.trim()?.replace(whitespace, " ") ?: return false
    return normalizedFirst.equals(normalizedSecond, ignoreCase = true)
}

fun savedCityKey(city: SavedCity): String =
    "${city.latitude},${city.longitude}"
