package de.blokus.network.server;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;

/**
 * WebSocket endpoint at /lobby that broadcasts join, leave and chat messages
 * to all connected sessions.
 *
 * @author sdyulger
 */
@ServerEndpoint("/lobby")
public class WebSocketHandler {

    private static final Logger LOG = Logger.getLogger(WebSocketHandler.class.getName());

    private static final Set<Session> sessions = new CopyOnWriteArraySet<>();

    /**
     * Registers the new session, reads the username from the URL parameters
     * and broadcasts a join notification to all connected players.
     *
     * @author sdyulger
     */
    @OnOpen
    public void onOpen(Session session) {
        Map<String, List<String>> parameters = session.getRequestParameterMap();
        String username = "Guest";
        if (parameters.containsKey("username")) {
            username = parameters.get("username").get(0);
            session.getUserProperties().put("username", username);
        }
        LOG.log(Level.INFO, "Websocket opened for: {0}", username);
        sessions.add(session);
        broadcast("Player " + username + " has joined the lobby.");
    }

    /**
     * Broadcasts an incoming chat message from one player to all connected sessions.
     *
     * @author sdyulger
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        String username = (String) session.getUserProperties().get("username");
        broadcast(username + ": " + message);
    }

    /**
     * Removes the closed session and broadcasts a leave notification to all remaining players.
     *
     * @author sdyulger
     */
    @OnClose
    public void onClose(Session session) {
        String username = (String) session.getUserProperties().get("username");
        sessions.remove(session);
        broadcast(username + " has left the lobby.");
    }

    /**
     * Logs any error that occurs on a WebSocket session.
     *
     * @author sdyulger
     */
    @OnError
    public void onError(Session session, Throwable throwable) {
        LOG.log(Level.WARNING,
                "WebSocket error on session " + session.getId(),
                throwable);
    }

    /**
     * Sends the given message to every open session in the connected set.
     *
     * @author sdyulger
     */
    private void broadcast(String message) {
        for (Session session : sessions) {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    LOG.log(Level.WARNING, "Failed to broadcast WebSocket message", e);
                }
            }
        }
    }
}