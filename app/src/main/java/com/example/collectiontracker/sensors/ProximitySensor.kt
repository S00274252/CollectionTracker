package com.example.collectiontracker.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.min

/** Anything closer than this counts as covered */
private const val NEAR_THRESHOLD_CM = 5f

/** Pure decision logic */
fun isProximityNear(distanceCm: Float, maxRangeCm: Float): Boolean =
    distanceCm < min(maxRangeCm, NEAR_THRESHOLD_CM)

/** True if this device has a proximity sensor at all */
fun Context.hasProximitySensor(): Boolean {
    val sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
    return sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) != null
}

/**
 * Listens only while the app is in the foreground
 * @param enabled false = never listen, always returns false.
 */
@Composable
fun rememberProximityCovered(enabled: Boolean): Boolean {
    val context = LocalContext.current
    var isCovered by remember { mutableStateOf(false) }

    LifecycleResumeEffect(enabled) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val proximity: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        // Anonymous object implementing the listener interface
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                isCovered = isProximityNear(event.values[0], event.sensor.maximumRange)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (enabled && proximity != null) {
            // registering sends the current state straight away
            sensorManager.registerListener(listener, proximity, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onPauseOrDispose {
            sensorManager.unregisterListener(listener)
            isCovered = false
        }
    }

    return isCovered
}