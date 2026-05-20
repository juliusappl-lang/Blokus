package de.blokus.shared;

import java.util.ArrayList;
import java.util.List;

// @author sagarip
// Contains the current game state sent from the backend to the frontend.
public class GameStateResponse {
    private boolean moveAccepted;
    private boolean gameOver;
    private int currentPlayerIndex;
    private String currentPlayerColor;
    private String message;
    private String gameId;
    private String lobbyId;
    private String status;
    private String gameMode;
    private String currentPlayer;
    private List<String> players = new ArrayList<>();
    private List<Integer> playerScores = new ArrayList<>();
    private List<PlacedCell> occupiedCells = new ArrayList<>();
    private List<List<Integer>> remainingPieceIds = new ArrayList<>();
    private long remainingTurnSeconds;

    public boolean isMoveAccepted() {
        return moveAccepted;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public String getCurrentPlayerColor() {
        return currentPlayerColor;
    }

    public String getMessage() {
        return message;
    }

    public String getGameId() {
        return gameId;
    }

    public String getLobbyId() {
        return lobbyId;
    }

    public String getStatus() {
        return status;
    }

    public String getGameMode() {
        return gameMode;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public List<String> getPlayers() {
        return players;
    }

    public List<PlacedCell> getOccupiedCells() {
        return occupiedCells;

    }

    public void setMoveAccepted(boolean moveAccepted) {
        this.moveAccepted = moveAccepted;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public void setCurrentPlayerColor(String currentPlayerColor) {
        this.currentPlayerColor = currentPlayerColor;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    public void setCurrentPlayer(String currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public List<Integer> getPlayerScores() {
        return playerScores;
    }

    public void setPlayerScores(List<Integer> playerScores) {
        this.playerScores = playerScores;
    }

    public void setOccupiedCells(List<PlacedCell> occupiedCells) {
        this.occupiedCells = occupiedCells;
    }

    public List<List<Integer>> getRemainingPieceIds() {
        return remainingPieceIds;
    }

    public void setRemainingPieceIds(List<List<Integer>> remainingPieceIds) {
        this.remainingPieceIds = remainingPieceIds;
    }

    /**
     * @author sestreit
     */
    public long getRemainingTurnSeconds() {
        return remainingTurnSeconds;
    }

    /**
     * @author sestreit
     */
    public void setRemainingTurnSeconds(long remainingTurnSeconds) {
        this.remainingTurnSeconds = remainingTurnSeconds;
    }
}
