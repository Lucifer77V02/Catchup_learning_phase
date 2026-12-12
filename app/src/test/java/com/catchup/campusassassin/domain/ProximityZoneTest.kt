package com.catchup.campusassassin.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ProximityZoneTest {

    @Test
    fun `zone boundaries match Cold Warm Hot specification`() {
        assertEquals(ProximityZone.HOT, ProximityZone.fromDistanceMeters(0.0))
        assertEquals(ProximityZone.HOT, ProximityZone.fromDistanceMeters(99.9))
        assertEquals(ProximityZone.WARM, ProximityZone.fromDistanceMeters(100.0))
        assertEquals(ProximityZone.WARM, ProximityZone.fromDistanceMeters(250.0))
        assertEquals(ProximityZone.WARM, ProximityZone.fromDistanceMeters(500.0))
        assertEquals(ProximityZone.COLD, ProximityZone.fromDistanceMeters(500.1))
        assertEquals(ProximityZone.COLD, ProximityZone.fromDistanceMeters(1500.0))
    }
}
