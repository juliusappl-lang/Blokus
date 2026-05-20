/**
 * @author sestreit
 */
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PieceTest {

    private Shape shape;
    private Piece piece;

    @BeforeEach
    void setUp() {
        shape = Shape.createTwoPieceLine();
        piece = new Piece(shape, PlayerColor.BLUE);
    }

    @Test
    void testGetPlayerColor() {
        assertEquals(PlayerColor.BLUE, piece.getPlayerColor());
    }

    @Test
    void testGetShapeReturnsConstructorShape() {
        assertSame(shape, piece.getShape());
    }

    @Test
    void testGetOriginalShapeNeverChanges() {
        Shape rotated = shape.rotate();
        piece.setShape(rotated);

        assertSame(shape, piece.getOriginalShape());
        assertSame(rotated, piece.getShape());
    }

    @Test
    void testIsPlacedIsFalseAfterConstruction() {
        assertFalse(piece.isPlaced());
    }

    @Test
    void testSetPlacedUpdatesFlag() {
        piece.setPlaced(true);

        assertTrue(piece.isPlaced());
    }

    @Test
    void testGetPieceIdDefaultsToShapeIdNumber() {
        assertEquals(shape.getIdNumber(), piece.getPieceId());
    }

    @Test
    void testGetPieceIdUsesCustomIdFromConstructor() {
        Piece custom = new Piece(99, shape, PlayerColor.RED);

        assertEquals(99, custom.getPieceId());
        assertSame(shape, custom.getShape());
        assertEquals(PlayerColor.RED, custom.getPlayerColor());
    }

    @Test
    void testCreateShapeMapContainsAll21Pieces() {
        Map<Integer, Shape> map = Piece.createShapeMap();

        assertEquals(21, map.size());
        for (int id = 1; id <= 21; id++) {
            assertNotNull(map.get(id), "missing classic piece with id " + id);
        }
    }

    @Test
    void testCreateJuniorShapeMapContainsAll24Pieces() {
        Map<Integer, Shape> map = Piece.createJuniorShapeMap();

        assertEquals(24, map.size());
        for (int id = 1; id <= 24; id++) {
            assertNotNull(map.get(id), "missing junior piece with id " + id);
        }
    }
}
