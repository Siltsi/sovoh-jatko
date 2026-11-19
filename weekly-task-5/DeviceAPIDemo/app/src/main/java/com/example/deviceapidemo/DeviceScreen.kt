package com.example.deviceapidemo

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import android.location.Location
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.android.gms.location.LocationServices
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceScreen() {
    val context = LocalContext.current

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager}
    val lightSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }

    var location by remember { mutableStateOf<Location?>(null)}
    var status by remember { mutableStateOf("Sijaintia ei olla vielä haettu.")}

    var lux by remember {
        mutableFloatStateOf(0f)
    }

    val description = when {
        lux < 50 -> "Dark"
        lux < 500 -> "Comfortable"
        lux < 10000 -> "Bright"
        else -> "Very bright"
    }

    fun readLocation() {
        status = "Getting location..."
        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(context)
        try {
            fusedLocationClient.getCurrentLocation(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { result ->
                if (result != null) {
                    location = result
                    status = "Location acquired successfully."
                } else {
                    location = null
                    status = "Location not available."
                }
            }.addOnFailureListener {
                location = null
                status = "Failed to get location."
            }
        } catch (_: SecurityException) {
            location = null
            status = "Location permission missing."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            status = "Location permission granted."
            readLocation()
        } else {
            status = "Location permission missing."
        }
    }

    DisposableEffect(lightSensor) {
        if (lightSensor != null) {
            val listener = object : android.hardware.SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    if (event != null) {
                        lux = event.values[0]
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

                }
            }
            sensorManager.registerListener(
                listener,
                lightSensor,
                SensorManager.SENSOR_DELAY_UI
            )
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        } else {
            onDispose {  }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Device APIs")
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement =
                Arrangement.spacedBy(20.dp)
        ) {

            Text(
                text = "Light sensor",
                style = MaterialTheme.typography.headlineSmall
            )

            if (lightSensor != null) {
                SensorValue(lux, description)
            } else {
                Text(
                    text = "Light sensor not found!"
                )
            }

            HorizontalDivider()

            Text(
                text = "Help",
                style = MaterialTheme.typography.headlineSmall
            )

            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        "https://en.wikipedia.org/wiki/Lux".toUri()
                    )
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            "Browser not found!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("What is lux?")
            }

            HorizontalDivider()

            val currentLocation = location

            if(currentLocation != null ){
                LocationValues(
                    latitude = currentLocation.latitude,
                    longitude = currentLocation.longitude,
                    accuracy = currentLocation.accuracy
                )
            }
            else {
                Text(
                    text = status,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Button(
                onClick = {
                    location = null
                    status = "Getting location..."
                    val fineGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val coarseGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if(fineGranted || coarseGranted) {
                        readLocation()
                    } else {
                        status = "Location permission missing."
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Get user location")
            }

            HorizontalDivider()

            Text(
                text = "Theme",
                style = MaterialTheme.typography.headlineSmall
            )

            PreferencesTheme()
        }
    }
}

@Composable
private fun SensorValue(
    lux: Float,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = description,
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${lux.roundToInt()} lux",
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

@Composable
private fun LocationValues(
    latitude: Double,
    longitude: Double,
    accuracy: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement =
                Arrangement.SpaceEvenly
        ) {
            LocationValue("Latitude", latitude)
            LocationValue("Longitude", longitude)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Accuracy",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = "${accuracy.roundToInt()} m",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}

@Composable
private fun LocationValue(
    label: String,
    value: Double
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )

        Text(
            text = "%.4f".format(value),
            style = MaterialTheme.typography.headlineSmall
        )
    }
}