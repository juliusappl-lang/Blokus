//@author sestreit
package de.blokus.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.game.Piece;
import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;

class MoveTest {

    private Piece piece;
    private Shape shape;
    private Move move;

    @BeforeEach
    void setUp() {
        shape = Shape.createTwoPieceLine();
        piece = new Piece(shape, PlayerColor.BLUE);
        move = new Move(piece, shape, 4, 7);
    }

    @Test
    void getPiece_returnsConstructorPiece() {
        assertSame(piece, move.getPiece());
    }

    @Test
    void getShape_returnsConstructorShape() {
        assertSame(shape, move.getShape());
    }

    @Test
    void getX_returnsConstructorX() {
        assertEquals(4, move.getX());
    }

    @Test
    void getY_returnsConstructorY() {
        assertEquals(7, move.getY());
    }

    @Test
    void getters_workForZeroCoordinates() {
        Move zeroMove = new Move(piece, shape, 0, 0);

        assertEquals(0, zeroMove.getX());
        assertEquals(0, zeroMove.getY());
    }
}
