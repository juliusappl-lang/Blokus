//@author sdyulger
package de.blokus.network;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.network.server.NetworkManager;

class NetworkManagerTest {

    @AfterEach
    void resetHost() {
        NetworkManager.setRemoteHost("localhost");
    }

    @Test
    void testGetBaseUrl_defaultsToLocalhost() {
        NetworkManager.setRemoteHost("localhost");

        String url = NetworkManager.getBaseUrl();

        assertNotNull(url);
        assertTrue(url.contains("localhost"));
    }

    @Test
    void testSetRemoteHost_changesBaseUrl() {
        NetworkManager.setRemoteHost("192.168.1.42");

        String url = NetworkManager.getBaseUrl();

        assertNotNull(url);
        assertTrue(url.contains("192.168.1.42"));
        assertFalse(url.contains("localhost"));
    }
}