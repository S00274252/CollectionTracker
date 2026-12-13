package com.example.collectiontracker.sensors

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests isProximityNear() for both kinds of proximity sensor */
class ProximityTest {

    @Test
    fun binarySensor_zeroIsNear_maxIsFar() {
        // reports 0 or its max range 5 cm
        assertTrue(isProximityNear(distanceCm = 0f, maxRangeCm = 5f))
        assertFalse(isProximityNear(distanceCm = 5f, maxRangeCm = 5f))
    }

    @Test
    fun binarySensorWithSmallRange_works() {
        assertTrue(isProximityNear(distanceCm = 0f, maxRangeCm = 1f))
        assertFalse(isProximityNear(distanceCm = 1f, maxRangeCm = 1f))
    }

    @Test
    fun distanceSensor_usesFiveCmThreshold() {
        // Sensor that measures real distances up to 10 cm
        assertTrue(isProximityNear(distanceCm = 3f, maxRangeCm = 10f))
        assertFalse(isProximityNear(distanceCm = 8f, maxRangeCm = 10f))
    }
}