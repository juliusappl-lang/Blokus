package de.blokus.shared;

import de.blokus.modes.BlokusMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Contains the lobby data sent back to the frontend.
 *
 * @author sagarip
 */
public class LobbyResponse {
    private String lobbyId;
    private String lobbyName;
    private String hostUsername;
    private BlokusMode gameMode;
    private String status;
    private String gameId;
    private List<String> players = new ArrayList<>();
    private List<Integer> avatarIndices = new ArrayList<>();
    private List<String> roundVariants = new ArrayList<>();

    /**
     * @author sagarip
     */
    public LobbyResponse() {
    }

    /**
     * @author sagarip
     */
    public List<String> getRoundVariants() {
        return roundVariants;
    }

    /**
     * @author sagarip
     */
    public void setRoundVariants(List<String> roundVariants) {
        this.roundVariants = roundVariants;
    }

    /**
     * @author sagarip
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * @author sagarip
     */
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    /**
     * @author sagarip
     */
    public String getLobbyId() {
        return lobbyId;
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
    public String getHostUsername() {
        return hostUsername;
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
    public String getStatus() {
        return status;
    }

    /**
     * @author sagarip
     */
    public List<String> getPlayers() {
        return players;
    }

    /**
     * @author sagarip
     */
    public void setPlayers(List<String> players) {
        this.players = players;
    }

    /**
     * @author sagarip
     */
    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    /**
     * @author sagarip
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * @author sagarip
     */
    public void setGameMode(BlokusMode gameMode) {
        this.gameMode = gameMode;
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
    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    /**
     * @author sagarip
     */
    public List<Integer> getAvatarIndices() {
        return avatarIndices;
    }

    /**
     * @author sagarip
     */
    public void setAvatarIndices(List<Integer> avatarIndices) {
        this.avatarIndices = avatarIndices;
    }
}