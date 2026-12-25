package tr.nobet.tv.core

import org.junit.Assert.assertEquals
import org.junit.Test

class CatchUpTest {
    @Test fun speedsUpOnlyWhenBehind() {
        assertEquals(1f, CatchUp.speed(0, LatencyProfile.BALANCED))
        assertEquals(1f, CatchUp.speed(700, LatencyProfile.BALANCED))
        assertEquals(1.15f, CatchUp.speed(900, LatencyProfile.BALANCED))
        assertEquals(1.5f, CatchUp.speed(3_000, LatencyProfile.BALANCED))
        assertEquals(1.15f, CatchUp.speed(400, LatencyProfile.LOW))
        assertEquals(1f, CatchUp.speed(3_000, LatencyProfile.STABLE))
    }
}
