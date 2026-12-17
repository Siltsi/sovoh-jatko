
package com.example.anotherweather

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@Serializable
data class GeocodingResponse(
    val results: List<GeoCityDto>? = null
)

@Serializable
data class GeoCityDto(
    val name: String,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
data class ForecastResponse(
    val current: CurrentDto = CurrentDto(),
    val hourly: HourlyDto = HourlyDto(),
    val daily: DailyDto = DailyDto()
)

@Serializable
data class CurrentDto(
    @SerialName("temperature_2m")
    val temperature: Double? = null,

    @SerialName("apparent_temperature")
    val feelsLike: Double? = null,

    @SerialName("relative_humidity_2m")
    val humidity: Int? = null,

    @SerialName("weather_code")
    val weatherCode: Int? = null,

    @SerialName("wind_speed_10m")
    val windSpeed: Double? = null,

    @SerialName("wind_direction_10m")
    val windDirection: Int? = null,

    @SerialName("wind_gusts_10m")
    val windGusts: Double? = null,

    @SerialName("pressure_msl")
    val pressure: Double? = null,

    @SerialName("cloud_cover")
    val cloudCover: Int? = null,

    val precipitation: Double? = null
)

@Serializable
data class HourlyDto(
    val time: List<String> = emptyList(),

    @SerialName("temperature_2m")
    val temperature: List<Double?> = emptyList(),

    @SerialName("weather_code")
    val weatherCode: List<Int?> = emptyList(),

)

@Serializable
data class DailyDto(
    val time: List<String> = emptyList(),

    @SerialName("weather_code")
    val weatherCode: List<Int?> = emptyList(),

    @SerialName("temperature_2m_max")
    val maxTemp: List<Double?> = emptyList(),

    @SerialName("temperature_2m_min")
    val minTemp: List<Double?> = emptyList(),

    val sunrise: List<String?> = emptyList(),

    val sunset: List<String?> = emptyList()
)

interface GeocodingService {

    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "fi"
    ): GeocodingResponse

    companion object {
        const val BASE_URL =
            "https://geocoding-api.open-meteo.com/"
    }
}

interface WeatherService {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,

        @Query("current")
        current: String =
            "temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,pressure_msl,cloud_cover,precipitation",

        @Query("hourly")
        hourly: String =
            "temperature_2m,weather_code",

        @Query("daily")
        daily: String =
            "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset",

        @Query("wind_speed_unit")
        windSpeedUnit: String = "ms",

        @Query("forecast_hours")
        forecastHours: Int = 24,

        @Query("forecast_days")
        forecastDays: Int = 7,

        @Query("timezone")
        timezone: String = "auto"

    ): ForecastResponse

    companion object {
        const val BASE_URL =
            "https://api.open-meteo.com/"
    }
}

object NetworkClient {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private fun retrofit(baseUrl: String): Retrofit {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    val geocodingService: GeocodingService by lazy {
        retrofit(GeocodingService.BASE_URL)
            .create(GeocodingService::class.java)
    }

    val weatherService: WeatherService by lazy {
        retrofit(WeatherService.BASE_URL)
            .create(WeatherService::class.java)
    }
}

fun ForecastResponse.toCurrentWeather(
    cityName: String
): LocalCurrentWeather {

    val c = current

    return LocalCurrentWeather(
        city = cityName,
        temperature = requireNotNull(c.temperature),
        feelsLike = requireNotNull(c.feelsLike),
        humidity = requireNotNull(c.humidity),
        windSpeed = requireNotNull(c.windSpeed),
        weatherCode = requireNotNull(c.weatherCode),
        pressure = c.pressure,
        sunrise = daily.sunrise.firstOrNull().toClockTime(),
        sunset = daily.sunset.firstOrNull().toClockTime(),
        windDirection = c.windDirection,
        windGusts = c.windGusts,
        cloudCover = c.cloudCover,
        precipitation = c.precipitation
    )
}

fun ForecastResponse.toHourlyItems(): List<LocalHourlyItem> {

    return hourly.time.mapIndexedNotNull { i, time ->

        val temperature =
            hourly.temperature.getOrNull(i) ?: return@mapIndexedNotNull null

        val weatherCode =
            hourly.weatherCode.getOrNull(i) ?: return@mapIndexedNotNull null

        LocalHourlyItem(
            time = time.toClockTime(),
            temperature = temperature,
            weatherCode = weatherCode
        )
    }
}

fun ForecastResponse.toForecastItems(): List<LocalForecastItem> {
    return daily.time.mapIndexedNotNull { i, date ->

        val minTemp =
            daily.minTemp.getOrNull(i) ?: return@mapIndexedNotNull null

        val maxTemp =
            daily.maxTemp.getOrNull(i) ?: return@mapIndexedNotNull null

        val weatherCode =
            daily.weatherCode.getOrNull(i) ?: return@mapIndexedNotNull null

        LocalForecastItem(
            date = date,
            minimumTemperature = minTemp,
            maximumTemperature = maxTemp,
            weatherCode = weatherCode,
            sunrise = daily.sunrise.getOrNull(i).toClockTime(),
            sunset = daily.sunset.getOrNull(i).toClockTime()
        )
    }
}

private fun String?.toClockTime(): String {
    if (this == null) return "-"

    return substringAfter("T", missingDelimiterValue = this)
        .take(5)
}
