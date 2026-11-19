package com.example.deviceapidemo

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

val Context.dataStore by preferencesDataStore(name = "UserPreferences")
val themeKey = booleanPreferencesKey("theme")

@Composable
fun PreferencesTheme() {
    val store = LocalContext.current.dataStore
    val scope = rememberCoroutineScope()

    val darkTheme by store.data
        .map { values ->
            values[themeKey] ?: false
        }
        .collectAsState(initial = false)

    Button(
        onClick = {
            scope.launch {
                store.edit { values ->
                    values[themeKey] = !darkTheme
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            if (darkTheme) {
                "Switch to light theme"
            } else {
                "Switch to dark theme"
            }
        )
    }
}