package de.blokus.network;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.network.server.NetworkManager;

/**
 * Tests the base URL construction and remote host switching in NetworkManager.
 *
 * @author sdyulger
 */
class NetworkManagerTest {

    /**
     * Resets the active server IP back to localhost after each test so other
     * tests are not affected by a changed host.
     */
    @AfterEach
    void resetHost() {
        NetworkManager.setRemoteHost("localhost");
    }

    /**
     * Verifies that the base URL contains localhost when the default host is set.
     */
    @Test
    void testGetBaseUrl_defaultsToLocalhost() {
        NetworkManager.setRemoteHost("localhost");

        String url = NetworkManager.getBaseUrl();

        assertNotNull(url);
        assertTrue(url.contains("localhost"));
    }

    /**
     * Verifies that setting a remote host updates the base URL to contain the
     * new IP and no longer contains localhost.
     */
    @Test
    void testSetRemoteHost_changesBaseUrl() {
        NetworkManager.setRemoteHost("192.168.1.42");

        String url = NetworkManager.getBaseUrl();

        assertNotNull(url);
        assertTrue(url.contains("192.168.1.42"));
        assertFalse(url.contains("localhost"));
    }
}