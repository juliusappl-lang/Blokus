//@author sestreit
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
    void isValidMove_blueFirstMoveAtTopLeftCorner_returnsTrue() {
        bluePlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(bluePiece, 0, 0, bluePlayer);

        assertTrue(isValid);
    }

    @Test
    void isValidMove_yellowFirstMoveAtTopRightCorner_returnsTrue() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(yellowPiece, 18, 0, yellowPlayer);

        assertTrue(isValid);
    }

    @Test
    void isValidMove_redFirstMoveAtBottomRightCorner_returnsTrue() {
        Piece redPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.RED);
        redPlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(redPiece, 18, 19, redPlayer);

        assertTrue(isValid);
    }

    @Test
    void isValidMove_greenFirstMoveAtBottomLeftCorner_returnsTrue() {
        Piece greenPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.GREEN);
        greenPlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(greenPiece, 0, 19, greenPlayer);

        assertTrue(isValid);
    }

    @Test
    void isValidMove_blueFirstMoveNotOnStartCoordinate_returnsFalse() {
        bluePlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(bluePiece, 5, 5, bluePlayer);

        assertFalse(isValid);
    }

    @Test
    void isInsideBounds_cornerCoordinates_returnsTrue() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(19, 0));
        assertTrue(board.isInsideBounds(19, 19));
        assertTrue(board.isInsideBounds(0, 19));
    }

    @Test
    void isInsideBounds_outOfBoundsCoordinates_returnsFalse() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, -1));
        assertFalse(board.isInsideBounds(20, 0));
        assertFalse(board.isInsideBounds(0, 20));
    }

    @Test
    void placePiece_updatesBoardStateAndPlayerFlags() {
        board.placePiece(bluePiece, 0, 0, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(0, 0));
        assertEquals(PlayerColor.BLUE, board.getOccupant(1, 0));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    @Test
    void cloneBoard_copiesBoardState() {
        board.placePiece(bluePiece, 0, 0, bluePlayer);

        AbstractBoard clone = board.cloneBoard();

        assertEquals(PlayerColor.BLUE, clone.getOccupant(0, 0));
        assertEquals(PlayerColor.BLUE, clone.getOccupant(1, 0));
        assertNull(clone.getOccupant(5, 5));
        assertInstanceOf(ClassicBoard.class, clone);
    }

    @Test
    void touchesOwnEdge_withAdjacentBlueCell_returnsTrue() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnEdge(4, 2, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(2, 3, PlayerColor.BLUE));
    }

    @Test
    void touchesOwnEdge_withNoAdjacentBlueCell_returnsFalse() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertFalse(board.touchesOwnEdge(10, 10, PlayerColor.BLUE));
    }

    @Test
    void touchesOwnCorner_withDiagonalBlueCell_returnsTrue() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertTrue(board.touchesOwnCorner(1, 1, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(4, 3, PlayerColor.BLUE));
    }

    @Test
    void touchesOwnCorner_withNoAdjacentDiagonal_returnsFalse() {
        board.placePiece(bluePiece, 2, 2, bluePlayer);

        assertFalse(board.touchesOwnCorner(10, 10, PlayerColor.BLUE));
    }
}