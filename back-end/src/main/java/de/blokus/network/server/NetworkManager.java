package de.blokus.network.server;

import java.net.InetAddress;

public class NetworkManager {
    private static String activeServerIp = "localhost"; 
    private static final int PORT = 8080; // Or 8080 if 80 gives you Admin trouble
    private static boolean serverRunning = false;


    public static void startLocalServer() {
        if (serverRunning) return;

        new Thread(() -> {
            try {
                System.out.println("Starting background server on port: " + PORT);
                ServerLauncher.startServer("0.0.0.0", PORT);
                serverRunning = true;
            } catch (Exception e) {
                System.err.println("Failed to start local server: " + e.getMessage());
            }
        }).start();
    }

    public static void convertToHost() {
       System.out.println("Server listening on 0.0.0.0. You are the HOST!");
       System.out.println("Share this IP with your friends so they can connect: " + getMyIpAddress());
    }

    public static void setRemoteHost(String ip) {
        activeServerIp = ip;
        System.out.println("Now targeting remote host at: " + activeServerIp);
    }

    public static String getBaseUrl() {
        return "http://" + activeServerIp + ":" + PORT + "/api";
    }

    // Helper to help you find your IP to give to teammates
    public static String getMyIpAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }
}