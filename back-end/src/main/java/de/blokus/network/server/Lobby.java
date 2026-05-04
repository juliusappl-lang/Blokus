package de.blokus.network.server;

import de.blokus.modes.BlokusMode;
import java.util.ArrayList;
import java.util.List;

//@author sagarip
public class Lobby {
    private final String lobbyId;
    private String lobbyName;
    private String hostUsername;
    private BlokusMode gameMode;
    private String status;
    private final List<String> players;

    public Lobby(String lobbyName, String hostUsername, BlokusMode gameMode) {
        this.lobbyId = generateRandomLobbyId();
        this.lobbyName = lobbyName;
        this.hostUsername = hostUsername;
        this.gameMode = gameMode;
        this.status = "WAITING";
        this.players = new ArrayList<>();
        this.players.add(hostUsername);
    }

    // Generate a random 4-letter uppercase Lobby ID using Math.random()
    private static String generateRandomLobbyId() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder id = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            int index = (int) (Math.random() * letters.length());
            id.append(letters.charAt(index));
        }
        return id.toString();
    }

    public String getLobbyId() {
        return lobbyId;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public String getHostUsername() {
        return hostUsername;
    }

    public BlokusMode getGameMode() {
        return gameMode;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getPlayers() {
        return players;
    }

    public int getPlayerSize() {
        return players.size();
    }

    public List<String> CopyOfPlayersList() {
        return new ArrayList<>(players);
    }
}
