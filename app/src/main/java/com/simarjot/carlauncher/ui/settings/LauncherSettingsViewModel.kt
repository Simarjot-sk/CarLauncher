package com.simarjot.carlauncher.ui.settings

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.simarjot.carlauncher.core.launcher.DefaultLauncherManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Version metadata for the installed launcher app.
 */
data class AppVersionInfo(
    val versionName: String,
    val versionCode: Long
)

/**
 * UI state for [LauncherSettingsActivity].
 */
data class LauncherSettingsUiState(
    val isDefaultLauncher: Boolean,
    val versionInfo: AppVersionInfo
)

/**
 * Exposes default-launcher status and app version metadata for Launcher Settings.
 */
class LauncherSettingsViewModel(
    private val defaultLauncherManager: DefaultLauncherManager,
    versionInfo: AppVersionInfo
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LauncherSettingsUiState(
            isDefaultLauncher = defaultLauncherManager.isDefaultLauncher(),
            versionInfo = versionInfo
        )
    )
    val uiState: StateFlow<LauncherSettingsUiState> = _uiState.asStateFlow()

    fun refreshDefaultLauncherStatus() {
        _uiState.update { state ->
            state.copy(isDefaultLauncher = defaultLauncherManager.isDefaultLauncher())
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                LauncherSettingsViewModel(
                    defaultLauncherManager = DefaultLauncherManager(app),
                    versionInfo = readAppVersion(app)
                )
            }
        }

        private fun readAppVersion(context: Context): AppVersionInfo {
            return try {
                val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getPackageInfo(
                        context.packageName,
                        PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(context.packageName, 0)
                }
                AppVersionInfo(
                    versionName = packageInfo.versionName ?: "1.0",
                    versionCode = PackageInfoCompat.getLongVersionCode(packageInfo)
                )
            } catch (_: Exception) {
                AppVersionInfo(versionName = "1.0", versionCode = 1L)
            }
        }
    }
}
