package de.blokus.shared;

// @author sagarip
// Represents one occupied board cell and the player index that owns it.
public class PlacedCell {
    private int row;
    private int col;
    private int playerIndex;

    // @author sagarip
    // Empty constructor required so placed cell data can be deserialized from JSON.
    public PlacedCell() {
    }

    // @author sagarip
    // Creates a placed cell entry for one occupied board coordinate and its owner.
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
