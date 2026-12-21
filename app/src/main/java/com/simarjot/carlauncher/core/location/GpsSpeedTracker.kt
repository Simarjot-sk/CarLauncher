package com.simarjot.carlauncher.core.location

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages GPS location listener registration and publishes [SpeedReading] updates.
 */
class GpsSpeedTracker(
    context: Context,
    private val speedCalculator: SpeedCalculator = SpeedCalculator
) {
    companion object {
        private const val LOCATION_UPDATE_INTERVAL_MS = 500L
        private const val LOCATION_UPDATE_MIN_DISTANCE_M = 0f
    }

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private var isTracking = false

    private val _reading = MutableStateFlow(SpeedReading(status = GpsStatus.SEARCHING))
    val reading: StateFlow<SpeedReading> = _reading.asStateFlow()

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val speedKmh = speedCalculator.calculateKmh(
                hasSpeed = location.hasSpeed(),
                speedMetersPerSecond = location.speed
            )
            _reading.value = SpeedReading(
                speedKmh = speedKmh,
                status = GpsStatus.CONNECTED
            )
        }

        override fun onProviderEnabled(provider: String) {
            _reading.value = _reading.value.copy(status = GpsStatus.SEARCHING)
        }

        override fun onProviderDisabled(provider: String) {
            _reading.value = SpeedReading(
                speedKmh = 0f,
                status = GpsStatus.DISABLED
            )
        }

        // Kept empty to prevent AbstractMethodError on older Android 8.1/9.0 head units
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    fun start() {
        if (isTracking) return

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            _reading.value = SpeedReading(speedKmh = 0f, status = GpsStatus.DISABLED)
            return
        }

        _reading.value = _reading.value.copy(status = GpsStatus.SEARCHING)
        try {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                LOCATION_UPDATE_INTERVAL_MS,
                LOCATION_UPDATE_MIN_DISTANCE_M,
                locationListener
            )
            isTracking = true
        } catch (_: SecurityException) {
            _reading.value = SpeedReading(speedKmh = 0f, status = GpsStatus.PERMISSION_DENIED)
        } catch (_: IllegalArgumentException) {
            _reading.value = SpeedReading(speedKmh = 0f, status = GpsStatus.DISABLED)
        }
    }

    fun stop() {
        if (isTracking) {
            locationManager.removeUpdates(locationListener)
            isTracking = false
        }
        _reading.value = _reading.value.copy(speedKmh = 0f)
    }

    fun onWaitingForPermission() {
        _reading.value = SpeedReading(speedKmh = 0f, status = GpsStatus.WAITING_PERMISSION)
    }

    fun onPermissionDenied() {
        _reading.value = SpeedReading(speedKmh = 0f, status = GpsStatus.PERMISSION_DENIED)
    }
}
