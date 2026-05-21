package de.blokus.trigon;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;

/**
 * Tests the TrigonPiece construction, state flags and Trigon shape map factory method.
 *
 * @author sestreit
 */
class TrigonPieceTest {

    private TrigonShape shape;
    private TrigonPiece piece;

    /**
     * Creates a two-triangle shape and a blue TrigonPiece before each test.
     */
    @BeforeEach
    void setUp() {
        shape = TrigonShape.createShape2();
        piece = new TrigonPiece(shape, PlayerColor.BLUE);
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
     * Verifies that a newly created piece is not placed.
     */
    @Test
    void testIsPlacedFalseAfterConstruction() {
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
     * Verifies that the Trigon shape map contains exactly 22 shapes with ids 101 to 122,
     * all of which are TrigonShape instances.
     */
    @Test
    void testCreateTrigonShapeMapContainsAll22Pieces() {
        Map<Integer, Shape> map = TrigonPiece.createTrigonShapeMap();

        assertEquals(22, map.size());
        for (int id = 101; id <= 122; id++) {
            assertNotNull(map.get(id), "missing trigon shape with id " + id);
            assertInstanceOf(TrigonShape.class, map.get(id));
        }
    }

    /**
     * Verifies that each map key matches the id number stored in the corresponding shape.
     */
    @Test
    void testCreateTrigonShapeMapIdsMatchShapeIdNumbers() {
        Map<Integer, Shape> map = TrigonPiece.createTrigonShapeMap();

        for (Map.Entry<Integer, Shape> entry : map.entrySet()) {
            assertEquals(entry.getKey().intValue(), entry.getValue().getIdNumber(),
                    "map key must match shape idNumber");
        }
    }
}