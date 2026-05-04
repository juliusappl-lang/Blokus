package de.blokus.network.server;

import de.blokus.modes.BlokusMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//@author sagarip
public class Lobby {
    private final String lobbyId;
    private String lobbyName;
    private String hostUsername;
    private BlokusMode gameMode;
    private String status;
    private final List<String> players;

    public Lobby(String lobbyName, String hostUsername, BlokusMode gameMode) {
        this.lobbyId = UUID.randomUUID().toString();
        this.lobbyName = lobbyName;
        this.hostUsername = hostUsername;
        this.gameMode = gameMode;
        this.status = "WAITING";
        this.players = new ArrayList<>();
        this.players.add(hostUsername);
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
