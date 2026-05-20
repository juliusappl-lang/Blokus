/**
 * @author sestreit
 */
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.modes.BlokusMode;

class DuoBoardTest {

    private DuoBoard board;
    private Player bluePlayer;
    private Player yellowPlayer;
    private Piece bluePiece;

    @BeforeEach
    void setUp() {
        board = new DuoBoard();
        board.initialize();

        bluePlayer = new Player("Blue", PlayerColor.BLUE, false);
        yellowPlayer = new Player("Yellow", PlayerColor.YELLOW, false);

        bluePiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE);
    }

    @Test
    void testGetWidth() {
        assertEquals(14, board.getWidth());
    }

    @Test
    void testGetHeight() {
        assertEquals(14, board.getHeight());
    }

    @Test
    void testGetMode() {
        assertEquals(BlokusMode.DUO, board.getMode());
    }

    @Test
    void testFirstMoveBlueAtStartCoordinate() {
        bluePlayer.setFirstMove(true);
        assertTrue(board.isValidMove(bluePiece, 4, 4, bluePlayer));
    }

    @Test
    void testFirstMoveYellowAtStartCoordinate() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);
        assertTrue(board.isValidMove(yellowPiece, 9, 9, yellowPlayer));
    }

    @Test
    void testFirstMoveBlueNotOnStartCoordinate() {
        bluePlayer.setFirstMove(true);
        assertFalse(board.isValidMove(bluePiece, 0, 0, bluePlayer));
    }

    @Test
    void testFirstMoveYellowNotOnStartCoordinate() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);
        assertFalse(board.isValidMove(yellowPiece, 0, 0, yellowPlayer));
    }

    @Test
    void testIsInsideBoundsForCorners() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(13, 0));
        assertTrue(board.isInsideBounds(13, 13));
        assertTrue(board.isInsideBounds(0, 13));
    }

    @Test
    void testIsInsideBoundsForOutOfBoundsCoordinates() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, -1));
        assertFalse(board.isInsideBounds(14, 0));
        assertFalse(board.isInsideBounds(0, 14));
    }

    @Test
    void testPlacePieceUpdatesBoardAndPlayer() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(4, 4));
        assertEquals(PlayerColor.BLUE, board.getOccupant(5, 4));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    @Test
    void testCloneBoardCopiesState() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        AbstractBoard clone = board.cloneBoard();

        assertEquals(PlayerColor.BLUE, clone.getOccupant(4, 4));
        assertEquals(PlayerColor.BLUE, clone.getOccupant(5, 4));
        assertNull(clone.getOccupant(0, 0));
        assertInstanceOf(DuoBoard.class, clone);
    }

    @Test
    void testTouchesOwnEdgeWithAdjacentBlueCell() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertTrue(board.touchesOwnEdge(6, 4, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(4, 5, PlayerColor.BLUE));
    }

    @Test
    void testTouchesOwnEdgeWithoutAdjacentBlueCell() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);
        assertFalse(board.touchesOwnEdge(9, 9, PlayerColor.BLUE));
    }

    @Test
    void testTouchesOwnCornerWithDiagonalBlueCell() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertTrue(board.touchesOwnCorner(3, 3, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(6, 5, PlayerColor.BLUE));
    }

    @Test
    void testTouchesOwnCornerWithoutDiagonal() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);
        assertFalse(board.touchesOwnCorner(9, 9, PlayerColor.BLUE));
    }

    @Test
    void testIsValidMoveThrowsForUnsupportedColor() {
        Player redPlayer = new Player("Red", PlayerColor.RED, false);
        redPlayer.setFirstMove(true);
        Piece redPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.RED);

        assertThrows(IllegalColorException.class,
                () -> board.isValidMove(redPiece, 0, 0, redPlayer));
    }
}
