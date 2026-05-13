package de.blokus.shared;

import de.blokus.modes.BlokusMode;
import java.util.ArrayList;
import java.util.List;


//@author sagarip 
//sagarip is author of the whole class
//Contains all the information needed for the frontend (players, status, name, gamemode etc).
public class LobbyResponse {
    private String lobbyId;
    private String lobbyName;
    private String hostUsername;
    private BlokusMode gameMode;
    private String status;
    private String gameId;
    private List<String> players = new ArrayList<>();

    public LobbyResponse() {
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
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

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setGameMode(BlokusMode gameMode) {
        this.gameMode = gameMode;
    }

    public void setHostUsername(String hostUsername) {
        this.hostUsername = hostUsername;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    
}
