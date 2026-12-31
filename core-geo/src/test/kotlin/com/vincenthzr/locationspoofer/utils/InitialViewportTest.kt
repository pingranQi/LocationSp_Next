package com.vincenthzr.locationspoofer.utils

import org.junit.Assert.*
import org.junit.Test

class InitialViewportTest {
    @Test fun validSavedPositionIsPreserved() {
        val c = InitialViewport.decide("22.817", "108.366", 16.5f)
        assertEquals(22.817, c.lat, 1e-9)
        assertEquals(108.366, c.lng, 1e-9)
        assertEquals(16.5f, c.zoom, 1e-6f)
        assertTrue(c.hasPosition)
    }

    @Test fun invalidOrMissingPositionUsesFallback() {
        listOf(null, "", "NaN", "86.0", "0").forEach { lat ->
            val c = InitialViewport.decide(lat, "0", null)
            assertFalse(c.hasPosition)
            assertEquals(InitialViewport.FALLBACK_ZOOM, c.zoom, 1e-6f)
        }
    }

    @Test fun rejectsInvalidZoomAndCoordinates() {
        listOf(null, 0f, 22f, Float.NaN, Float.POSITIVE_INFINITY).forEach {
            assertNull(InitialViewport.sanitizeZoom(it))
        }
        assertFalse(InitialViewport.isValidCoordinate(0.0, 0.0))
        assertFalse(InitialViewport.isValidCoordinate(86.0, 0.0))
        assertFalse(InitialViewport.isValidCoordinate(0.0, 181.0))
        assertTrue(InitialViewport.isValidCoordinate(-33.8688, 151.2093))
        assertTrue(InitialViewport.isValidCoordinate(40.7128, -74.0060))
    }
}
