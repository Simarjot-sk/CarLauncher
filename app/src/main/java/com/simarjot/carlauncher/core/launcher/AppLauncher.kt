package com.simarjot.carlauncher.core.launcher

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import com.simarjot.carlauncher.R

/**
 * Launches external applications safely and notifies the user if the package
 * cannot be resolved or started.
 */
class AppLauncher(private val context: Context) {

    fun launch(
        packageName: String,
        label: String,
        @StringRes failureMessageRes: Int = R.string.error_app_not_installed
    ) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            Toast.makeText(
                context,
                context.getString(failureMessageRes, label),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
