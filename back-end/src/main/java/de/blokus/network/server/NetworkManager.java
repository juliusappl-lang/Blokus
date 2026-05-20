package de.blokus.network.server;

import java.net.InetAddress;
import java.util.logging.Level;
import java.util.logging.Logger;

public class NetworkManager {

    private static final Logger LOG = Logger.getLogger(NetworkManager.class.getName());

    private static String activeServerIp = "localhost";
    private static final int PORT = 8080; // Or 8080 if 80 gives you Admin trouble
    private static boolean serverRunning = false;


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

    public static void convertToHost() {
        LOG.info("Server listening on 0.0.0.0. You are the HOST!");
        LOG.log(Level.INFO,
                "Share this IP with your friends so they can connect: {0}",
                getMyIpAddress());
    }

    public static void setRemoteHost(String ip) {
        activeServerIp = ip;
        LOG.log(Level.INFO, "Now targeting remote host at: {0}", activeServerIp);
    }

    public static String getBaseUrl() {
        return "http://" + activeServerIp + ":" + PORT + "/api";
    }

    // Helper to help you find your IP to give to teammates
    public static String getMyIpAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "";
        }
    }
}