package com.example.collectiontracker.sensors

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests the shake maths with fake accelerometer readings */
class ShakeDetectorTest {

    private val g = ShakeDetector.STANDARD_GRAVITY

    private fun newDetector() = ShakeDetector(onShake = {})

    @Test
    fun phoneAtRest_isNotAShake() {
        // Lying still
        assertFalse(newDetector().isShake(0f, g, 0f, nowMs = 1_000))
    }

    @Test
    fun strongMovement_isAShake() {
        // About 3.2 g
        assertTrue(newDetector().isShake(30f, 0f, g, nowMs = 1_000))
    }

    @Test
    fun justBelowThreshold_isNotAShake() {
        val detector = newDetector()
        assertFalse(detector.isShake(2.4f * g, 0f, 0f, nowMs = 1_000))   // 2.4 g < 2.5 g
        assertTrue(detector.isShake(2.6f * g, 0f, 0f, nowMs = 2_000))    // 2.6 g > 2.5 g
    }

    @Test
    fun secondShakeWithinCooldown_isIgnored() {
        val detector = newDetector()
        assertTrue(detector.isShake(30f, 0f, 0f, nowMs = 1_000))    // first shake
        assertFalse(detector.isShake(30f, 0f, 0f, nowMs = 1_500))   // 0.5 s later: ignored
        assertTrue(detector.isShake(30f, 0f, 0f, nowMs = 2_100))    // 1.1 s later: counts again
    }
}