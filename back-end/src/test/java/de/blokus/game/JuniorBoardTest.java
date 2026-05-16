//@author sestreit
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JuniorBoardTest {

    private JuniorBoard board;
    private Player bluePlayer;
    private Player yellowPlayer;
    private Piece bluePiece;

    @BeforeEach
    void setUp() {
        board = new JuniorBoard();
        board.initialize();

        bluePlayer = new Player("Blue", PlayerColor.BLUE, false);
        yellowPlayer = new Player("Yellow", PlayerColor.YELLOW, false);

        bluePiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE);
    }

    @Test
    void isValidMove_blueFirstMoveAtStartCoordinate_returnsTrue() {
        bluePlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(bluePiece, 4, 4, bluePlayer);

        assertTrue(isValid);
    }

    @Test
    void isValidMove_yellowFirstMoveAtStartCoordinate_returnsTrue() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(yellowPiece, 9, 9, yellowPlayer);

        assertTrue(isValid);
    }

    @Test
    void isValidMove_blueFirstMoveNotOnStartCoordinate_returnsFalse() {
        bluePlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(bluePiece, 0, 0, bluePlayer);

        assertFalse(isValid);
    }

    @Test
    void isValidMove_yellowFirstMoveNotOnStartCoordinate_returnsFalse() {
        Piece yellowPiece = new Piece(Shape.createTwoPieceLine(), PlayerColor.YELLOW);
        yellowPlayer.setFirstMove(true);

        boolean isValid = board.isValidMove(yellowPiece, 0, 0, yellowPlayer);

        assertFalse(isValid);
    }

    @Test
    void isInsideBounds_cornerCoordinates_returnsTrue() {
        assertTrue(board.isInsideBounds(0, 0));
        assertTrue(board.isInsideBounds(13, 0));
        assertTrue(board.isInsideBounds(13, 13));
        assertTrue(board.isInsideBounds(0, 13));
    }

    @Test
    void isInsideBounds_outOfBoundsCoordinates_returnsFalse() {
        assertFalse(board.isInsideBounds(-1, 0));
        assertFalse(board.isInsideBounds(0, -1));
        assertFalse(board.isInsideBounds(14, 0));
        assertFalse(board.isInsideBounds(0, 14));
    }

    @Test
    void placePiece_updatesBoardStateAndPlayerFlags() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertEquals(PlayerColor.BLUE, board.getOccupant(4, 4));
        assertEquals(PlayerColor.BLUE, board.getOccupant(5, 4));

        assertTrue(bluePiece.isPlaced());
        assertFalse(bluePlayer.isFirstMove());
    }

    @Test
    void cloneBoard_copiesBoardState() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        AbstractBoard clone = board.cloneBoard();

        assertEquals(PlayerColor.BLUE, clone.getOccupant(4, 4));
        assertEquals(PlayerColor.BLUE, clone.getOccupant(5, 4));
        assertNull(clone.getOccupant(0, 0));
        assertInstanceOf(JuniorBoard.class, clone);
    }

    @Test
    void touchesOwnEdge_withAdjacentBlueCell_returnsTrue() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertTrue(board.touchesOwnEdge(6, 4, PlayerColor.BLUE));
        assertTrue(board.touchesOwnEdge(4, 5, PlayerColor.BLUE));
    }

    @Test
    void touchesOwnEdge_withNoAdjacentBlueCell_returnsFalse() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertFalse(board.touchesOwnEdge(9, 9, PlayerColor.BLUE));
    }

    @Test
    void touchesOwnCorner_withDiagonalBlueCell_returnsTrue() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertTrue(board.touchesOwnCorner(3, 3, PlayerColor.BLUE));
        assertTrue(board.touchesOwnCorner(6, 5, PlayerColor.BLUE));
    }

    @Test
    void touchesOwnCorner_withNoAdjacentDiagonal_returnsFalse() {
        board.placePiece(bluePiece, 4, 4, bluePlayer);

        assertFalse(board.touchesOwnCorner(9, 9, PlayerColor.BLUE));
    }
}
