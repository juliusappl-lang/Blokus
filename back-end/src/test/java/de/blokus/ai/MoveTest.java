/**
 * @author sestreit
 */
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
    void testGetPiece() {
        assertSame(piece, move.getPiece());
    }

    @Test
    void testGetShape() {
        assertSame(shape, move.getShape());
    }

    @Test
    void testGetX() {
        assertEquals(4, move.getX());
    }

    @Test
    void testGetY() {
        assertEquals(7, move.getY());
    }

    @Test
    void testGettersForZeroCoordinates() {
        Move zeroMove = new Move(piece, shape, 0, 0);

        assertEquals(0, zeroMove.getX());
        assertEquals(0, zeroMove.getY());
    }
}
