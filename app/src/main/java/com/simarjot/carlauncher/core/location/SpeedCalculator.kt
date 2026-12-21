package com.simarjot.carlauncher.core.location

/**
 * Converts raw GPS speed from m/s to km/h and filters low-speed GPS drift.
 */
object SpeedCalculator {
    const val MS_TO_KMH = 3.6f
    const val MIN_SPEED_THRESHOLD_KMH = 2.0f

    fun calculateKmh(hasSpeed: Boolean, speedMetersPerSecond: Float): Float {
        if (!hasSpeed || speedMetersPerSecond <= 0f) return 0f
        val rawSpeedKmh = speedMetersPerSecond * MS_TO_KMH
        return if (rawSpeedKmh < MIN_SPEED_THRESHOLD_KMH) 0f else rawSpeedKmh
    }
}
