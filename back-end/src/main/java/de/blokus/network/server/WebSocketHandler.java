//@author sdyulger

package de.blokus.network.server;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.Map;
import java.util.List;


@ServerEndpoint("/lobby")
public class WebSocketHandler{

    //session player set, safe during broadcasting
    private static final Set<Session> sessions = new CopyOnWriteArraySet<>();

    @OnOpen
    public void onOpen(Session session) {
        //gets parameters from the URL
        Map<String, List<String>> parameters = session.getRequestParameterMap();
        String username = "Guest";
        if (parameters.containsKey("username")){
            username = parameters.get("username").get(0);
            session.getUserProperties().put("username", username);
        }
        System.out.println("Websocket opened for: " + username);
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
        System.err.println("WebSocket Error on " + session.getId() + ": " + throwable.getMessage());
    }

   //broadcast message to all players
    private void broadcast(String message) {
        for (Session session : sessions) {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}