package com.simarjot.carlauncher.data.model

import android.graphics.drawable.Drawable

/**
 * Destination launched when an item in the app drawer is tapped.
 */
sealed interface AppLaunchTarget {
    data class ExternalApp(val packageName: String) : AppLaunchTarget
    data object LauncherSettings : AppLaunchTarget
}

/**
 * Represents a launchable entry shown in the app drawer grid.
 */
data class AppInfo(
    val label: String,
    val target: AppLaunchTarget,
    val icon: Drawable
)
