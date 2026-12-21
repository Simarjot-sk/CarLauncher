package com.simarjot.carlauncher.core.location

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeedCalculatorTest {

    @Test
    fun `returns zero when location has no speed`() {
        val result = SpeedCalculator.calculateKmh(hasSpeed = false, speedMetersPerSecond = 15f)
        assertEquals(0f, result, 0.001f)
    }

    @Test
    fun `returns zero when speed is negative or zero`() {
        assertEquals(0f, SpeedCalculator.calculateKmh(hasSpeed = true, speedMetersPerSecond = 0f), 0.001f)
        assertEquals(0f, SpeedCalculator.calculateKmh(hasSpeed = true, speedMetersPerSecond = -2f), 0.001f)
    }

    @Test
    fun `suppresses low-speed gps drift below threshold`() {
        // 0.5 m/s * 3.6 = 1.8 km/h (< 2.0 km/h threshold)
        val result = SpeedCalculator.calculateKmh(hasSpeed = true, speedMetersPerSecond = 0.5f)
        assertEquals(0f, result, 0.001f)
    }

    @Test
    fun `converts meters per second to kmh when at or above threshold`() {
        // 10 m/s * 3.6 = 36.0 km/h
        val result = SpeedCalculator.calculateKmh(hasSpeed = true, speedMetersPerSecond = 10f)
        assertEquals(36.0f, result, 0.001f)
    }
}
