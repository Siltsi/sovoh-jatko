package com.example.anotherweather

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

val WeatherIconFont = FontFamily(
    Font(R.font.weathericons_regular_webfont)
)

fun weatherIconCode(code: Int): String {
    return when (code) {
        0 -> "\uF00D"
        1 -> "\uF00C"
        2 -> "\uF002"
        3 -> "\uF013"
        45, 48 -> "\uF014"
        51, 53, 55 -> "\uF01C"
        56, 57, 66, 67 -> "\uF017"
        61, 63, 65 -> "\uF019"
        71, 73, 75, 77, 85, 86 -> "\uF01B"
        80, 81, 82 -> "\uF01A"
        95, 96, 99 -> "\uF01E"
        else -> "\uF07B"
    }
}

@Composable
fun WeatherIcon(
    code: Int,
    modifier: Modifier = Modifier,
    size: TextUnit = 48.sp,
    color: Color = Color.White
) {
    Text(
        text = weatherIconCode(code),
        modifier = modifier,
        fontFamily = WeatherIconFont,
        fontSize = size,
        color = color
    )
}