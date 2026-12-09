package com.nob.catchup

import org.junit.Assert.assertEquals
import org.junit.Test

class GeoMathTest {
    @Test
    fun oneDegreeOfLatitudeIsAbout111Km() {
        assertEquals(111_195.0, GeoMath.distanceMeters(0.0, 0.0, 1.0, 0.0), 1.0)
    }

    @Test
    fun samePlaceIsZeroMetres() {
        assertEquals(0.0, GeoMath.distanceMeters(13.0, 74.8, 13.0, 74.8), 1e-6)
    }

    @Test
    fun bearingsPointTheRightWay() {
        assertEquals(0.0, GeoMath.bearingDegrees(0.0, 0.0, 1.0, 0.0), 1e-6)
        assertEquals(90.0, GeoMath.bearingDegrees(0.0, 0.0, 0.0, 1.0), 1e-6)
        assertEquals(180.0, GeoMath.bearingDegrees(1.0, 0.0, 0.0, 0.0), 1e-6)
        assertEquals(270.0, GeoMath.bearingDegrees(0.0, 1.0, 0.0, 0.0), 1e-6)
    }

    @Test
    fun compassNames() {
        assertEquals("N", GeoMath.compassDirection(0.0))
        assertEquals("N", GeoMath.compassDirection(350.0))
        assertEquals("NE", GeoMath.compassDirection(45.0))
        assertEquals("SW", GeoMath.compassDirection(225.0))
    }
}
