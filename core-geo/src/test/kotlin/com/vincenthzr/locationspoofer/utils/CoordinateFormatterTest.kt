package com.vincenthzr.locationspoofer.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinateFormatterTest {
    @Test
    fun formatsAndRoundTripsDecimalDmsAndUrls() {
        val lat = 39.9087
        val lng = 116.3975

        assertEquals("39.908700, 116.397500", CoordinateFormatter.toDecimal(lat, lng))

        val dms = CoordinateFormatter.toDms(lat, lng)
        val parsedDms = CoordinateInputParser.parse(dms)
        assertEquals(lat, parsedDms?.latitude ?: Double.NaN, 1e-4)
        assertEquals(lng, parsedDms?.longitude ?: Double.NaN, 1e-4)

        val geo = CoordinateFormatter.toGeoUri(lat, lng)
        val parsedGeo = CoordinateInputParser.parse(geo)
        assertEquals(lat, parsedGeo?.latitude ?: Double.NaN, 1e-6)
        assertEquals(lng, parsedGeo?.longitude ?: Double.NaN, 1e-6)

        val amap = CoordinateFormatter.toAmapUrl(lat, lng)
        assertTrue(amap.contains("position=116.397500,39.908700"))
        val parsedAmap = CoordinateInputParser.parse(amap)
        assertEquals(lat, parsedAmap?.latitude ?: Double.NaN, 1e-6)
        assertEquals(lng, parsedAmap?.longitude ?: Double.NaN, 1e-6)

        val osm = CoordinateFormatter.toOpenStreetMapUrl(lat, lng, 17)
        assertEquals("https://www.openstreetmap.org/#map=17/39.908700/116.397500", osm)
        val parsedOsm = CoordinateInputParser.parse(osm)
        assertEquals(lat, parsedOsm?.latitude ?: Double.NaN, 1e-6)
        assertEquals(lng, parsedOsm?.longitude ?: Double.NaN, 1e-6)
    }

    @Test
    fun formatsSouthAndWestWithCorrectCardinals() {
        val dms = CoordinateFormatter.toDms(-33.8688, -70.6660)
        assertTrue(dms.contains("S"))
        assertTrue(dms.contains("W"))
    }
}
