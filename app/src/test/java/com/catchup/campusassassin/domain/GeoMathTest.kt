package com.catchup.campusassassin.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class GeoMathTest {

    @Test
    fun `haversine returns zero for identical coordinates`() {
        val dist = GeoMath.haversineDistanceMeters(28.5450, 77.1926, 28.5450, 77.1926)
        assertEquals(0.0, dist, 1e-6)
    }

    @Test
    fun `haversine matches known 1 degree latitude distance`() {
        // 1 degree of latitude on a 6371 km sphere is ~111,195 m
        val dist = GeoMath.haversineDistanceMeters(0.0, 0.0, 1.0, 0.0)
        assertEquals(111_194.9, dist, 50.0)
    }

    @Test
    fun `bearing points north east south west accurately`() {
        assertEquals(0.0, GeoMath.initialBearingDegrees(28.5000, 77.2000, 28.5100, 77.2000), 0.5)
        assertEquals(90.0, GeoMath.initialBearingDegrees(0.0, 77.2000, 0.0, 77.2100), 0.5)
        assertEquals(180.0, GeoMath.initialBearingDegrees(28.5100, 77.2000, 28.5000, 77.2000), 0.5)
        assertEquals(270.0, GeoMath.initialBearingDegrees(0.0, 77.2100, 0.0, 77.2000), 0.5)
    }

    @Test
    fun `cardinal direction maps bearings properly`() {
        assertEquals("N", GeoMath.bearingToCardinal(0.0))
        assertEquals("N", GeoMath.bearingToCardinal(355.0))
        assertEquals("NE", GeoMath.bearingToCardinal(45.0))
        assertEquals("E", GeoMath.bearingToCardinal(90.0))
        assertEquals("SE", GeoMath.bearingToCardinal(135.0))
        assertEquals("S", GeoMath.bearingToCardinal(180.0))
        assertEquals("SW", GeoMath.bearingToCardinal(225.0))
        assertEquals("W", GeoMath.bearingToCardinal(270.0))
        assertEquals("NW", GeoMath.bearingToCardinal(315.0))
    }

    @Test
    fun `shortest angle delta handles 359 to 1 wraparound`() {
        assertEquals(2f, GeoMath.shortestAngleDelta(359f, 1f), 0.01f)
        assertEquals(-2f, GeoMath.shortestAngleDelta(1f, 359f), 0.01f)
    }

    @Test
    fun `formatDistance switches from meters to km at 1000m`() {
        assertEquals("120 m", GeoMath.formatDistance(120.4))
        assertEquals("1.45 km", GeoMath.formatDistance(1450.0))
    }
}
