package tr.nobet.tv.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetGuardTest {
    @Test fun onlyLocalAddresses() {
        for (a in listOf("127.0.0.1", "192.168.1.5", "10.1.2.3", "172.20.0.1", "169.254.1.1", "::1", "fe80::1%eth0", "fd12::3")) {
            assertTrue(a, NetGuard.isLocal(a))
        }
        for (a in listOf("8.8.8.8", "172.32.0.1", "2001:db8::1", "example.com", "", "192.168.1.5.evil.com")) {
            assertFalse(a, NetGuard.isLocal(a))
        }
    }

    @Test fun hostHeader() {
        assertTrue(NetGuard.hostAllowed("192.168.1.9:8080", 8080))
        assertTrue(NetGuard.hostAllowed("localhost:8080", 8080))
        assertTrue(NetGuard.hostAllowed("[fd00::2]:8080", 8080))
        assertFalse(NetGuard.hostAllowed("evil.com:8080", 8080))
        assertFalse(NetGuard.hostAllowed("192.168.1.9:9999", 8080))
        assertFalse(NetGuard.hostAllowed("8.8.8.8:8080", 8080))
        assertFalse(NetGuard.hostAllowed(null, 8080))
    }
}
