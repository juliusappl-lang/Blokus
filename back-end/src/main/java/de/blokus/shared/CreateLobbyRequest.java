package de.blokus.shared;

import de.blokus.modes.BlokusMode;

//@author sagarip
//sagarip is author of the whole class
//Creating loby request / manually setting the variabels 
public class CreateLobbyRequest {
    private String hostUsername;
    private String lobbyName;
    private BlokusMode gameMode;

    public CreateLobbyRequest() {
    }

    public String getHostUsername() {
        return hostUsername;
    }

    public void setHostUsername(String hostUsername) {
        this.hostUsername = hostUsername;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    public BlokusMode getGameMode() {
        return gameMode;
    }

    public void setGameMode(BlokusMode gameMode) {
        this.gameMode = gameMode;
    }
}
