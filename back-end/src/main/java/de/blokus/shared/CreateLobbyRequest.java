package de.blokus.shared;

import de.blokus.modes.BlokusMode;

/**
 * Carries the data required to create a lobby from a JSON request.
 *
 * @author sagarip
 */
public class CreateLobbyRequest {
    private String hostUsername;
    private String lobbyName;
    private BlokusMode gameMode;

    /**
     * @author sagarip
     */
    public CreateLobbyRequest() {
    }

    /**
     * @author sagarip
     */
    public String getHostUsername() {
        return hostUsername;
    }

    /**
     * @author sagarip
     */
    public void setHostUsername(String hostUsername) {
        this.hostUsername = hostUsername;
    }

    /**
     * @author sagarip
     */
    public String getLobbyName() {
        return lobbyName;
    }

    /**
     * @author sagarip
     */
    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    /**
     * @author sagarip
     */
    public BlokusMode getGameMode() {
        return gameMode;
    }

    /**
     * @author sagarip
     */
    public void setGameMode(BlokusMode gameMode) {
        this.gameMode = gameMode;
    }
}