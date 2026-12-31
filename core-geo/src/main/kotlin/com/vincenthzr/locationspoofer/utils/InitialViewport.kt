package com.vincenthzr.locationspoofer.utils

/**
 * 首帧地图视野决策。纯 Kotlin 实现，便于 JVM 单元测试。
 * Reject invalid coordinates and zoom values; do not infer a user's region.
 */
object InitialViewport {
    const val FALLBACK_ZOOM = 13f
    const val MIN_SANE_ZOOM = 3f
    const val MAX_SANE_ZOOM = 20f
    const val MAX_ABS_LATITUDE = 85.0

    data class Camera(
        val lat: Double,
        val lng: Double,
        val zoom: Float,
        val hasPosition: Boolean
    )

    fun decide(
        savedLat: String?,
        savedLng: String?,
        savedZoom: Float?,
        fallbackLat: Double = 39.9042,
        fallbackLng: Double = 116.4074
    ): Camera {
        val zoom = sanitizeZoom(savedZoom) ?: FALLBACK_ZOOM
        val lat = savedLat?.trim()?.toDoubleOrNull()
        val lng = savedLng?.trim()?.toDoubleOrNull()
        if (lat != null && lng != null && isValidCoordinate(lat, lng)) {
            return Camera(lat, lng, zoom, hasPosition = true)
        }
        val safeLat = if (fallbackLat.isFinite() && kotlin.math.abs(fallbackLat) <= MAX_ABS_LATITUDE) fallbackLat else 0.0
        val safeLng = if (fallbackLng.isFinite()) ((fallbackLng + 540.0) % 360.0) - 180.0 else 0.0
        return Camera(safeLat, safeLng, zoom, hasPosition = false)
    }

    fun sanitizeZoom(zoom: Float?): Float? =
        zoom?.takeIf { it.isFinite() && it in MIN_SANE_ZOOM..MAX_SANE_ZOOM }

    fun isValidCoordinate(lat: Double, lng: Double): Boolean {
        if (!lat.isFinite() || !lng.isFinite()) return false
        if (kotlin.math.abs(lat) > MAX_ABS_LATITUDE || lng !in -180.0..180.0) return false
        return !(lat == 0.0 && lng == 0.0)
    }
}
