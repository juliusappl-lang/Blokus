package de.blokus.network.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import de.blokus.modes.BlokusMode;
import java.util.List;
import java.util.ArrayList;

//@author sagarip

public class GameSessionManager {
    private static final GameSessionManager ADMIN = new GameSessionManager();

    private final Map<String, Lobby> lobbies;

    private GameSessionManager() {
        this.lobbies = new ConcurrentHashMap<>();
    }

    public static GameSessionManager getAdmin() {
        return ADMIN;
    }
    public List<Lobby> getAllLobbies() {
        return new ArrayList<>(lobbies.values());
    }

    public Lobby createLobby(String hostUsername, String lobbyName, BlokusMode gameMode) {
        Lobby lobby = new Lobby(lobbyName,hostUsername,gameMode);
        lobbies.put(lobby.getLobbyId(), lobby);
        return lobby;
    }

    public Lobby getLobby(String lobbyId) {
        return lobbies.get(lobbyId);
    }

    public Lobby joinLobby(String lobbyId, String username) {
        Lobby lobby = lobbies.get(lobbyId);

        if (lobby == null) {
            return null;
        }

        if (!lobby.getPlayers().contains(username)) {
            lobby.getPlayers().add(username);
        }

        return lobby;
    }
}
