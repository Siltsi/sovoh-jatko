package com.example.anotherweather

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import com.example.anotherweather.ui.theme.AnotherWeatherTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current

            val settingsDataStore = remember {
                SettingsDataStore(context)
            }

            val settings by settingsDataStore.settings.collectAsState(
                initial = AppSettings()
            )

            LaunchedEffect(settings.language) {
                applyAppLanguage(settings.language)
            }

            val darkTheme = when (settings.theme) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            AnotherWeatherTheme(darkTheme = darkTheme) {
                AppNavigation()
            }
        }
    }
}

fun applyAppLanguage(language: String) {
    val locales = if (language == "system") {
        LocaleListCompat.getEmptyLocaleList()
    } else {
        LocaleListCompat.forLanguageTags(language)
    }

    AppCompatDelegate.setApplicationLocales(locales)
}