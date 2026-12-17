package com.example.anotherweather

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

fun formatTemperature(
    value: Double,
    settings: AppSettings,
    locale: Locale = Locale.getDefault(),
): String {
    val converted = when (settings.temperatureUnit) {
        "fahrenheit" -> value * 9.0 / 5.0 + 32.0
        else -> value
    }
    val number = NumberFormat.getIntegerInstance(locale).apply {
        isGroupingUsed = false
    }
    val unit = if (settings.temperatureUnit == "fahrenheit") "°F" else "°C"
    return "${number.format(converted.roundToInt())}$unit"
}

fun formatWindSpeed(
    value: Double,
    settings: AppSettings,
    locale: Locale = Locale.getDefault()
): String {
    val (speed, unit) = when (settings.windUnit) {
        "kmh" -> value * 3.6 to "km/h"
        "mph" -> value * 2.23694 to "mph"
        else -> value to "m/s"
    }
    return "${formatLocalizedNumber(speed, locale, maxFractionDigits = 1)} $unit"
}

fun formatPressure(
    valueHpa: Double,
    settings: AppSettings,
    locale: Locale
): String {
    val value = if (settings.pressureUnit == "inhg") valueHpa * 0.029529983
    else valueHpa
    val unit = if (settings.pressureUnit == "inhg") "inHg" else "hPa"
    val digits = if (settings.pressureUnit == "inhg") 2 else 0
    return "${formatLocalizedNumber(value, locale, maxFractionDigits = digits)} $unit"
}

fun formatPrecipitation(
    valueMillimeters: Double,
    settings: AppSettings,
    locale: Locale
): String {
    val value = if (settings.precipitationUnit == "inch") valueMillimeters / 25.4
    else valueMillimeters
    val unit = if (settings.precipitationUnit == "inch") "in" else "mm"
    return "${formatLocalizedNumber(value, locale, maxFractionDigits = 2)} $unit"
}

fun formatLocalizedNumber(
    value: Double,
    locale: Locale,
    maxFractionDigits: Int = 1
): String = NumberFormat.getNumberInstance(locale).apply {
    isGroupingUsed = false
    maximumFractionDigits = maxFractionDigits
    minimumFractionDigits = 0
}.format(value)

fun formatTime(
    value: String,
    settings: AppSettings,
    locale: Locale = Locale.getDefault()
): String {
    if (value == "-") return value

    return runCatching {
        val time = LocalTime.parse(value)
        val pattern = if (settings.timeFormat == "12h") "h:mm a" else "HH:mm"
        time.format(DateTimeFormatter.ofPattern(pattern, locale))
    }.getOrDefault(value)
}

fun formatDate(value: String, locale: Locale): String {
    return runCatching {
        LocalDate.parse(value)
            .format(DateTimeFormatter.ofPattern("EEEE d.M.", locale))
            .replaceFirstChar { it.uppercase(locale) }
    }.getOrDefault(value)
}
