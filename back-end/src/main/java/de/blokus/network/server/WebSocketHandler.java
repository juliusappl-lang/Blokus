//@author sdyulger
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


@ServerEndpoint("/lobby")
public class WebSocketHandler {

    private static final Logger LOG = Logger.getLogger(WebSocketHandler.class.getName());

    //session player set, safe during broadcasting
    private static final Set<Session> sessions = new CopyOnWriteArraySet<>();

    @OnOpen
    public void onOpen(Session session) {
        //gets parameters from the URL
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

    @OnMessage
    public void onMessage(String message, Session session) {
        String username = (String) session.getUserProperties().get("username");
        broadcast(username + ": " + message);
    }

    @OnClose
    public void onClose(Session session) {
        String username = (String) session.getUserProperties().get("username");
        sessions.remove(session);
        broadcast(username + " has left the lobby.");
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        LOG.log(Level.WARNING,
                "WebSocket error on session " + session.getId(),
                throwable);
    }

   //broadcast message to all players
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