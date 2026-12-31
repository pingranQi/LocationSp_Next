package com.vincenthzr.locationspoofer.ui.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.vincenthzr.locationspoofer.utils.AppIconStyle

/** Switch the enabled launcher alias without killing the running application process. */
object LauncherIconSwitcher {
    private const val ALIAS_LIGHT = "com.vincenthzr.locationspoofer.MainActivity"
    private const val ALIAS_DARK = "com.vincenthzr.locationspoofer.MainActivityDark"

    fun apply(context: Context, style: String): Boolean {
        val target = if (AppIconStyle.normalize(style) == AppIconStyle.DARK) ALIAS_DARK else ALIAS_LIGHT
        val other = if (target == ALIAS_LIGHT) ALIAS_DARK else ALIAS_LIGHT
        val manager = context.packageManager
        return try {
            manager.setComponentEnabledSetting(
                ComponentName(context.packageName, target),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            manager.setComponentEnabledSetting(
                ComponentName(context.packageName, other),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            true
        } catch (_: Exception) {
            false
        }
    }
}
