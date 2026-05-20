/**
 * @author sestreit
 */
package de.blokus.game;
import de.blokus.modes.BlokusMode;

public interface Board {
    //This method initializes the board 
    void initialize(); 

    //This method checks if the move is valid accoording to the rules of the game
    boolean isValidMove(Piece piece, int x, int y, Player player);

    //This method checks if the place is free and inside the bounds of the board
    void placePiece(Piece piece, int x, int y, Player player);

    //This method returns the color of the player occupying the given coordinates
    PlayerColor getOccupant(int x, int y);

    //This method checks if the given coordinates are inside the bounds of the board
    boolean isInsideBounds(int x, int y);

    //This method checks if the player has any valid moves left
    boolean hasValidMovesLeft(Player player);

    int getWidth();
    int getHeight();

    BlokusMode getMode();
    
    //This method resets the board to its initial state
    void reset();
}
