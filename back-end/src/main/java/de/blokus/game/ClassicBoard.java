//@author sestreit
package de.blokus.game;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.modes.BlokusMode;

public class ClassicBoard extends AbstractBoard {
    
    public static final int NUMBER_OF_PIECES = 21;
    
    public static final int width = 20;
    public static final int height = 20;

    public ClassicBoard() {
        super(width, height);
    }

    //@author sestreit
    /*This method checks if the move is valid by checking
    if the piece is null, if it's already placed, if it 
    touches the edge of another piece from the same color
    and if it has a corner contact with another piece 
    from the same color. For the first move it also 
    checks if the piece covers the starting corner of 
    the player */
    @Override
    public boolean isValidMove(Piece piece, int x, int y, Player player) {
        if (piece == null || player == null || piece.isPlaced()) {
            return false;
        }

        PlayerColor color = player.getColor();
        boolean hasCornerContact = false;

        for (Point point : piece.getShape().getPointList()) {
            int px = x + point.getX();
            int py = y + point.getY();

            if (!isInsideBounds(px, py) || board[px][py] != null) {
                return false;
            }

            if (touchesOwnEdge(px, py, color)) {
                return false;
            }

            if (touchesOwnCorner(px, py, color)) {
                hasCornerContact = true;
            }
        }

        if (player.isFirstMove()) {
            return coversStartCoordinate(piece, x, y, color);
        }

        return hasCornerContact;
    }

    //@author sestreit
    //This method places the piece and marks it as places, it also tells that it's no longer the first move
    @Override
    public void placePiece(Piece piece, int x, int y, Player player) {
        for (Point point : piece.getShape().getPointList()) {
            int px = x + point.getX();
            int py = y + point.getY();
            board[px][py] = player.getColor();
        }
        piece.setPlaced(true);
        player.setFirstMove(false);
    }

    @Override
    public BlokusMode getMode() {
        return BlokusMode.Classic;
    }
    
    //@author sestreit
    //This method returns the starting coordinates for each player (color)
    @Override
    protected int[] getStartCoordinate(PlayerColor color) {
        switch (color) {
            case BLUE:
                return new int[] { 0, 0 };
            case YELLOW:
                return new int[] { width - 1, height - 1 };
            case RED:
                return new int[] { width - 1, 0 };
            case GREEN:
                return new int[] { 0, height - 1 };
            default:
                throw new IllegalColorException("Unsupported color in Classic mode: " + color);
        }
    }
}
