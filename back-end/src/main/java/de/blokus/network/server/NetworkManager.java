package de.blokus.network.server;

import java.net.InetAddress;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages the server IP address and port used for all client-server communication.
 *
 * @author sdyulger
 */
public class NetworkManager {

    private static final Logger LOG = Logger.getLogger(NetworkManager.class.getName());

    private static String activeServerIp = "localhost";
    private static final int PORT = 8080;
    private static boolean serverRunning = false;

    /**
     * Starts the local Jetty server in a background thread if it is not already running.
     *
     * @author sdyulger
     */
    public static void startLocalServer() {
        if (serverRunning) return;

        new Thread(() -> {
            try {
                LOG.log(Level.INFO, "Starting background server on port: {0}", PORT);
                ServerLauncher.startServer("0.0.0.0", PORT);
                serverRunning = true;
            } catch (Exception e) {
                LOG.log(Level.SEVERE, "Failed to start local server", e);
            }
        }).start();
    }

    /**
     * Logs the host's local IP address so teammates know which address to connect to.
     *
     * @author sdyulger
     */
    public static void convertToHost() {
        LOG.info("Server listening on 0.0.0.0. You are the HOST!");
        LOG.log(Level.INFO,
                "Share this IP with your friends so they can connect: {0}",
                getMyIpAddress());
    }

    /**
     * Updates the target server IP so all subsequent requests go to the new host.
     *
     * @author sdyulger
     */
    public static void setRemoteHost(String ip) {
        activeServerIp = ip;
        LOG.log(Level.INFO, "Now targeting remote host at: {0}", activeServerIp);
    }

    /**
     * @author sdyulger
     */
    public static String getBaseUrl() {
        return "http://" + activeServerIp + ":" + PORT + "/api";
    }

    /**
     * Returns the local machine's IP address so it can be shared with teammates.
     *
     * @author sdyulger
     */
    public static String getMyIpAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "";
        }
    }
}