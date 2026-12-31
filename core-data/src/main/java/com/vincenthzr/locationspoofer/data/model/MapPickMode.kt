package com.vincenthzr.locationspoofer.data.model

/** Map coordinate selection mode. CENTER preserves the historical default. */
enum class MapPickMode {
    CENTER,
    TAP;

    companion object {
        fun fromName(raw: String?): MapPickMode =
            entries.firstOrNull { it.name == raw } ?: CENTER
    }
}
