package com.vincenthzr.locationspoofer.utils

/** Launcher alias icon preference. Keep values stable in SharedPreferences. */
object AppIconStyle {
    const val LIGHT = "light"
    const val DARK = "dark"

    fun all(): List<String> = listOf(LIGHT, DARK)

    fun normalize(raw: String?): String =
        if (raw != null && raw in all()) raw else LIGHT
}
