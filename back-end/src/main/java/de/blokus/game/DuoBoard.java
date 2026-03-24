package de.blokus.game;

import java.util.Map;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.modes.BlokusMode;

public class DuoBoard extends AbstractBoard {

    public static final int NUMBER_OF_PIECES = 21; 

    //@auhtor sagarip
    // Idea : Every board should give the players their pieces, one Map with all the different shapes
    public DuoBoard() {
        super(14,14);
    }

    //@author sagarip
    //checks if the move is valid and places the piece
    public void move(Piece piece, int x, int y, Player player) {
        if(isValidMove(piece, x, y, player)) {
            placePiece(piece, x, y, player); 
            player.setNumberOfRemainingPieces(player.getNumberOfRemainingPieces() - 1);
        }
    }

    @Override
    //@author sagarip
    /*This method checks if the move is valid by checking
    if the piece is null, if it's already placed, if it 
    touches the edge of another piece from the same color
    and if it has a corner contact with another piece 
    from the same color. For the first move it also 
    checks if the piece covers the starting corner of 
    the player */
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
    //author @sagarip
    //places piece and marks it as places, it also tells that it's no longer the first move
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
    public boolean hasValidMovesLeft(Player player) {
       return false; 
    }

    @Override
    public BlokusMode getMode() {
       return BlokusMode.Duo; 
    }
    //author @sagarip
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

    public static int getNumberOfPieces() {
        return NUMBER_OF_PIECES;
    }
    
}