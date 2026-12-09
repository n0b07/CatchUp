package com.nob.catchup

import org.junit.Assert.assertEquals
import org.junit.Test

class MovingAverageTest {
    @Test
    fun firstPointIsItself() {
        val average = MovingAverage(4)
        assertEquals(LatLon(13.0, 74.0), average.add(LatLon(13.0, 74.0)))
    }

    @Test
    fun averagesThePointsSoFar() {
        val average = MovingAverage(4)
        average.add(LatLon(10.0, 70.0))
        val result = average.add(LatLon(12.0, 72.0))
        assertEquals(11.0, result.latitude, 1e-9)
        assertEquals(71.0, result.longitude, 1e-9)
    }

    @Test
    fun forgetsPointsOlderThanTheWindow() {
        val average = MovingAverage(2)
        average.add(LatLon(100.0, 100.0))
        average.add(LatLon(10.0, 10.0))
        val result = average.add(LatLon(20.0, 20.0))
        assertEquals(15.0, result.latitude, 1e-9)
        assertEquals(15.0, result.longitude, 1e-9)
    }
}
