package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.modes.BlokusMode;

/**
 * Tests the placement and move validation logic of AbstractBoard.
 *
 * @author sestreit
 */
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

    /**
     * Creates a fresh 5x5 test board, a blue player and a two-piece line before each test.
     */
    @BeforeEach
    void setUp() {
        board = new TestBoard();
        board.initialize();
        bluePlayer = new Player("TestPlayer", PlayerColor.BLUE, false);
        bluePiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE);
    }

    /**
     * Verifies that coordinates within the 5x5 board are recognised as inside bounds.
     */
    @Test
    void testIsInsideBoundsForValidCoordinates() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(4, 4));
        assertTrue(board.isInsideBounds(2, 3));
    }

    /**
     * Verifies that coordinates outside the 5x5 board are rejected.
     */
    @Test
    void testIsInsideBoundsForInvalidCoordinates() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, 5));
    }

    /**
     * Verifies that placing a piece marks the correct cells as occupied,
     * marks the piece as placed and clears the player's first-move flag.
     */
    @Test
    void testPlacePieceUpdatesBoardAndPlayer() {
        board.placePiece(bluePiece, 1, 1, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(1, 1));
        assertEquals(PlayerColor.BLUE, board.getOccupant(2, 1));
        assertNull(board.getOccupant(0, 0));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    /**
     * Verifies that a first move not covering the start coordinate is rejected.
     */
    @Test
    void testIsValidMoveFirstMoveNotOnStartCoordinate() {
        bluePlayer.setFirstMove(true);

        assertFalse(board.isValidMove(bluePiece, 1, 1, bluePlayer));
    }

    /**
     * Verifies that a first move covering the start coordinate is accepted.
     */
    @Test
    void testIsValidMoveFirstMoveOnStartCoordinate() {
        bluePlayer.setFirstMove(true);

        assertTrue(board.isValidMove(bluePiece, 0, 0, bluePlayer));
    }

    /**
     * Verifies that cells orthogonally adjacent to a placed piece of the same color
     * are detected as touching an own edge.
     */
    @Test
    void testTouchesOwnEdgeWithAdjacentPiece() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnEdge(4, 2, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(2, 3, PlayerColor.BLUE));
        assertFalse(board.touchesOwnEdge(0, 0, PlayerColor.BLUE));
    }

    /**
     * Verifies that cells diagonally adjacent to a placed piece of the same color
     * are detected as touching an own corner.
     */
    @Test
    void testTouchesOwnCornerWithDiagonalPiece() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnCorner(1, 1, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(4, 3, PlayerColor.BLUE));
        assertFalse(board.touchesOwnCorner(2, 4, PlayerColor.BLUE));
    }
}