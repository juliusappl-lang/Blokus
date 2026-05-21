package de.blokus.gui.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles UDP broadcast and listening for LAN lobby discovery.
 *
 * @author sdyulger
 */
public final class LobbyDiscoveryService {

    private static final Logger LOG = Logger.getLogger(LobbyDiscoveryService.class.getName());

    private static final int DISCOVERY_PORT = 9999;
    private static final int SERVER_PORT = 8080;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static volatile boolean broadcasting = false;
    private static volatile boolean listening = false;

    /**
     * @author sdyulger
     */
    public record DiscoveryMessage(String type, String code, String host, int port) {}

    /**
     * Callback interface invoked when a lobby broadcast is received on the local network.
     *
     * @author sdyulger
     */
    public interface LobbyFoundHandler {
        void onLobbyFound(String lobbyCode, String hostIp, int serverPort);
    }

    /**
     * @author sdyulger
     */
    private LobbyDiscoveryService() {}

    /**
     * Starts broadcasting the given lobby code over UDP on a background thread.
     * Does nothing if a broadcast is already running.
     *
     * @author sdyulger
     */
    public static void startBroadcastingLobby(String lobbyCode) {
        if (broadcasting) return;
        broadcasting = true;

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setBroadcast(true);

                while (broadcasting) {
                    String hostIp = getLocalIpAddress();
                    DiscoveryMessage message = new DiscoveryMessage(
                            "BLOKUS_LOBBY",
                            lobbyCode.trim().toUpperCase(),
                            hostIp,
                            SERVER_PORT
                    );

                    byte[] data = MAPPER.writeValueAsString(message).getBytes(StandardCharsets.UTF_8);

                    for (InetAddress target : getBroadcastTargets()) {
                        DatagramPacket packet = new DatagramPacket(
                                data,
                                data.length,
                                target,
                                DISCOVERY_PORT
                        );
                        socket.send(packet);
                    }

                    Thread.sleep(1500);
                }
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Lobby discovery broadcast failed", e);
            }
        }, "blokus-lobby-broadcast").start();
    }

    /**
     * Stops the active lobby broadcast.
     *
     * @author sdyulger
     */
    public static void stopBroadcastingLobby() {
        broadcasting = false;
    }

    /**
     * Starts listening for lobby broadcasts on the LAN and notifies the handler
     * when one is found. Does nothing if a listener is already running.
     *
     * @author sdyulger
     */
    public static void startListeningForLobbies(LobbyFoundHandler handler) {
        if (listening) return;
        listening = true;

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(null)) {
                socket.setReuseAddress(true);
                socket.bind(new InetSocketAddress(DISCOVERY_PORT));
                socket.setSoTimeout(1000);

                byte[] buffer = new byte[1024];

                while (listening) {
                    try {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);

                        String json = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                        DiscoveryMessage message = MAPPER.readValue(json, DiscoveryMessage.class);

                        if (!"BLOKUS_LOBBY".equals(message.type())) continue;
                        if (message.code() == null || message.host() == null) continue;

                        handler.onLobbyFound(
                                message.code().trim().toUpperCase(),
                                message.host(),
                                message.port()
                        );
                    } catch (SocketTimeoutException ignored) {
                    }
                }
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Lobby discovery listener failed", e);
            }
        }, "blokus-lobby-listener").start();
    }

    /**
     * Stops the active lobby listener.
     *
     * @author sdyulger
     */
    public static void stopListeningForLobbies() {
        listening = false;
    }

    /**
     * Collects all available broadcast addresses from active non-loopback network interfaces,
     * always including the global broadcast address 255.255.255.255.
     *
     * @author sdyulger
     */
    private static Set<InetAddress> getBroadcastTargets() throws SocketException, UnknownHostException {
        Set<InetAddress> targets = new LinkedHashSet<>();
        targets.add(InetAddress.getByName("255.255.255.255"));

        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        for (NetworkInterface networkInterface : Collections.list(interfaces)) {
            if (!networkInterface.isUp() || networkInterface.isLoopback() || networkInterface.isVirtual()) {
                continue;
            }

            for (InterfaceAddress address : networkInterface.getInterfaceAddresses()) {
                if (address.getBroadcast() != null) {
                    targets.add(address.getBroadcast());
                }
            }
        }

        return targets;
    }

    /**
     * Returns the local IPv4 site-local address of the machine, falling back to
     * the default localhost address if none is found.
     *
     * @author sdyulger
     */
    private static String getLocalIpAddress() throws SocketException, UnknownHostException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        for (NetworkInterface networkInterface : Collections.list(interfaces)) {
            if (!networkInterface.isUp() || networkInterface.isLoopback() || networkInterface.isVirtual()) {
                continue;
            }

            for (InetAddress address : Collections.list(networkInterface.getInetAddresses())) {
                if (address instanceof Inet4Address && address.isSiteLocalAddress()) {
                    return address.getHostAddress();
                }
            }
        }

        return InetAddress.getLocalHost().getHostAddress();
    }
}