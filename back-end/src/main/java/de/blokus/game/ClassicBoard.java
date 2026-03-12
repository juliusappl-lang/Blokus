//@author sestreit
package de.blokus.game;
import de.blokus.modes.BlokusMode;

public class ClassicBoard implements Board {
    private final int sizex, sizey;
    private final PlayerColor[][] board;

    public ClassicBoard(int sizex, int sizey) {
        this.sizex = sizex;
        this.sizey = sizey;
        this.board = new PlayerColor[sizex][sizey];
    }

    @Override
    public void initialize() {
        for (int i = 0; i < sizex; i++) {
            for (int j = 0; j < sizey; j++) {
                board[i][j] = null; 
            }
        }
    }

    @Override
    public boolean isValidMove(Piece piece, int x, int y, Player player) {    
        return true; //Placeholder
    }

    @Override
    public void placePiece(Piece piece, int x, int y, Player player) {

    }

    @Override
    public PlayerColor getOccupant(int x, int y) {
        return board[x][y]; 
    }

    @Override
    public boolean isInsideBounds(int x, int y) {
        return x >= 0 && x < sizex && y >= 0 && y < sizey;
    }

    @Override
    public boolean hasValidMovesLeft(Player player) {
        return true; //Placeholder
    }

    @Override
    public int getWidth() {
        return sizex;
    }

    @Override
    public int getHeight() {
        return sizey;
    }

    @Override
    public BlokusMode getMode() {
        return BlokusMode.Classic; 
    }

    @Override
    public void reset() {
        initialize();
    }
}