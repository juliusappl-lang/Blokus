package de.blokus.shared;

import java.util.ArrayList;
import java.util.List;

/**
 * Contains the current game state sent from the backend to the frontend.
 *
 * @author sagarip
 */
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

    /**
     * @author sagarip
     */
    public boolean isMoveAccepted() {
        return moveAccepted;
    }

    /**
     * @author sagarip
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * @author sagarip
     */
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    /**
     * @author sagarip
     */
    public String getCurrentPlayerColor() {
        return currentPlayerColor;
    }

    /**
     * @author sagarip
     */
    public String getMessage() {
        return message;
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
    public String getLobbyId() {
        return lobbyId;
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
    public String getGameMode() {
        return gameMode;
    }

    /**
     * @author sagarip
     */
    public String getCurrentPlayer() {
        return currentPlayer;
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
    public List<PlacedCell> getOccupiedCells() {
        return occupiedCells;
    }

    /**
     * @author sagarip
     */
    public void setMoveAccepted(boolean moveAccepted) {
        this.moveAccepted = moveAccepted;
    }

    /**
     * @author sagarip
     */
    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    /**
     * @author sagarip
     */
    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    /**
     * @author sagarip
     */
    public void setCurrentPlayerColor(String currentPlayerColor) {
        this.currentPlayerColor = currentPlayerColor;
    }

    /**
     * @author sagarip
     */
    public void setMessage(String message) {
        this.message = message;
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
    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    /**
     * @author sagarip
     */
    public void setCurrentPlayer(String currentPlayer) {
        this.currentPlayer = currentPlayer;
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
    public List<Integer> getPlayerScores() {
        return playerScores;
    }

    /**
     * @author sagarip
     */
    public void setPlayerScores(List<Integer> playerScores) {
        this.playerScores = playerScores;
    }

    /**
     * @author sagarip
     */
    public void setOccupiedCells(List<PlacedCell> occupiedCells) {
        this.occupiedCells = occupiedCells;
    }

    /**
     * @author sagarip
     */
    public List<List<Integer>> getRemainingPieceIds() {
        return remainingPieceIds;
    }

    /**
     * @author sagarip
     */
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