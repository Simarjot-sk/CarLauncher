package com.simarjot.carlauncher.core.launcher

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import com.simarjot.carlauncher.R

/**
 * Manages default HOME launcher status, prompting to set this app as default
 * or guiding the user back to the device's original launcher.
 */
class DefaultLauncherManager(private val context: Context) {

    fun isDefaultLauncher(): Boolean {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = context.packageManager.resolveActivity(
            homeIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openDefaultLauncherPrompt(
        launcherContext: Context,
        roleRequestLauncher: ActivityResultLauncher<Intent>
    ) {
        if (isDefaultLauncher()) {
            Toast.makeText(
                launcherContext,
                R.string.launcher_settings_already_default,
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Tier 1: Android 10+ (API 29+) native RoleManager dialog (requires result-based launch)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = launcherContext.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                try {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                    roleRequestLauncher.launch(intent)
                    return
                } catch (_: Exception) {
                    // Fall through to Home settings if RoleManager UI is unavailable
                }
            }
        }

        openHomeSettingsFallback(launcherContext)
    }

    fun removeDefaultLauncher(launcherContext: Context) {
        if (!isDefaultLauncher()) {
            Toast.makeText(
                launcherContext,
                R.string.launcher_settings_not_default_toast,
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Legacy Android 8.1/9 support: clears preferred HOME activity binding when allowed
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            try {
                @Suppress("DEPRECATION")
                context.packageManager.clearPackagePreferredActivities(context.packageName)
            } catch (_: Exception) {
                // Ignore and fall back to system Home settings
            }
        }

        if (tryStartActivity(launcherContext, Intent(Settings.ACTION_HOME_SETTINGS))) {
            Toast.makeText(
                launcherContext,
                R.string.launcher_settings_remove_hint,
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val appDetailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        if (tryStartActivity(launcherContext, appDetailsIntent)) {
            Toast.makeText(
                launcherContext,
                R.string.launcher_settings_clear_defaults_hint,
                Toast.LENGTH_LONG
            ).show()
            return
        }

        openGeneralSettingsFallback(launcherContext)
    }

    fun openHomeSettingsFallback(launcherContext: Context) {
        // Tier 2: Direct "Home app" settings screen (works on Android 8.1/9.0 head units)
        if (tryStartActivity(launcherContext, Intent(Settings.ACTION_HOME_SETTINGS))) {
            return
        }

        openGeneralSettingsFallback(launcherContext)
    }

    private fun openGeneralSettingsFallback(launcherContext: Context) {
        // Tier 3: Fallback to general Settings with user guidance
        if (tryStartActivity(launcherContext, Intent(Settings.ACTION_SETTINGS))) {
            Toast.makeText(
                launcherContext,
                R.string.settings_default_home_hint,
                Toast.LENGTH_LONG
            ).show()
        } else {
            Toast.makeText(
                launcherContext,
                R.string.error_unable_to_open_settings,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun tryStartActivity(launcherContext: Context, intent: Intent): Boolean {
        return try {
            launcherContext.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
