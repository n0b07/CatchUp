package com.nob.catchup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeadingSmootherTest {
    @Test
    fun firstReadingIsItself() {
        assertEquals(90f, HeadingSmoother(0.15).add(90f), 1e-3f)
    }

    @Test
    fun movesOnlyPartWayTowardsANewReading() {
        val smoother = HeadingSmoother(0.2)
        smoother.add(0f)
        val result = smoother.add(90f)
        assertTrue(result > 0f && result < 45f)
    }

    @Test
    fun crossingNorthDoesNotSwingThroughSouth() {
        val smoother = HeadingSmoother(0.5)
        smoother.add(350f)
        val result = smoother.add(10f)
        assertTrue(result < 1f || result > 359f)
    }

    @Test
    fun angleDifferenceTakesTheShortWayRound() {
        assertEquals(5f, angleDifference(90f, 95f), 1e-3f)
        assertEquals(20f, angleDifference(350f, 10f), 1e-3f)
        assertEquals(20f, angleDifference(10f, 350f), 1e-3f)
        assertEquals(180f, angleDifference(0f, 180f), 1e-3f)
    }
}
