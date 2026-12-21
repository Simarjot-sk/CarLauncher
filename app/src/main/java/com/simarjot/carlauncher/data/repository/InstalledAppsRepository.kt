package com.simarjot.carlauncher.data.repository

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.simarjot.carlauncher.R
import com.simarjot.carlauncher.data.model.AppInfo
import com.simarjot.carlauncher.data.model.AppLaunchTarget
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads launchable applications from the device [android.content.pm.PackageManager]
 * along with built-in launcher tools such as Launcher Settings.
 */
class InstalledAppsRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val ownPackageName = appContext.packageName

    suspend fun getLaunchableApps(): List<AppInfo> = withContext(ioDispatcher) {
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val externalApps = packageManager.queryIntentActivities(mainIntent, 0)
            .asSequence()
            .filter { it.activityInfo.packageName != ownPackageName }
            .map { resolveInfo ->
                AppInfo(
                    label = resolveInfo.loadLabel(packageManager).toString(),
                    target = AppLaunchTarget.ExternalApp(resolveInfo.activityInfo.packageName),
                    icon = resolveInfo.loadIcon(packageManager)
                )
            }

        val builtInEntries = listOfNotNull(createLauncherSettingsEntry())

        (externalApps + builtInEntries)
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun createLauncherSettingsEntry(): AppInfo? {
        val icon = ContextCompat.getDrawable(appContext, R.drawable.ic_app_launcher_settings)
            ?: return null
        return AppInfo(
            label = appContext.getString(R.string.launcher_settings_title),
            target = AppLaunchTarget.LauncherSettings,
            icon = icon
        )
    }
}
