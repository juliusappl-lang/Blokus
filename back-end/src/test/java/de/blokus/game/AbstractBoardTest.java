//@author sestreit
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.modes.BlokusMode;

class AbstractBoardTest {
private AbstractBoard board;
    private Player bluePlayer;
    private Piece bluePiece;

    private class TestBoard extends AbstractBoard {
        public TestBoard() {
            super(5, 5);
        }

        @Override
        protected int[] getStartCoordinate(PlayerColor color) {
            return new int[]{0, 0}; 
        }

        @Override
        public AbstractBoard cloneBoard() {
            return null;
        }

        @Override
        public BlokusMode getMode() {
            return null; 
        }
    }

    @BeforeEach
    void setUp() {
        board = new TestBoard();
        board.initialize();
        
        bluePlayer = new Player("TestPlayer", PlayerColor.BLUE, false);
        bluePiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE);
    }

    @Test
    void isInsideBounds_withValidCoordinates_returnsTrue() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(4, 4));
        assertTrue(board.isInsideBounds(2, 3));
    }

    @Test
    void isInsideBounds_withInvalidCoordinates_returnsFalse() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, 5));
    }

    @Test
    void placePiece_updatesBoardStateAndPlayerFlags() {
        board.placePiece(bluePiece, 1, 1, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(1, 1));
        assertEquals(PlayerColor.BLUE, board.getOccupant(1, 2));
        assertNull(board.getOccupant(0, 0));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    @Test
    void isValidMove_firstMoveNotOnStartCoordinate_returnsFalse() {
        bluePlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(bluePiece, 1, 1, bluePlayer);

        assertFalse(isValid);
    }

    @Test
    void isValidMove_firstMoveOnStartCoordinate_returnsTrue() {
        bluePlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(bluePiece, 0, 0, bluePlayer);

        assertTrue(isValid);
    }

    @Test
    void touchesOwnEdge_withAdjacentPiece_returnsTrue() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnEdge(3, 2, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(2, 4, PlayerColor.BLUE));
        
        assertFalse(board.touchesOwnEdge(1, 1, PlayerColor.BLUE));
    }

    @Test
    void touchesOwnCorner_withDiagonalPiece_returnsTrue() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnCorner(1, 1, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(3, 3, PlayerColor.BLUE));
        
        assertFalse(board.touchesOwnCorner(2, 4, PlayerColor.BLUE));
    }
}
