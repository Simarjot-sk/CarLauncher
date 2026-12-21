package com.simarjot.carlauncher.core.location

/**
 * Represents the lifecycle and signal state of the GPS speedometer.
 */
enum class GpsStatus {
    WAITING_PERMISSION,
    PERMISSION_DENIED,
    DISABLED,
    SEARCHING,
    CONNECTED
}

/**
 * Latest GPS speed reading in km/h paired with the current receiver status.
 */
data class SpeedReading(
    val speedKmh: Float = 0f,
    val status: GpsStatus = GpsStatus.SEARCHING
)
