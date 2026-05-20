package de.blokus.game;

import de.blokus.modes.BlokusMode;

/**
 * Defines the contract for all Blokus board implementations.
 *
 * @author sestreit
 */
public interface Board {

    /**
     * Initializes the board to its starting state.
     *
     * @author sestreit
     */
    void initialize();

    /**
     * Checks if the move is valid according to the rules of the game.
     *
     * @author sestreit
     */
    boolean isValidMove(Piece piece, int x, int y, Player player);

    /**
     * Places the piece on the board at the given coordinates for the given player.
     *
     * @author sestreit
     */
    void placePiece(Piece piece, int x, int y, Player player);

    /**
     * Returns the color of the player occupying the given coordinates, or null if empty.
     *
     * @author sestreit
     */
    PlayerColor getOccupant(int x, int y);

    /**
     * Returns true if the given coordinates are inside the bounds of the board.
     *
     * @author sestreit
     */
    boolean isInsideBounds(int x, int y);

    /**
     * Returns true if the given player has at least one valid move remaining.
     *
     * @author sestreit
     */
    boolean hasValidMovesLeft(Player player);

    /**
     * @author sestreit
     */
    int getWidth();

    /**
     * @author sestreit
     */
    int getHeight();

    /**
     * @author sestreit
     */
    BlokusMode getMode();

    /**
     * Resets the board to its initial state.
     *
     * @author sestreit
     */
    void reset();
}