package tr.nobet.tv.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamTest {
    @Test fun backoffFollowsTheTableWithSmallJitter() {
        val expected = listOf(1, 2, 5, 10, 30, 30, 30)
        expected.forEachIndexed { attempt, seconds ->
            repeat(50) {
                val ms = Backoff.delayMs(attempt)
                assertTrue("$attempt $ms", ms in seconds * 1000L..seconds * 1100L)
            }
        }
        assertTrue(Backoff.delayMs(0, authFailure = true) >= 60_000)
        assertTrue(Backoff.delayMs(100, authFailure = true) <= 660_000)
    }

    @Test fun retriesForeverAfterFailures() {
        val s = StreamSupervisor(LatencyProfile.BALANCED)
        var now = 0L
        s.start(now)
        repeat(20) {
            s.onFailure(now, StreamError.UNREACHABLE)
            assertFalse(s.tick(now + 500, 0))
            now += 40_000
            assertTrue(s.tick(now, 0))
            assertEquals(StreamState.CONNECTING, s.state)
        }
        assertEquals(20, s.reconnects)
    }

    @Test fun detectsConnectTimeoutAndFreeze() {
        val s = StreamSupervisor(LatencyProfile.LOW)
        s.start(0)
        s.tick(StreamSupervisor.CONNECT_TIMEOUT_MS, 0)
        assertEquals(StreamError.UNREACHABLE, s.error)

        assertTrue(s.tick(60_000, 0))
        s.onFirstFrame(61_000)
        assertFalse(s.tick(62_000, 10))
        s.tick(66_000, 10)
        assertEquals(StreamState.PLAYING, s.state)
        s.tick(67_000, 10)
        assertEquals(StreamError.FROZEN, s.error)
    }

    @Test fun authFailureIsNotHurriedByNetworkRecovery() {
        val auth = StreamSupervisor(LatencyProfile.BALANCED)
        auth.start(0)
        auth.onFailure(0, StreamError.AUTH)
        auth.onNetworkAvailable(1_000)
        assertFalse(auth.tick(2_000, 0))

        val net = StreamSupervisor(LatencyProfile.BALANCED)
        net.start(0)
        net.onFailure(0, StreamError.UNREACHABLE)
        net.onNetworkAvailable(100)
        assertTrue(net.tick(100, 0))
    }
}
