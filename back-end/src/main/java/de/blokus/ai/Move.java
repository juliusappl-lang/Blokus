/**
 * @author sestreit
 */
package de.blokus.ai;

import de.blokus.game.Piece;
import de.blokus.game.Shape;

/**
 * This class simulates a move
 * @author sestreit
 */
public class Move {
    private final Piece piece;
    private final Shape shape;
    private final int x;
    private final int y;

    public Move(Piece piece, Shape shape, int x, int y){
        this.piece = piece;
        this.shape = shape;
        this.x = x;
        this.y = y;
    }

    public Piece getPiece() {
        return piece;
    }

    public Shape getShape() {
        return shape;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
