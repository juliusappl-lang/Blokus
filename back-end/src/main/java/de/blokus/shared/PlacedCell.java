package de.blokus.shared;

//@author sagarip
//Information class to get the owner of occupied cells 
public class PlacedCell {
    private int row;
    private int col;
    private int playerIndex;

    public PlacedCell() {
    }

    public PlacedCell(int row, int col, int playerIndex) {
        this.row = row;
        this.col = col;
        this.playerIndex = playerIndex;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getPlayerIndex() {
        return playerIndex;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public void setPlayerIndex(int playerIndex) {
        this.playerIndex = playerIndex;
    }
}
