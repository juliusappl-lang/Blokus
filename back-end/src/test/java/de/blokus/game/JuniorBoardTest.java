package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.modes.BlokusMode;

/**
 * Tests the JuniorBoard dimensions, starting coordinates, placement and clone logic.
 *
 * @author sestreit
 */
class JuniorBoardTest {

    private JuniorBoard board;
    private Player bluePlayer;
    private Player yellowPlayer;
    private Piece bluePiece;

    /**
     * Creates a fresh 14x14 Junior board, two players and a two-piece line before each test.
     */
    @BeforeEach
    void setUp() {
        board = new JuniorBoard();
        board.initialize();

        bluePlayer = new Player("Blue", PlayerColor.BLUE, false);
        yellowPlayer = new Player("Yellow", PlayerColor.YELLOW, false);

        bluePiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE);
    }

    /**
     * Verifies that the board width is 14.
     */
    @Test
    void testGetWidth() {
        assertEquals(14, board.getWidth());
    }

    /**
     * Verifies that the board height is 14.
     */
    @Test
    void testGetHeight() {
        assertEquals(14, board.getHeight());
    }

    /**
     * Verifies that the board returns the JUNIOR game mode.
     */
    @Test
    void testGetMode() {
        assertEquals(BlokusMode.JUNIOR, board.getMode());
    }

    /**
     * Verifies that Blue's first move is valid when placed at the Junior start coordinate (4,4).
     */
    @Test
    void testFirstMoveBlueAtStartCoordinate() {
        bluePlayer.setFirstMove(true);
        assertTrue(board.isValidMove(bluePiece, 4, 4, bluePlayer));
    }

    /**
     * Verifies that Yellow's first move is valid when placed at the Junior start coordinate (9,9).
     */
    @Test
    void testFirstMoveYellowAtStartCoordinate() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(yellowPiece, 9, 9, yellowPlayer));
    }

    /**
     * Verifies that Blue's first move is rejected when not placed at the start coordinate.
     */
    @Test
    void testFirstMoveBlueNotOnStartCoordinate() {
        bluePlayer.setFirstMove(true);
        assertFalse(board.isValidMove(bluePiece, 0, 0, bluePlayer));
    }

    /**
     * Verifies that Yellow's first move is rejected when not placed at the start coordinate.
     */
    @Test
    void testFirstMoveYellowNotOnStartCoordinate() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);
        assertFalse(board.isValidMove(yellowPiece, 0, 0, yellowPlayer));
    }

    /**
     * Verifies that all four corner coordinates are inside bounds.
     */
    @Test
    void testIsInsideBoundsForCorners() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(13, 0));
        assertTrue(board.isInsideBounds(13, 13));
        assertTrue(board.isInsideBounds(0, 13));
    }

    /**
     * Verifies that coordinates outside the board boundary are rejected.
     */
    @Test
    void testIsInsideBoundsForOutOfBoundsCoordinates() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, -1));
        assertFalse(board.isInsideBounds(14, 0));
        assertFalse(board.isInsideBounds(0, 14));
    }

    /**
     * Verifies that placing a piece marks the correct cells as occupied,
     * marks the piece as placed and clears the player's first-move flag.
     */
    @Test
    void testPlacePieceUpdatesBoardAndPlayer() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(4, 4));
        assertEquals(PlayerColor.BLUE, board.getOccupant(5, 4));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    /**
     * Verifies that cloning the board produces an independent copy with the same cell state.
     */
    @Test
    void testCloneBoardCopiesState() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        AbstractBoard clone = board.cloneBoard();

        assertEquals(PlayerColor.BLUE, clone.getOccupant(4, 4));
        assertEquals(PlayerColor.BLUE, clone.getOccupant(5, 4));
        assertNull(clone.getOccupant(0, 0));
        assertInstanceOf(JuniorBoard.class, clone);
    }

    /**
     * Verifies that cells orthogonally adjacent to a placed blue piece are detected
     * as touching an own edge.
     */
    @Test
    void testTouchesOwnEdgeWithAdjacentBlueCell() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertTrue(board.touchesOwnEdge(6, 4, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(4, 5, PlayerColor.BLUE));
    }

    /**
     * Verifies that a cell far from any blue piece is not detected as touching an own edge.
     */
    @Test
    void testTouchesOwnEdgeWithoutAdjacentBlueCell() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);
        assertFalse(board.touchesOwnEdge(9, 9, PlayerColor.BLUE));
    }

    /**
     * Verifies that cells diagonally adjacent to a placed blue piece are detected
     * as touching an own corner.
     */
    @Test
    void testTouchesOwnCornerWithDiagonalBlueCell() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertTrue(board.touchesOwnCorner(3, 3, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(6, 5, PlayerColor.BLUE));
    }

    /**
     * Verifies that a cell far from any blue piece is not detected as touching an own corner.
     */
    @Test
    void testTouchesOwnCornerWithoutDiagonal() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);
        assertFalse(board.touchesOwnCorner(9, 9, PlayerColor.BLUE));
    }

    /**
     * Verifies that using an unsupported color (GREEN) on the Junior board throws
     * IllegalColorException.
     */
    @Test
    void testIsValidMoveThrowsForUnsupportedColor() {
        Player greenPlayer = new Player("Green", PlayerColor.GREEN, false);
        greenPlayer.setFirstMove(true);
        Piece greenPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.GREEN);

        assertThrows(IllegalColorException.class,
                () -> board.isValidMove(greenPiece, 0, 0, greenPlayer));
    }
}