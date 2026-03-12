//@author sestreit

package de.blokus.game;
import de.blokus.modes.BlokusMode;

public interface Board {
    void initialize();

    boolean isValidMove(Piece piece, int x, int y, Player player);

    void placePiece(Piece piece, int x, int y, Player player);

    PlayerColor getOccupant(int x, int y);
    
    boolean isInsideBounds(int x, int y);

    boolean hasValidMovesLeft(Player player);

    int getWidth();
    int getHeight();

    BlokusMode getMode();

    void reset();
}
