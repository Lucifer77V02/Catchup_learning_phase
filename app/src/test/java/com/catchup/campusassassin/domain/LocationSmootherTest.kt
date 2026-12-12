package com.catchup.campusassassin.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LocationSmootherTest {

    @Test
    fun `moving average smooths coordinates over sliding window`() {
        val smoother = MovingAverageLocationSmoother(windowSize = 3)

        val f1 = smoother.smooth(10.0, 20.0, 5f)
        assertEquals(10.0, f1.latitude, 1e-6)
        assertEquals(1, f1.sampleCount)

        val f2 = smoother.smooth(13.0, 23.0, 5f)
        assertEquals(11.5, f2.latitude, 1e-6)
        assertEquals(2, f2.sampleCount)

        val f3 = smoother.smooth(16.0, 26.0, 5f)
        assertEquals(13.0, f3.latitude, 1e-6)
        assertEquals(3, f3.sampleCount)

        // 4th fix evicts 10.0, leaving (13 + 16 + 19) / 3 = 16.0
        val f4 = smoother.smooth(19.0, 29.0, 4f)
        assertEquals(16.0, f4.latitude, 1e-6)
        assertEquals(26.0, f4.longitude, 1e-6)
        assertEquals(3, f4.sampleCount)
    }

    @Test
    fun `reset clears window history`() {
        val smoother = MovingAverageLocationSmoother(windowSize = 5)
        smoother.smooth(10.0, 20.0, 5f)
        smoother.reset()
        val afterReset = smoother.smooth(50.0, 60.0, 3f)
        assertEquals(50.0, afterReset.latitude, 1e-6)
        assertEquals(1, afterReset.sampleCount)
    }
}
