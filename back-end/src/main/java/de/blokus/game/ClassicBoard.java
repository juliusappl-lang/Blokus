package de.blokus.game;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.modes.BlokusMode;

/**
 * Represents the standard 20x20 board used for Classic mode.
 *
 * @author sestreit
 */
public class ClassicBoard extends AbstractBoard {

    public static final int NUMBER_OF_PIECES = 21;

    public static final int width = 20;
    public static final int height = 20;

    /**
     * @author sestreit
     */
    public ClassicBoard() {
        super(width, height);
    }

    /**
     * @author sagarip
     */
    @Override
    public BlokusMode getMode() {
        return BlokusMode.CLASSIC;
    }

    /**
     * Returns the starting corner coordinates for each player color in Classic mode.
     * Throws IllegalColorException for unsupported colors.
     *
     * @author sestreit
     */
    @Override
    protected int[] getStartCoordinate(PlayerColor color) {
        switch (color) {
            case BLUE:
                return new int[] { 0, 0 };
            case YELLOW:
                return new int[] { width - 1, 0 };
            case RED:
                return new int[] { width - 1, height - 1 };
            case GREEN:
                return new int[] { 0, height - 1 };
            default:
                throw new IllegalColorException("Unsupported color in Classic mode: " + color);
        }
    }

    /**
     * Creates a deep copy of this board so the AI can simulate moves without
     * changing the real game state.
     *
     * @author sestreit
     */
    @Override
    public AbstractBoard cloneBoard() {
        ClassicBoard clonedBoard = new ClassicBoard();
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                clonedBoard.board[i][j] = this.board[i][j];
            }
        }
        return clonedBoard;
    }
}