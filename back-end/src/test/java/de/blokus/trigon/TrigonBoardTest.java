package de.blokus.trigon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import de.blokus.game.PlayerColor;
import de.blokus.modes.BlokusMode;

/**
 * Tests the TrigonBoard dimensions, boundary state, start points and clone logic.
 *
 * @author sdyulger
 */
class TrigonBoardTest {

    /**
     * Creates a fresh initialized TrigonBoard for use in tests.
     */
    private TrigonBoard createBoard() {
        TrigonBoard board = new TrigonBoard();
        board.initialize();
        return board;
    }

    /**
     * Verifies that the board width is 35 and the height is 18.
     */
    @Test
    void trigonBoard_hasCorrectDimensions() {
        TrigonBoard board = createBoard();

        assertEquals(35, board.getWidth());
        assertEquals(18, board.getHeight());
    }

    /**
     * Verifies that the board returns the TRIGON game mode.
     */
    @Test
    void trigonBoard_modeIsTrigon() {
        TrigonBoard board = createBoard();

        assertEquals(BlokusMode.TRIGON, board.getMode());
    }

    /**
     * Verifies that the board has exactly six start points.
     */
    @Test
    void trigonBoard_hasSixStartPoints() {
        TrigonBoard board = createBoard();

        assertEquals(6, board.getStartPoints().length);
    }

    /**
     * Verifies that corner cells outside the hexagonal boundary are marked OUT_OF_BOUNDS.
     */
    @Test
    void trigonBoard_cornerCellsAreOutOfBounds() {
        TrigonBoard board = createBoard();

        assertEquals(PlayerColor.OUT_OF_BOUNDS, board.getOccupant(0, 0));
    }

    /**
     * Verifies that a central cell inside the hexagonal boundary is null (empty).
     */
    @Test
    void trigonBoard_centerCellIsInBounds() {
        TrigonBoard board = createBoard();

        assertNull(board.getOccupant(17, 9));
    }

    /**
     * Verifies that a cloned board has the same dimensions and identical cell state
     * as the original.
     */
    @Test
    void trigonBoard_clonedBoardMatchesOriginal() {
        TrigonBoard board = createBoard();
        TrigonBoard clone = (TrigonBoard) board.cloneBoard();

        assertEquals(board.getWidth(),  clone.getWidth());
        assertEquals(board.getHeight(), clone.getHeight());

        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                assertEquals(board.getOccupant(x, y), clone.getOccupant(x, y));
            }
        }
    }

    /**
     * Verifies that the fieldsInRows array has exactly 18 entries, one per row.
     */
    @Test
    void trigonBoard_fieldsInRowsHasCorrectLength() {
        TrigonBoard board = createBoard();

        assertEquals(18, board.getFieldsInRows().length);
    }
}