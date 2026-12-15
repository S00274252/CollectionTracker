package com.example.collectiontracker.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.os.SystemClock
import kotlin.math.sqrt

/**
 * Listens to the accelerometer and calls [onShake] when the phone is shaken.
 * g-force = sqrt(x² + y² + z²) / gravity, a shake is a spike above [thresholdG]
 */
class ShakeDetector(
    private val thresholdG: Float = DEFAULT_THRESHOLD_G,
    private val cooldownMs: Long = DEFAULT_COOLDOWN_MS,
    private val onShake: () -> Unit
) : SensorEventListener {
    // When the last shake was detected, null = never
    private var lastShakeTime: Long? = null

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        // Destructuring - values[0], values[1], values[2] in one line
        val (x, y, z) = event.values
        if (isShake(x, y, z, SystemClock.elapsedRealtime())) {
            onShake()
        }
    }
    /** Pure decision logic, time passed in so it can be unit tested */
    fun isShake(x: Float, y: Float, z: Float, nowMs: Long): Boolean {
        val gForce = sqrt(x * x + y * y + z * z) / STANDARD_GRAVITY
        if (gForce < thresholdG) return false

        val last = lastShakeTime
        if (last != null && nowMs - last < cooldownMs) return false   // still cooling down

        lastShakeTime = nowMs
        return true
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        // Earth's gravity in m/s², own constant so tests don't need Android
        const val STANDARD_GRAVITY = 9.80665f

        // A firm shake - walking or putting the phone down won't trigger it
        const val DEFAULT_THRESHOLD_G = 2.5f

        // At most one shake per second
        const val DEFAULT_COOLDOWN_MS = 1_000L
    }
}