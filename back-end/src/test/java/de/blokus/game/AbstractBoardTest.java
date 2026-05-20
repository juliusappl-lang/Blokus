/**
 * @author sestreit
 */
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
    void testIsInsideBoundsForValidCoordinates() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(4, 4));
        assertTrue(board.isInsideBounds(2, 3));
    }

    @Test
    void testIsInsideBoundsForInvalidCoordinates() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, 5));
    }

    @Test
    void testPlacePieceUpdatesBoardAndPlayer() {
        board.placePiece(bluePiece, 1, 1, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(1, 1));
        assertEquals(PlayerColor.BLUE, board.getOccupant(2, 1));
        assertNull(board.getOccupant(0, 0));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    @Test
    void testIsValidMoveFirstMoveNotOnStartCoordinate() {
        bluePlayer.setFirstMove(true);

        assertFalse(board.isValidMove(bluePiece, 1, 1, bluePlayer));
    }

    @Test
    void testIsValidMoveFirstMoveOnStartCoordinate() {
        bluePlayer.setFirstMove(true);

        assertTrue(board.isValidMove(bluePiece, 0, 0, bluePlayer));
    }

    @Test
    void testTouchesOwnEdgeWithAdjacentPiece() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnEdge(4, 2, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(2, 3, PlayerColor.BLUE));
        assertFalse(board.touchesOwnEdge(0, 0, PlayerColor.BLUE));
    }

    @Test
    void testTouchesOwnCornerWithDiagonalPiece() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnCorner(1, 1, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(4, 3, PlayerColor.BLUE));
        assertFalse(board.touchesOwnCorner(2, 4, PlayerColor.BLUE));
    }
}
