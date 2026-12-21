package com.simarjot.carlauncher.ui.dashboard

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.UserManager
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.simarjot.carlauncher.R
import com.simarjot.carlauncher.core.launcher.AppLauncher
import com.simarjot.carlauncher.core.location.GpsStatus
import com.simarjot.carlauncher.core.ui.ImmersiveActivity
import com.simarjot.carlauncher.databinding.ActivityMainBinding
import com.simarjot.carlauncher.ui.drawer.AppDrawerActivity
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Root home-launcher dashboard displaying clock, GPS speedometer, and quick dock actions.
 */
class MainActivity : ImmersiveActivity() {

    companion object {
        private const val PKG_CARPLAY = "com.shihab.diplay"
    }

    private lateinit var binding: ActivityMainBinding
    private val viewModel: DashboardViewModel by viewModels { DashboardViewModel.Factory }
    private val appLauncher by lazy { AppLauncher(this) }
    private var userUnlockedReceiver: BroadcastReceiver? = null
    private var pendingLocationPermissionRequest = false

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        viewModel.onLocationPermissionResult(fineGranted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Disable back gesture on root launcher screen
        onBackPressedDispatcher.addCallback(this) {
            // Intentionally empty: keep launcher active
        }

        setupListeners()
        observeUiState()

        if (!isUserUnlocked()) {
            registerUserUnlockedReceiver()
        }

        if (!hasLocationPermission()) {
            viewModel.onWaitingForLocationPermission()
            if (isUserUnlocked()) {
                requestLocationPermissions()
            } else {
                pendingLocationPermissionRequest = true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        syncLocationAccess()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onPause()
    }

    override fun onDestroy() {
        unregisterUserUnlockedReceiver()
        super.onDestroy()
    }

    private fun setupListeners() {
        binding.btnAllApps.setOnClickListener {
            if (!isUserUnlocked()) return@setOnClickListener
            startActivity(Intent(this, AppDrawerActivity::class.java))
        }
        binding.btnCarPlay.setOnClickListener {
            if (!isUserUnlocked()) return@setOnClickListener
            appLauncher.launch(PKG_CARPLAY, getString(R.string.dock_car_play))
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.tvSpeed.text = state.speedKmh.roundToInt().toString()
                    binding.speedArc.currentSpeed = state.speedKmh
                    binding.tvGpsStatus.setText(state.gpsStatus.toStringRes())
                }
            }
        }
    }

    private fun syncLocationAccess() {
        if (!isUserUnlocked()) return
        unregisterUserUnlockedReceiver()

        if (hasLocationPermission()) {
            pendingLocationPermissionRequest = false
            viewModel.onResume(true)
        } else if (pendingLocationPermissionRequest) {
            pendingLocationPermissionRequest = false
            requestLocationPermissions()
        }
    }

    private fun isUserUnlocked(): Boolean {
        val userManager = getSystemService(UserManager::class.java)
        return userManager?.isUserUnlocked != false
    }

    private fun registerUserUnlockedReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action != Intent.ACTION_USER_UNLOCKED) return
                unregisterUserUnlockedReceiver()
                if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    syncLocationAccess()
                }
            }
        }
        userUnlockedReceiver = receiver
        ContextCompat.registerReceiver(
            this,
            receiver,
            IntentFilter(Intent.ACTION_USER_UNLOCKED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        // Re-check in case unlock finished between the initial check and registration
        if (isUserUnlocked()) {
            unregisterUserUnlockedReceiver()
        }
    }

    private fun unregisterUserUnlockedReceiver() {
        userUnlockedReceiver?.let { receiver ->
            try {
                unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
            userUnlockedReceiver = null
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    @StringRes
    private fun GpsStatus.toStringRes(): Int = when (this) {
        GpsStatus.WAITING_PERMISSION -> R.string.gps_waiting_permission
        GpsStatus.PERMISSION_DENIED -> R.string.gps_permission_denied
        GpsStatus.DISABLED -> R.string.gps_disabled
        GpsStatus.SEARCHING -> R.string.gps_searching
        GpsStatus.CONNECTED -> R.string.gps_connected
    }
}
