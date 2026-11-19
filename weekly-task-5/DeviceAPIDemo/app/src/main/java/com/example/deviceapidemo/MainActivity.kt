package com.example.deviceapidemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.deviceapidemo.ui.theme.DeviceAPIDemoTheme
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current

            val store = remember {
                context.dataStore
            }

            val darkTheme by store.data
                .map { values ->
                    values[themeKey] ?: false
                }
                .collectAsState(initial = false)

            DeviceAPIDemoTheme(
                darkTheme = darkTheme
            ) {
                DeviceScreen()
            }
        }
    }
}
