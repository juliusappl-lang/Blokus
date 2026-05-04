package de.blokus.network.server;

import de.blokus.modes.BlokusMode;
import de.blokus.shared.GameMoveRequest;
import de.blokus.shared.PlacedCell;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GameSession {
    private final String gameId;
    private final String lobbyId;
    private final BlokusMode gameMode;
    private final List<String> players;
    private final List<PlacedCell> occupiedCells;
    private int currentPlayerIndex;
    private String status;

    public GameSession(String lobbyId, BlokusMode gameMode, List<String> players) {
        this.gameId = UUID.randomUUID().toString();
        this.lobbyId = lobbyId;
        this.gameMode = gameMode;
        this.players = new ArrayList<>(players);
        this.occupiedCells = new ArrayList<>();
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

    public List<PlacedCell> getOccupiedCells() {
        return occupiedCells;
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
    //@author sagarip
    public void nextTurn() {
        if (players.isEmpty()) {
            return;
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

        public boolean applyMove(GameMoveRequest move) {

        if (!"RUNNING".equals(status)
            || move == null
            || move.getUsername() == null
            || !move.getUsername().equals(getCurrentPlayer())
            || move.getCells() == null
            || move.getCells().isEmpty()) {

            return false;
        }
        //checks for valid borders (just Classic mOde)
        for (PlacedCell cell : move.getCells()) {
            if (cell.getRow() < 0 || cell.getRow() >= 20 || cell.getCol() < 0 || cell.getCol() >= 20) {
                return false;
            }

            if (isOccupied(cell.getRow(), cell.getCol())) {
                return false;
            }
        }
        //sets the cells seleted from the player as occupied 
        for (PlacedCell cell : move.getCells()) {
            occupiedCells.add(new PlacedCell(cell.getRow(), cell.getCol(), currentPlayerIndex));
        }

        nextTurn();
        skipBots(); //has to be removed later on
        return true;
    }

    //@author sagarip
    private boolean isOccupied(int row, int col) {
        for (PlacedCell cell : occupiedCells) {
            if (cell.getRow() == row && cell.getCol() == col) {
                return true;
            }
        }
        return false;
    }

    //@author sagarip
    //Temporary skip bots -> later will be removed
    private void skipBots() {
        int safetyCounter = 0;

        while (getCurrentPlayer() != null
                && getCurrentPlayer().startsWith("Bot")
                && safetyCounter < players.size()) {
            nextTurn();
            safetyCounter++;
        }
    }

    //@author sagarip
    public void endGame() {
        status = "FINISHED";
    }
}
