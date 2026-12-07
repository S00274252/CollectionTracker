package com.example.collectiontracker.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.os.SystemClock
import kotlin.math.sqrt

class ShakeDetector(
    private val thresholdG: Float = DEFAULT_THRESHOLD_G,
    private val cooldownMs: Long = DEFAULT_COOLDOWN_MS,
    private val onShake: () -> Unit
) : SensorEventListener {
    private var lastShakeTime: Long? = null

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val (x, y, z) = event.values
        if (isShake(x, y, z, SystemClock.elapsedRealtime())) {
            onShake()
        }
    }
    fun isShake(x: Float, y: Float, z: Float, nowMs: Long): Boolean {
        val gForce = sqrt(x * x + y * y + z * z) / STANDARD_GRAVITY
        if (gForce < thresholdG) return false

        val last = lastShakeTime
        if (last != null && nowMs - last < cooldownMs) return false

        lastShakeTime = nowMs
        return true
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        const val STANDARD_GRAVITY = 9.80665f

        const val DEFAULT_THRESHOLD_G = 2.5f

        const val DEFAULT_COOLDOWN_MS = 1_000L
    }
}