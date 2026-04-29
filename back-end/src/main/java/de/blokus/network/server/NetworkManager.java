package de.blokus.network.server;

public class NetworkManager {
    private static String activeServerIp = "localhost"; // Default

    public static void startLocalServer() {
        // Runs ServerLauncher.java on 127.0.0.1:80
    }

    public static void convertToHost() {
        // Re-starts ServerLauncher.java on 0.0.0.0:80
    }

    public static void setRemoteHost(String ip) {
        activeServerIp = ip;
    }

    public static String getBaseUrl() {
        return "http://" + activeServerIp + ":80/api";
    }
}