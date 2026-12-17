package com.example.anotherweather.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9BE7F0),
    secondary = Color(0xFFB3C5FF),
    tertiary = Pink80,
    background = Color(0xFF0E222D),
    surface = Color(0xFF14243D),
    surfaceVariant = Color.White.copy(alpha = 0.09f),
    onBackground = Color(0xFFF2F6FF),
    onSurface = Color(0xFFF2F6FF),
    onSurfaceVariant = Color(0xFFB7C7E0),
    outlineVariant = Color.White.copy(alpha = 0.18f)
)

private val LightColorScheme = lightColorScheme(
    primary = Color.White,
    secondary = Color(0xFFE0F7FA),
    tertiary = Pink40,
    background = Color(0xFF56B9C4),
    surface = Color(0xFF669AD0),
    surfaceVariant = Color.White.copy(alpha = 0.12f),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color.White.copy(alpha = 0.80f),
    outlineVariant = Color.White.copy(alpha = 0.60f)
)

val LocalAppDarkTheme = staticCompositionLocalOf { false }

@Composable
fun AnotherWeatherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalAppDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun Modifier.weatherGlassBackground(): Modifier {
    val isDark = LocalAppDarkTheme.current
    val colors = if (isDark) {
        listOf(Color(0xFF0C202B), Color(0xFF14243E), Color(0xFF1F183A))
    } else {
        listOf(Color(0xFF90D9E8), Color(0xFF83B6E3), Color(0xFF9E99E0),)
    }
    return background(Brush.horizontalGradient(colors))
}

@Composable
fun glassCardColors(): CardColors = CardDefaults.cardColors(
    containerColor = MaterialTheme.colorScheme.surfaceVariant,
    contentColor = MaterialTheme.colorScheme.onSurface
)

@Composable
fun glassCardBorder(): BorderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
