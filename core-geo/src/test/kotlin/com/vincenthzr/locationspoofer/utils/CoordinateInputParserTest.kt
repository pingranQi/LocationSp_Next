package com.vincenthzr.locationspoofer.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoordinateInputParserTest {
    @Test
    fun parsesPlainCoordinatePair() {
        val result = CoordinateInputParser.parse(" 39.9087, 116.3975 ")
        assertEquals(39.9087, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(116.3975, result?.longitude ?: Double.NaN, 1e-9)
        assertEquals(CoordinateInputParser.Source.PLAIN_TEXT, result?.source)
    }

    @Test
    fun parsesChineseComma() {
        val result = CoordinateInputParser.parse("31.2304，121.4737")
        assertEquals(31.2304, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(121.4737, result?.longitude ?: Double.NaN, 1e-9)
    }

    @Test
    fun parsesLabeledChineseAndEnglishPairs() {
        val zh = CoordinateInputParser.parse("纬度：39.9087，经度：116.3975")
        assertEquals(39.9087, zh?.latitude ?: Double.NaN, 1e-9)
        assertEquals(116.3975, zh?.longitude ?: Double.NaN, 1e-9)

        val en = CoordinateInputParser.parse("lat: 35.6762, lng: 139.6503")
        assertEquals(35.6762, en?.latitude ?: Double.NaN, 1e-9)
        assertEquals(139.6503, en?.longitude ?: Double.NaN, 1e-9)
    }

    @Test
    fun parsesCardinalDecimalCoordinates() {
        val result = CoordinateInputParser.parse("33.8688°S, 151.2093°E")
        assertEquals(-33.8688, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(151.2093, result?.longitude ?: Double.NaN, 1e-9)
    }

    @Test
    fun parsesDmsCoordinates() {
        val result = CoordinateInputParser.parse("39°54'31.32\"N 116°23'51.00\"E")
        assertEquals(39.9087, result?.latitude ?: Double.NaN, 1e-4)
        assertEquals(116.3975, result?.longitude ?: Double.NaN, 1e-4)

        val southWest = CoordinateInputParser.parse("33°52′07.7″S, 70°39′57.6″W")
        assertEquals(-33.8688, southWest?.latitude ?: Double.NaN, 1e-4)
        assertEquals(-70.6660, southWest?.longitude ?: Double.NaN, 1e-4)
    }

    @Test
    fun rejectsOutOfRangeDms() {
        assertNull(CoordinateInputParser.parse("39°60'10\"N 116°23'51\"E"))
        assertNull(CoordinateInputParser.parse("39°54'61\"N 116°23'51\"E"))
    }

    @Test
    fun parsesGeoUriAndPrefersSearchCoordinate() {
        val result = CoordinateInputParser.parse("geo:0,0?q=22.5431%2C114.0579")
        assertEquals(22.5431, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(114.0579, result?.longitude ?: Double.NaN, 1e-9)
        assertEquals(CoordinateInputParser.Source.GEO_URI, result?.source)
    }

    @Test
    fun parsesLatLngQueryParameters() {
        val result = CoordinateInputParser.parse("https://maps.example/?lat=30.5728&lng=104.0668")
        assertEquals(30.5728, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(104.0668, result?.longitude ?: Double.NaN, 1e-9)
        assertEquals(CoordinateInputParser.Source.URL_QUERY, result?.source)
    }

    @Test
    fun parsesAmapPositionLngLatOrder() {
        val result = CoordinateInputParser.parse("https://uri.amap.com/marker?position=116.3975,39.9087")
        assertEquals(39.9087, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(116.3975, result?.longitude ?: Double.NaN, 1e-9)
        assertEquals(CoordinateInputParser.Source.URL_QUERY, result?.source)
    }

    @Test
    fun parsesBaiduLocationParam() {
        val result = CoordinateInputParser.parse("https://api.map.baidu.com/marker?location=39.9087,116.3975")
        assertEquals(39.9087, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(116.3975, result?.longitude ?: Double.NaN, 1e-9)
    }

    @Test
    fun parsesOpenStreetMapHashFragment() {
        val result = CoordinateInputParser.parse("https://www.openstreetmap.org/#map=16/35.6762/139.6503")
        assertEquals(35.6762, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(139.6503, result?.longitude ?: Double.NaN, 1e-9)
        assertEquals(CoordinateInputParser.Source.URL_PATH, result?.source)
    }

    @Test
    fun parsesGoogleMapsAtPath() {
        val result = CoordinateInputParser.parse("https://www.google.com/maps/@37.422,-122.084,15z")
        assertEquals(37.422, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(-122.084, result?.longitude ?: Double.NaN, 1e-9)
        assertEquals(CoordinateInputParser.Source.URL_PATH, result?.source)
    }

    @Test
    fun parsesGoogleMapsPlaceDataCoordinates() {
        val result = CoordinateInputParser.parse("https://www.google.com/maps/place/X/data=!3d45.8038!4d126.5349")
        assertEquals(45.8038, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(126.5349, result?.longitude ?: Double.NaN, 1e-9)
    }

    @Test
    fun parsesQueryPairAndEncodedComma() {
        val result = CoordinateInputParser.parse("https://maps.example/?q=30.1%2C120.2")
        assertEquals(30.1, result?.latitude ?: Double.NaN, 1e-9)
        assertEquals(120.2, result?.longitude ?: Double.NaN, 1e-9)
    }

    @Test
    fun rejectsMalformedAndOutOfRangeInputs() {
        listOf(
            "",
            "not a coordinate",
            "91,0",
            "0,181",
            "NaN,120",
            "Infinity,120",
            "1,2,3",
            "https://maps.example/?lat=abc&lng=120"
        ).forEach { assertNull("input=$it", CoordinateInputParser.parse(it)) }
    }

    @Test
    fun rejectsOversizedInput() {
        assertNull(CoordinateInputParser.parse("1,2" + "x".repeat(5000)))
    }
}
