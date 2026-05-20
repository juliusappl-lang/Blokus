package de.blokus.game;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.modes.BlokusMode;

// @author sagarip
// Represents the smaller board used for Duo mode.
public class DuoBoard extends AbstractBoard {

    public static final int NUMBER_OF_PIECES = 21;

    // @author sagarip
    // Creates the smaller board that is used in Duo mode.
    public DuoBoard() {
        super(14, 14);
    }

    // @author sagarip
    // Returns the game mode that this board belongs to.
    @Override
    public BlokusMode getMode() {
        return BlokusMode.DUO;
    }

    // @author sagarip
    // Returns the fixed starting corner that belongs to each Duo player color.
    @Override
    protected int[] getStartCoordinate(PlayerColor color) {
        switch (color) {
            case BLUE:
                return new int[] { 4, 4 };
            case YELLOW:
                return new int[] { 9, 9 };
            default:
                throw new IllegalColorException("Unsupported color in Duo mode: " + color);
        }
    }

    public AbstractBoard cloneBoard() {
        DuoBoard clonedBoard = new DuoBoard();
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                clonedBoard.board[i][j] = this.board[i][j];
            }
        }
        return clonedBoard;
    }
}
