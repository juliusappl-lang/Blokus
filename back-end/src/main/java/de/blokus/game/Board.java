package de.blokus.game;

public interface Board {
    void initialize();

    boolean isValidMove(Piece piece, int x, int y, Player player);

    Player getOccupant(int x, int y);

    boolean hasValidMovesLeft(Player player);
    
    int getSize();

    boolean isEmpty(int x, int y);

    boolean isOccupied(int x, int y);

    void placePiece(Piece piece, int x, int y);

    boolean canPlacePiece(Piece piece, int x, int y);
}
