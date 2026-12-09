package com.nob.catchup

import org.junit.Assert.assertEquals
import org.junit.Test

class ZoneTest {
    @Test
    fun underOneHundredIsHot() {
        assertEquals(Zone.Hot, Zone.forDistance(0.0))
        assertEquals(Zone.Hot, Zone.forDistance(99.9))
    }

    @Test
    fun oneHundredToFiveHundredIsWarm() {
        assertEquals(Zone.Warm, Zone.forDistance(100.0))
        assertEquals(Zone.Warm, Zone.forDistance(361.0))
        assertEquals(Zone.Warm, Zone.forDistance(500.0))
    }

    @Test
    fun overFiveHundredIsCold() {
        assertEquals(Zone.Cold, Zone.forDistance(500.1))
        assertEquals(Zone.Cold, Zone.forDistance(25_000.0))
    }
}
