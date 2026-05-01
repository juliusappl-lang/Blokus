package de.blokus.network.server;

import de.blokus.modes.BlokusMode;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GameSession {
    private final String gameId;
    private final String lobbyId;
    private final BlokusMode gameMode;
    private final List<String> players;
    private int currentPlayerIndex;
    private String status;

    public GameSession(String lobbyId, BlokusMode gameMode, List<String> players) {
        this.gameId = UUID.randomUUID().toString();
        this.lobbyId = lobbyId;
        this.gameMode = gameMode;
        this.players = new ArrayList<>(players);
        this.currentPlayerIndex = 0;
        this.status = "RUNNING";
    }

    public String getGameId() {
        return gameId;
    }

    public String getLobbyId() {
        return lobbyId;
    }

    public BlokusMode getGameMode() {
        return gameMode;
    }

    public List<String> getPlayers() {
        return players;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public String getCurrentPlayer() {
        if (players.isEmpty()) {
            return null;
        }

        return players.get(currentPlayerIndex);
    }

    public String getStatus() {
        return status;
    }

    public void nextTurn() {
        if (players.isEmpty()) {
            return;
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    public void endGame() {
        status = "FINISHED";
    }
}
