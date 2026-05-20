//@author sdyulger
package de.blokus.trigon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import de.blokus.game.PlayerColor;
import de.blokus.modes.BlokusMode;

public class TrigonBoardTest {
    
     private TrigonBoard createBoard() {
        TrigonBoard board = new TrigonBoard();
        board.initialize();
        return board;
    }
 
    @Test
    void trigonBoard_hasCorrectDimensions() {
        TrigonBoard board = createBoard();
 
        assertEquals(35, board.getWidth());
        assertEquals(18, board.getHeight());
    }
 
    @Test
    void trigonBoard_modeIsTrigon() {
        TrigonBoard board = createBoard();
 
        assertEquals(BlokusMode.TRIGON, board.getMode());
    }
 
    @Test
    void trigonBoard_hasSixStartPoints() {
        TrigonBoard board = createBoard();
 
        assertEquals(6, board.getStartPoints().length);
    }
 
    @Test
    void trigonBoard_cornerCellsAreOutOfBounds() {
        TrigonBoard board = createBoard();
 
        assertEquals(PlayerColor.OUT_OF_BOUNDS, board.getOccupant(0, 0));
    }
 
    @Test
    void trigonBoard_centerCellIsInBounds() {
        TrigonBoard board = createBoard();
 
        assertNull(board.getOccupant(17, 9));
    }
 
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
 
    @Test
    void trigonBoard_fieldsInRowsHasCorrectLength() {
        TrigonBoard board = createBoard();
 
        assertEquals(18, board.getFieldsInRows().length);
    }
}
