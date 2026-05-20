package de.blokus.shared;

import de.blokus.modes.BlokusMode;

// @author sagarip
// Carries the data required to create a lobby from a JSON request.
public class CreateLobbyRequest {
    private String hostUsername;
    private String lobbyName;
    private BlokusMode gameMode;

    // @author sagarip
    // Empty constructor required so JSON requests can be deserialized into this object.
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
