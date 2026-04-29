package de.blokus.shared;

import java.util.ArrayList;
import java.util.List;

public class GameStateResponse {
    private boolean moveAccepted;
    private boolean gameOver;
    private int currentPlayerIndex;
    private String currentPlayerColor;
    //private List<> occupiedCells = new ArrayList<>();
    //private List<> players = new ArrayList<>();
    private String message;

    public boolean isMoveAccepted() {
        return moveAccepted;
    }

    public String getCurrentPlayerColor() {
        return currentPlayerColor;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getMessage() {
        return message;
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
   
}
