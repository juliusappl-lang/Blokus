/**
 * @author sestreit
 */
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.modes.ClassicMode;

class GameControllerTest {

    // Test fixture
    private ClassicMode mode;
    private GameController controller;
    private Player firstPlayer;

    @BeforeEach
    void setUp() {
        mode = new ClassicMode(
                "Alice", false,
                "Bob",   false,
                "Carol", false,
                "Dave",  false);
        controller = mode.getClassicController();
        controller.startGame();
        firstPlayer = controller.getCurrentPlayer();
    }

    @Test
    void testStartGameInitializesState() {
        assertFalse(controller.isGameOver());
        assertEquals(1, controller.getRound());
        assertSame(mode.getBoard(), controller.getBoard());
        assertEquals(4, controller.getPlayers().length);
    }

    @Test
    void testGetCurrentPlayerStartsAtFirstPlayer() {
        assertEquals(PlayerColor.BLUE, controller.getCurrentPlayer().getColor());
    }

    @Test
    void testMakeMoveAcceptsValidFirstMoveAndAdvances() {
        Piece firstPiece = firstFirstMoveCapablePiece(firstPlayer);

        boolean ok = controller.makeMove(firstPiece, 0, 0);

        assertTrue(ok);
        assertTrue(firstPiece.isPlaced());
        assertNotSame(firstPlayer, controller.getCurrentPlayer());
    }

    @Test
    void testMakeMoveRejectsAlreadyPlacedPiece() {
        Piece firstPiece = firstFirstMoveCapablePiece(firstPlayer);
        firstPiece.setPlaced(true);

        boolean ok = controller.makeMove(firstPiece, 0, 0);

        assertFalse(ok);
    }

    @Test
    void testMakeMoveRejectsNullPiece() {
        assertFalse(controller.makeMove(null, 0, 0));
    }

    @Test
    void testMakeMoveRejectsWrongColorPiece() {
        Player yellowPlayer = controller.getPlayers()[1];
        Piece yellowPiece = yellowPlayer.getPlayerPieceList().get(0);

        assertFalse(controller.makeMove(yellowPiece, 0, 0));
    }

    @Test
    void testRemainingValueOfPiecesEqualsSumOfShapeValues() {
        int expected = 0;
        for (Piece p : firstPlayer.getUnplacedPlayerPieceList()) {
            expected += p.getShape().getValue();
        }

        assertEquals(expected, controller.remainingValueOfPieces(firstPlayer));
    }

    @Test
    void testUpdateScoresSetsRemainingValueAsScore() {
        controller.updateScores();

        for (Player p : controller.getPlayers()) {
            assertEquals(controller.remainingValueOfPieces(p), p.getScore());
        }
    }

    @Test
    void testGetWinnerReturnsNullBeforeGameOver() {
        assertNull(controller.getWinner());
    }

    @Test
    void testGetLeaderboardReturnsAllPlayers() {
        List<Player> board = controller.getLeaderboard();

        assertEquals(4, board.size());
        for (int i = 1; i < board.size(); i++) {
            assertTrue(board.get(i - 1).getScore() <= board.get(i).getScore());
        }
    }

    @Test
    void testSetCurrentPlayerIndexAcceptsValidIndex() {
        controller.setCurrentPlayerIndex(2);

        assertSame(controller.getPlayers()[2], controller.getCurrentPlayer());
    }

    @Test
    void testSetCurrentPlayerIndexIgnoresOutOfRange() {
        controller.setCurrentPlayerIndex(0);
        controller.setCurrentPlayerIndex(99);

        assertSame(controller.getPlayers()[0], controller.getCurrentPlayer());
    }

    @Test
    void testResetGameClearsBoardAndRestoresPieces() {
        Piece firstPiece = firstFirstMoveCapablePiece(firstPlayer);
        controller.makeMove(firstPiece, 0, 0);
        assertTrue(firstPiece.isPlaced());

        controller.resetGame();

        assertFalse(controller.isGameOver());
        assertEquals(1, controller.getRound());
        for (Player p : controller.getPlayers()) {
            for (Piece piece : p.getPlayerPieceList()) {
                assertFalse(piece.isPlaced());
            }
        }
    }

    private Piece firstFirstMoveCapablePiece(Player p) {
        for (Piece piece : p.getPlayerPieceList()) {
            if (piece.getShape().getIdNumber() == 1) {
                return piece;
            }
        }
        return p.getPlayerPieceList().get(0);
    }
}
