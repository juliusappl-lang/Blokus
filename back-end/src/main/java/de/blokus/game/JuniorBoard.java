package de.blokus.game;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.modes.BlokusMode;

/**
 * Represents the board for the Junior game mode.
 *
 * @author sestreit
 */
public class JuniorBoard extends AbstractBoard {

    public static final int NUMBER_OF_PIECES = 24;

    public static final int width = 14;
    public static final int height = 14;

    /**
     * @author sestreit
     */
    public JuniorBoard() {
        super(width, height);
    }

    /**
     * @author sagarip
     */
    @Override
    public BlokusMode getMode() {
        return BlokusMode.JUNIOR;
    }

    /**
     * Returns the starting coordinates for each player color in Junior mode.
     * Throws IllegalColorException for unsupported colors.
     *
     * @author sestreit
     */
    @Override
    protected int[] getStartCoordinate(PlayerColor color) {
        switch (color) {
            case BLUE:
                return new int[] { 4, 4 };
            case YELLOW:
                return new int[] { 9, 9 };
            default:
                throw new IllegalColorException("Unsupported color in Junior mode: " + color);
        }
    }

    /**
     * Creates a deep copy of this board so the AI can simulate moves without
     * changing the real game state.
     *
     * @author sestreit
     */
    public AbstractBoard cloneBoard() {
        JuniorBoard clonedBoard = new JuniorBoard();
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                clonedBoard.board[i][j] = this.board[i][j];
            }
        }
        return clonedBoard;
    }
}