/**
 * @author sestreit
 */
package de.blokus.trigon;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;

class TrigonPieceTest {

    private TrigonShape shape;
    private TrigonPiece piece;

    @BeforeEach
    void setUp() {
        shape = TrigonShape.createShape2();
        piece = new TrigonPiece(shape, PlayerColor.BLUE);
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
    void testIsPlacedFalseAfterConstruction() {
        assertFalse(piece.isPlaced());
    }

    @Test
    void testSetPlacedUpdatesFlag() {
        piece.setPlaced(true);
        assertTrue(piece.isPlaced());
    }

    @Test
    void testCreateTrigonShapeMapContainsAll22Pieces() {
        Map<Integer, Shape> map = TrigonPiece.createTrigonShapeMap();

        assertEquals(22, map.size());
        for (int id = 101; id <= 122; id++) {
            assertNotNull(map.get(id), "missing trigon shape with id " + id);
            assertInstanceOf(TrigonShape.class, map.get(id));
        }
    }

    @Test
    void testCreateTrigonShapeMapIdsMatchShapeIdNumbers() {
        Map<Integer, Shape> map = TrigonPiece.createTrigonShapeMap();

        for (Map.Entry<Integer, Shape> entry : map.entrySet()) {
            assertEquals(entry.getKey().intValue(), entry.getValue().getIdNumber(),
                    "map key must match shape idNumber");
        }
    }
}
