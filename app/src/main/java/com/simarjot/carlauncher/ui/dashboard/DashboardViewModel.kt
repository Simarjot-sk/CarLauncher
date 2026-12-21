package com.simarjot.carlauncher.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.simarjot.carlauncher.core.location.GpsSpeedTracker
import com.simarjot.carlauncher.core.location.GpsStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * UI state rendered by [MainActivity].
 */
data class DashboardUiState(
    val speedKmh: Float = 0f,
    val gpsStatus: GpsStatus = GpsStatus.SEARCHING
)

/**
 * Coordinates dashboard speed updates.
 */
class DashboardViewModel(
    private val speedTracker: GpsSpeedTracker
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = speedTracker.reading
        .map { reading ->
            DashboardUiState(
                speedKmh = reading.speedKmh,
                gpsStatus = reading.status
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUiState()
        )

    fun onResume(hasLocationPermission: Boolean) {
        if (hasLocationPermission) {
            speedTracker.start()
        }
    }

    fun onPause() {
        speedTracker.stop()
    }

    fun onWaitingForLocationPermission() {
        speedTracker.onWaitingForPermission()
    }

    fun onLocationPermissionResult(fineLocationGranted: Boolean) {
        if (fineLocationGranted) {
            speedTracker.start()
        } else {
            speedTracker.onPermissionDenied()
        }
    }

    override fun onCleared() {
        speedTracker.stop()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                DashboardViewModel(
                    speedTracker = GpsSpeedTracker(app)
                )
            }
        }
    }
}
