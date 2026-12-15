package com.example.collectiontracker.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

/** Listens for shakes only while the screen is visible, so the sensor is off in the background */
@Composable
fun ShakeEffect(
    enabled: Boolean = true,
    onShake: () -> Unit
) {
    val context = LocalContext.current
    // Always call the latest onShake lambda
    val currentOnShake by rememberUpdatedState(onShake)

    LifecycleResumeEffect(enabled) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val detector = ShakeDetector { currentOnShake() }

        // Some devices and emulators have no accelerometer
        if (enabled && accelerometer != null) {
            sensorManager.registerListener(
                detector,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI   // enough for shakes, low battery use
            )
        }

        // Unregister on pause or when the composable leaves
        onPauseOrDispose {
            sensorManager.unregisterListener(detector)
        }
    }
}