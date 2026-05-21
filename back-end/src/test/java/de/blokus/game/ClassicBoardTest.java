package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.modes.BlokusMode;

/**
 * Tests the ClassicBoard dimensions, starting coordinates, placement and clone logic.
 *
 * @author sestreit
 */
class ClassicBoardTest {

    private ClassicBoard board;
    private Player bluePlayer;
    private Player yellowPlayer;
    private Player redPlayer;
    private Player greenPlayer;
    private Piece bluePiece;

    /**
     * Creates a fresh 20x20 Classic board and one player per color before each test.
     */
    @BeforeEach
    void setUp() {
        board = new ClassicBoard();
        board.initialize();

        bluePlayer = new Player("Blue", PlayerColor.BLUE, false);
        yellowPlayer = new Player("Yellow", PlayerColor.YELLOW, false);
        redPlayer = new Player("Red", PlayerColor.RED, false);
        greenPlayer = new Player("Green", PlayerColor.GREEN, false);

        bluePiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE);
    }

    /**
     * Verifies that the board width is 20.
     */
    @Test
    void testGetWidth() {
        assertEquals(20, board.getWidth());
    }

    /**
     * Verifies that the board height is 20.
     */
    @Test
    void testGetHeight() {
        assertEquals(20, board.getHeight());
    }

    /**
     * Verifies that the board returns the CLASSIC game mode.
     */
    @Test
    void testGetMode() {
        assertEquals(BlokusMode.CLASSIC, board.getMode());
    }

    /**
     * Verifies that Blue's first move is valid when placed at the top-left corner (0,0).
     */
    @Test
    void testFirstMoveBlueAtTopLeftCorner() {
        bluePlayer.setFirstMove(true);
        assertTrue(board.isValidMove(bluePiece, 0, 0, bluePlayer));
    }

    /**
     * Verifies that Yellow's first move is valid when placed at the top-right corner.
     */
    @Test
    void testFirstMoveYellowAtTopRightCorner() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(yellowPiece, 18, 0, yellowPlayer));
    }

    /**
     * Verifies that Red's first move is valid when placed at the bottom-right corner.
     */
    @Test
    void testFirstMoveRedAtBottomRightCorner() {
        Piece redPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.RED);
        redPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(redPiece, 18, 19, redPlayer));
    }

    /**
     * Verifies that Green's first move is valid when placed at the bottom-left corner.
     */
    @Test
    void testFirstMoveGreenAtBottomLeftCorner() {
        Piece greenPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.GREEN);
        greenPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(greenPiece, 0, 19, greenPlayer));
    }

    /**
     * Verifies that a first move not covering the start coordinate is rejected.
     */
    @Test
    void testFirstMoveNotOnStartCoordinate() {
        bluePlayer.setFirstMove(true);
        assertFalse(board.isValidMove(bluePiece, 5, 5, bluePlayer));
    }

    /**
     * Verifies that all four corner coordinates are inside bounds.
     */
    @Test
    void testIsInsideBoundsForCorners() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(19, 0));
        assertTrue(board.isInsideBounds(19, 19));
        assertTrue(board.isInsideBounds(0, 19));
    }

    /**
     * Verifies that coordinates outside the board boundary are rejected.
     */
    @Test
    void testIsInsideBoundsForOutOfBoundsCoordinates() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, -1));
        assertFalse(board.isInsideBounds(20, 0));
        assertFalse(board.isInsideBounds(0, 20));
    }

    /**
     * Verifies that placing a piece marks the correct cells as occupied,
     * marks the piece as placed and clears the player's first-move flag.
     */
    @Test
    void testPlacePieceUpdatesBoardAndPlayer() {
        board.placePiece(bluePiece, 0, 0, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(0, 0));
        assertEquals(PlayerColor.BLUE, board.getOccupant(1, 0));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    /**
     * Verifies that cloning the board produces an independent copy with the same cell state.
     */
    @Test
    void testCloneBoardCopiesState() {
        board.placePiece(bluePiece, 0, 0, bluePlayer);

        AbstractBoard clone = board.cloneBoard();

        assertEquals(PlayerColor.BLUE, clone.getOccupant(0, 0));
        assertEquals(PlayerColor.BLUE, clone.getOccupant(1, 0));
        assertNull(clone.getOccupant(5, 5));
        assertInstanceOf(ClassicBoard.class, clone);
    }

    /**
     * Verifies that cells orthogonally adjacent to a placed blue piece are detected
     * as touching an own edge.
     */
    @Test
    void testTouchesOwnEdgeWithAdjacentBlueCell() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnEdge(4, 2, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(2, 3, PlayerColor.BLUE));
    }

    /**
     * Verifies that a cell far from any blue piece is not detected as touching an own edge.
     */
    @Test
    void testTouchesOwnEdgeWithoutAdjacentBlueCell() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertFalse(board.touchesOwnEdge(10, 10, PlayerColor.BLUE));
    }

    /**
     * Verifies that cells diagonally adjacent to a placed blue piece are detected
     * as touching an own corner.
     */
    @Test
    void testTouchesOwnCornerWithDiagonalBlueCell() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnCorner(1, 1, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(4, 3, PlayerColor.BLUE));
    }

    /**
     * Verifies that a cell far from any blue piece is not detected as touching an own corner.
     */
    @Test
    void testTouchesOwnCornerWithoutDiagonal() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertFalse(board.touchesOwnCorner(10, 10, PlayerColor.BLUE));
    }
}