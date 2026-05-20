/**
 * @author sestreit
 */
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.modes.BlokusMode;

class ClassicBoardTest {

    private ClassicBoard board;
    private Player bluePlayer;
    private Player yellowPlayer;
    private Player redPlayer;
    private Player greenPlayer;
    private Piece bluePiece;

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

    @Test
    void testGetWidth() {
        assertEquals(20, board.getWidth());
    }

    @Test
    void testGetHeight() {
        assertEquals(20, board.getHeight());
    }

    @Test
    void testGetMode() {
        assertEquals(BlokusMode.CLASSIC, board.getMode());
    }

    @Test
    void testFirstMoveBlueAtTopLeftCorner() {
        bluePlayer.setFirstMove(true);
        assertTrue(board.isValidMove(bluePiece, 0, 0, bluePlayer));
    }

    @Test
    void testFirstMoveYellowAtTopRightCorner() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(yellowPiece, 18, 0, yellowPlayer));
    }

    @Test
    void testFirstMoveRedAtBottomRightCorner() {
        Piece redPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.RED);
        redPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(redPiece, 18, 19, redPlayer));
    }

    @Test
    void testFirstMoveGreenAtBottomLeftCorner() {
        Piece greenPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.GREEN);
        greenPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(greenPiece, 0, 19, greenPlayer));
    }

    @Test
    void testFirstMoveNotOnStartCoordinate() {
        bluePlayer.setFirstMove(true);
        assertFalse(board.isValidMove(bluePiece, 5, 5, bluePlayer));
    }

    @Test
    void testIsInsideBoundsForCorners() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(19, 0));
        assertTrue(board.isInsideBounds(19, 19));
        assertTrue(board.isInsideBounds(0, 19));
    }

    @Test
    void testIsInsideBoundsForOutOfBoundsCoordinates() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, -1));
        assertFalse(board.isInsideBounds(20, 0));
        assertFalse(board.isInsideBounds(0, 20));
    }

    @Test
    void testPlacePieceUpdatesBoardAndPlayer() {
        board.placePiece(bluePiece, 0, 0, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(0, 0));
        assertEquals(PlayerColor.BLUE, board.getOccupant(1, 0));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    @Test
    void testCloneBoardCopiesState() {
        board.placePiece(bluePiece, 0, 0, bluePlayer);

        AbstractBoard clone = board.cloneBoard();

        assertEquals(PlayerColor.BLUE, clone.getOccupant(0, 0));
        assertEquals(PlayerColor.BLUE, clone.getOccupant(1, 0));
        assertNull(clone.getOccupant(5, 5));
        assertInstanceOf(ClassicBoard.class, clone);
    }

    @Test
    void testTouchesOwnEdgeWithAdjacentBlueCell() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnEdge(4, 2, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(2, 3, PlayerColor.BLUE));
    }

    @Test
    void testTouchesOwnEdgeWithoutAdjacentBlueCell() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertFalse(board.touchesOwnEdge(10, 10, PlayerColor.BLUE));
    }

    @Test
    void testTouchesOwnCornerWithDiagonalBlueCell() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnCorner(1, 1, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(4, 3, PlayerColor.BLUE));
    }

    @Test
    void testTouchesOwnCornerWithoutDiagonal() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertFalse(board.touchesOwnCorner(10, 10, PlayerColor.BLUE));
    }
}
