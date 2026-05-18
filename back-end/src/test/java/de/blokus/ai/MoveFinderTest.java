//@author sestreit
package de.blokus.ai;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.game.ClassicBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;

class MoveFinderTest {

    private ClassicBoard board;
    private Player bluePlayer;
    private Piece bluePiece;

    @BeforeEach
    void setUp() {
        board = new ClassicBoard();
        board.initialize();

        bluePlayer = new Player("Blue", PlayerColor.BLUE, false);
        bluePiece = new Piece(Shape.createOnePieceSquare(), PlayerColor.BLUE);
        bluePlayer.addPieces(bluePiece);
        bluePlayer.setFirstMove(true);
    }

    @Test
    void getAllLegalMoves_firstMoveWithSinglePiece_returnsOnlyStartCorner() {
        List<Move> moves = MoveFinder.getAllLegalMoves(bluePlayer, board);

        assertEquals(1, moves.size());
        Move only = moves.get(0);
        assertEquals(0, only.getX());
        assertEquals(0, only.getY());
        assertSame(bluePiece, only.getPiece());
    }

    @Test
    void getAllLegalMoves_playerWithoutPieces_returnsEmptyList() {
        Player empty = new Player("Empty", PlayerColor.BLUE, false);
        empty.setFirstMove(true);

        List<Move> moves = MoveFinder.getAllLegalMoves(empty, board);

        assertNotNull(moves);
        assertTrue(moves.isEmpty());
    }

    @Test
    void getAllLegalMoves_neverIncludesIllegalCoordinates() {
        List<Move> moves = MoveFinder.getAllLegalMoves(bluePlayer, board);

        for (Move move : moves) {
            assertTrue(move.getX() >= 0 && move.getX() < board.getWidth());
            assertTrue(move.getY() >= 0 && move.getY() < board.getHeight());
        }
    }
}
