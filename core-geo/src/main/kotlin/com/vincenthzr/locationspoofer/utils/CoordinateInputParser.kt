package com.vincenthzr.locationspoofer.utils

import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * Parses coordinates copied from common map apps, browsers, and location links.
 *
 * Supported forms:
 * - "latitude, longitude" (ASCII or full-width comma)
 * - Labeled decimal pairs (e.g. "lat: 39.9087, lng: 116.3975" or "纬度 39.9087, 经度 116.3975")
 * - Decimal degrees with N/S/E/W compass suffix (e.g. "39.9087°N, 116.3975°E")
 * - DMS degrees/minutes/seconds (e.g. "39°54'31.3\"N 116°23'51.0\"E")
 * - geo:latitude,longitude and geo:0,0?q=latitude,longitude
 * - Google Maps @latitude,longitude and !3d...!4d... URLs
 * - OpenStreetMap #map=zoom/latitude/longitude URLs
 * - URLs with lat/lng (or latitude/longitude) query parameters
 * - q, query, ll, center, destination, daddr, location query values (lat,lng)
 * - AMap position query parameter (lng,lat — swapped automatically to lat,lng)
 *
 * Coordinates are returned exactly as supplied. This parser does not guess or
 * silently convert between WGS-84, GCJ-02 and BD-09.
 */
object CoordinateInputParser {
    data class ParsedCoordinate(
        val latitude: Double,
        val longitude: Double,
        val source: Source
    )

    enum class Source {
        PLAIN_TEXT,
        GEO_URI,
        URL_PATH,
        URL_QUERY
    }

    private const val MAX_INPUT_LENGTH = 4096
    private val num = """([+-]?(?:\d+(?:\.\d*)?|\.\d+))"""
    private val unsignedNum = """(\d+(?:\.\d*)?|\.\d+)"""

    private val pairPattern = Regex("""^\s*$num\s*[,，]\s*$num\s*$""")
    private val labeledPairPattern = Regex(
        """^\s*(?:lat(?:itude)?|纬度)\s*[:：=]?\s*$num\s*[,，;\s]+\s*(?:lng|lon|longitude|经度)\s*[:：=]?\s*$num\s*$""",
        RegexOption.IGNORE_CASE
    )
    private val cardinalDecimalPattern = Regex(
        """^\s*$unsignedNum\s*°?\s*([NSns])\s*[,，;\s]+\s*$unsignedNum\s*°?\s*([EWew])\s*$"""
    )
    private val dmsPattern = Regex(
        """^\s*(\d{1,3})\s*°\s*(\d{1,2})\s*['′]\s*(\d{1,2}(?:\.\d+)?)\s*["″]?\s*([NSns])\s*[,，;\s]+\s*(\d{1,3})\s*°\s*(\d{1,2})\s*['′]\s*(\d{1,2}(?:\.\d+)?)\s*["″]?\s*([EWew])\s*$"""
    )
    private val atPattern = Regex("""@$num,\s*$num""")
    private val dataPattern = Regex("""!3d$num!4d$num""")
    private val osmHashPattern = Regex("""#map=\d+(?:\.\d+)?/$num/$num""")

    fun parse(input: String): ParsedCoordinate? {
        val value = input.trim()
        if (value.isEmpty() || value.length > MAX_INPUT_LENGTH) return null

        parsePair(value, Source.PLAIN_TEXT)?.let { return it }
        parseLabeledPair(value)?.let { return it }
        parseCardinalDecimal(value)?.let { return it }
        parseDms(value)?.let { return it }

        if (value.startsWith("geo:", ignoreCase = true)) {
            val body = value.substringAfter(':')
            val query = body.substringAfter('?', "")
            queryCoordinate(query)?.let { (lat, lng) ->
                return coordinate(lat, lng, Source.GEO_URI)
            }
            parsePair(body.substringBefore('?'), Source.GEO_URI)?.let { return it }
            return null
        }

        val withoutFragment = value.substringBefore('#')
        val query = withoutFragment.substringAfter('?', "")
        queryCoordinate(query)?.let { (lat, lng) ->
            return coordinate(lat, lng, Source.URL_QUERY)
        }

        osmHashPattern.find(value)?.let { match ->
            coordinate(match.groupValues[1], match.groupValues[2], Source.URL_PATH)?.let { return it }
        }
        dataPattern.find(value)?.let { match ->
            coordinate(match.groupValues[1], match.groupValues[2], Source.URL_PATH)?.let { return it }
        }
        atPattern.find(value)?.let { match ->
            coordinate(match.groupValues[1], match.groupValues[2], Source.URL_PATH)?.let { return it }
        }

        return null
    }

    private fun queryCoordinate(query: String): Pair<String, String>? {
        if (query.isBlank()) return null
        val parameters = query.split('&').mapNotNull { part ->
            val separator = part.indexOf('=')
            if (separator <= 0) return@mapNotNull null
            val key = decode(part.substring(0, separator)).lowercase()
            val value = decode(part.substring(separator + 1))
            key to value
        }.toMap()

        val latitude = parameters["lat"] ?: parameters["latitude"]
        val longitude = parameters["lng"] ?: parameters["lon"] ?: parameters["longitude"]
        if (latitude != null && longitude != null) return latitude to longitude

        listOf("q", "query", "ll", "center", "destination", "daddr", "location").forEach { key ->
            val candidate = parameters[key] ?: return@forEach
            val pair = pairPattern.matchEntire(candidate.trim()) ?: return@forEach
            return pair.groupValues[1] to pair.groupValues[2]
        }

        // AMap URI scheme uses "position=lng,lat" (longitude first)
        parameters["position"]?.let { candidate ->
            val pair = pairPattern.matchEntire(candidate.trim())
            if (pair != null) {
                return pair.groupValues[2] to pair.groupValues[1]
            }
        }
        return null
    }

    private fun parsePair(value: String, source: Source): ParsedCoordinate? {
        val match = pairPattern.matchEntire(value) ?: return null
        return coordinate(match.groupValues[1], match.groupValues[2], source)
    }

    private fun parseLabeledPair(value: String): ParsedCoordinate? {
        val match = labeledPairPattern.matchEntire(value) ?: return null
        return coordinate(match.groupValues[1], match.groupValues[2], Source.PLAIN_TEXT)
    }

    private fun parseCardinalDecimal(value: String): ParsedCoordinate? {
        val match = cardinalDecimalPattern.matchEntire(value) ?: return null
        val latMag = match.groupValues[1].toDoubleOrNull() ?: return null
        val latDir = match.groupValues[2].uppercase()
        val lngMag = match.groupValues[3].toDoubleOrNull() ?: return null
        val lngDir = match.groupValues[4].uppercase()
        val lat = if (latDir == "S") -latMag else latMag
        val lng = if (lngDir == "W") -lngMag else lngMag
        if (!lat.isFinite() || !lng.isFinite()) return null
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
        return ParsedCoordinate(lat, lng, Source.PLAIN_TEXT)
    }

    private fun parseDms(value: String): ParsedCoordinate? {
        val match = dmsPattern.matchEntire(value) ?: return null
        val lat = dmsToDecimal(
            match.groupValues[1],
            match.groupValues[2],
            match.groupValues[3],
            match.groupValues[4].uppercase() == "S"
        ) ?: return null
        val lng = dmsToDecimal(
            match.groupValues[5],
            match.groupValues[6],
            match.groupValues[7],
            match.groupValues[8].uppercase() == "W"
        ) ?: return null
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
        return ParsedCoordinate(lat, lng, Source.PLAIN_TEXT)
    }

    private fun dmsToDecimal(degText: String, minText: String, secText: String, negative: Boolean): Double? {
        val deg = degText.toDoubleOrNull() ?: return null
        val min = minText.toDoubleOrNull() ?: return null
        val sec = secText.toDoubleOrNull() ?: return null
        if (min !in 0.0..<60.0 || sec !in 0.0..<60.0) return null
        val mag = deg + min / 60.0 + sec / 3600.0
        if (!mag.isFinite()) return null
        return if (negative) -mag else mag
    }

    private fun coordinate(
        latitudeText: String,
        longitudeText: String,
        source: Source
    ): ParsedCoordinate? {
        val latitude = latitudeText.toDoubleOrNull() ?: return null
        val longitude = longitudeText.toDoubleOrNull() ?: return null
        if (!latitude.isFinite() || !longitude.isFinite()) return null
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null
        return ParsedCoordinate(latitude, longitude, source)
    }

    private fun decode(value: String): String = try {
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
    } catch (_: IllegalArgumentException) {
        value
    }
}
