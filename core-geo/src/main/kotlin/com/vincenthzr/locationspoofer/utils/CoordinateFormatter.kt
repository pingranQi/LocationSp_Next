package com.vincenthzr.locationspoofer.utils

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

/**
 * Formats validated WGS-84/GCJ-02/BD-09 coordinates into human-readable text and shareable map URIs.
 * Does not perform any datum conversion.
 */
object CoordinateFormatter {
    fun toDecimal(lat: Double, lng: Double, decimals: Int = 6): String {
        val precision = decimals.coerceIn(0, 10)
        return String.format(Locale.US, "%.${precision}f, %.${precision}f", lat, lng)
    }

    fun toDms(lat: Double, lng: Double): String {
        return "${formatDmsAxis(lat, if (lat < 0) 'S' else 'N')}, ${formatDmsAxis(lng, if (lng < 0) 'W' else 'E')}"
    }

    fun toGeoUri(lat: Double, lng: Double, label: String? = null): String {
        val coord = toDecimal(lat, lng, 6).replace(" ", "")
        return if (label.isNullOrBlank()) {
            "geo:$coord?q=$coord"
        } else {
            val encoded = java.net.URLEncoder.encode(label.trim(), java.nio.charset.StandardCharsets.UTF_8.name())
            "geo:0,0?q=$coord($encoded)"
        }
    }

    fun toGoogleMapsUrl(lat: Double, lng: Double): String {
        val coord = toDecimal(lat, lng, 6).replace(" ", "")
        return "https://www.google.com/maps/search/?api=1&query=$coord"
    }

    fun toAmapUrl(lat: Double, lng: Double, name: String? = null): String {
        val latStr = String.format(Locale.US, "%.6f", lat)
        val lngStr = String.format(Locale.US, "%.6f", lng)
        val base = "https://uri.amap.com/marker?position=$lngStr,$latStr"
        return if (name.isNullOrBlank()) base
        else "$base&name=${java.net.URLEncoder.encode(name.trim(), java.nio.charset.StandardCharsets.UTF_8.name())}"
    }

    fun toOpenStreetMapUrl(lat: Double, lng: Double, zoom: Int = 16): String {
        val z = zoom.coerceIn(1, 19)
        return String.format(Locale.US, "https://www.openstreetmap.org/#map=%d/%.6f/%.6f", z, lat, lng)
    }

    private fun formatDmsAxis(value: Double, cardinal: Char): String {
        val absVal = abs(value)
        var degrees = floor(absVal).toInt()
        val minutesFull = (absVal - degrees) * 60.0
        var minutes = floor(minutesFull).toInt()
        var seconds = (minutesFull - minutes) * 60.0
        if (seconds >= 59.995) {
            seconds = 0.0
            minutes += 1
        }
        if (minutes >= 60) {
            minutes = 0
            degrees += 1
        }
        return String.format(Locale.US, "%d°%02d'%05.2f\"%c", degrees, minutes, seconds, cardinal)
    }
}
