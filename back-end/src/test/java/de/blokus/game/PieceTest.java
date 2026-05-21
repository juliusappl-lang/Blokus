package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the Piece construction, state flags and shape map factory methods.
 *
 * @author sestreit
 */
class PieceTest {

    private Shape shape;
    private Piece piece;

    /**
     * Creates a two-piece line shape and a blue piece before each test.
     */
    @BeforeEach
    void setUp() {
        shape = Shape.createTwoPieceLine();
        piece = new Piece(shape, PlayerColor.BLUE);
    }

    /**
     * Verifies that the piece returns the correct player color.
     */
    @Test
    void testGetPlayerColor() {
        assertEquals(PlayerColor.BLUE, piece.getPlayerColor());
    }

    /**
     * Verifies that getShape returns the shape passed to the constructor.
     */
    @Test
    void testGetShapeReturnsConstructorShape() {
        assertSame(shape, piece.getShape());
    }

    /**
     * Verifies that getOriginalShape always returns the shape from construction
     * even after setShape is called with a rotated variant.
     */
    @Test
    void testGetOriginalShapeNeverChanges() {
        Shape rotated = shape.rotate();
        piece.setShape(rotated);

        assertSame(shape, piece.getOriginalShape());
        assertSame(rotated, piece.getShape());
    }

    /**
     * Verifies that a newly created piece is not placed.
     */
    @Test
    void testIsPlacedIsFalseAfterConstruction() {
        assertFalse(piece.isPlaced());
    }

    /**
     * Verifies that setPlaced correctly updates the placed flag.
     */
    @Test
    void testSetPlacedUpdatesFlag() {
        piece.setPlaced(true);

        assertTrue(piece.isPlaced());
    }

    /**
     * Verifies that the default piece id matches the shape's id number.
     */
    @Test
    void testGetPieceIdDefaultsToShapeIdNumber() {
        assertEquals(shape.getIdNumber(), piece.getPieceId());
    }

    /**
     * Verifies that the three-argument constructor stores the custom piece id.
     */
    @Test
    void testGetPieceIdUsesCustomIdFromConstructor() {
        Piece custom = new Piece(99, shape, PlayerColor.RED);

        assertEquals(99, custom.getPieceId());
        assertSame(shape, custom.getShape());
        assertEquals(PlayerColor.RED, custom.getPlayerColor());
    }

    /**
     * Verifies that the classic shape map contains exactly 21 pieces with ids 1 to 21.
     */
    @Test
    void testCreateShapeMapContainsAll21Pieces() {
        Map<Integer, Shape> map = Piece.createShapeMap();

        assertEquals(21, map.size());
        for (int id = 1; id <= 21; id++) {
            assertNotNull(map.get(id), "missing classic piece with id " + id);
        }
    }

    /**
     * Verifies that the Junior shape map contains exactly 24 pieces with ids 1 to 24.
     */
    @Test
    void testCreateJuniorShapeMapContainsAll24Pieces() {
        Map<Integer, Shape> map = Piece.createJuniorShapeMap();

        assertEquals(24, map.size());
        for (int id = 1; id <= 24; id++) {
            assertNotNull(map.get(id), "missing junior piece with id " + id);
        }
    }
}