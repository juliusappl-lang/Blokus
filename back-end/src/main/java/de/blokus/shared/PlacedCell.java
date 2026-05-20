package de.blokus.shared;

/**
 * Represents one occupied board cell and the player index that owns it.
 *
 * @author sagarip
 */
public class PlacedCell {
    private int row;
    private int col;
    private int playerIndex;

    /**
     * @author sagarip
     */
    public PlacedCell() {
    }

    /**
     * Creates a placed cell entry for one occupied board coordinate and its owner.
     *
     * @author sagarip
     */
    public PlacedCell(int row, int col, int playerIndex) {
        this.row = row;
        this.col = col;
        this.playerIndex = playerIndex;
    }

    /**
     * @author sagarip
     */
    public int getRow() {
        return row;
    }

    /**
     * @author sagarip
     */
    public int getCol() {
        return col;
    }

    /**
     * @author sagarip
     */
    public int getPlayerIndex() {
        return playerIndex;
    }

    /**
     * @author sagarip
     */
    public void setRow(int row) {
        this.row = row;
    }

    /**
     * @author sagarip
     */
    public void setCol(int col) {
        this.col = col;
    }

    /**
     * @author sagarip
     */
    public void setPlayerIndex(int playerIndex) {
        this.playerIndex = playerIndex;
    }
}