package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.modes.ClassicMode;

/**
 * Tests the turn management, move validation and score logic of GameController.
 *
 * @author sestreit
 */
class GameControllerTest {

    private ClassicMode mode;
    private GameController controller;
    private Player firstPlayer;

    /**
     * Creates a four-player Classic game and starts it before each test.
     */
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

    /**
     * Verifies that startGame sets the game to round 1, not over, with four players.
     */
    @Test
    void testStartGameInitializesState() {
        assertFalse(controller.isGameOver());
        assertEquals(1, controller.getRound());
        assertSame(mode.getBoard(), controller.getBoard());
        assertEquals(4, controller.getPlayers().length);
    }

    /**
     * Verifies that the first current player is Blue.
     */
    @Test
    void testGetCurrentPlayerStartsAtFirstPlayer() {
        assertEquals(PlayerColor.BLUE, controller.getCurrentPlayer().getColor());
    }

    /**
     * Verifies that a valid first move is accepted, marks the piece as placed
     * and advances the turn to the next player.
     */
    @Test
    void testMakeMoveAcceptsValidFirstMoveAndAdvances() {
        Piece firstPiece = firstFirstMoveCapablePiece(firstPlayer);

        boolean ok = controller.makeMove(firstPiece, 0, 0);

        assertTrue(ok);
        assertTrue(firstPiece.isPlaced());
        assertNotSame(firstPlayer, controller.getCurrentPlayer());
    }

    /**
     * Verifies that attempting to place an already-placed piece is rejected.
     */
    @Test
    void testMakeMoveRejectsAlreadyPlacedPiece() {
        Piece firstPiece = firstFirstMoveCapablePiece(firstPlayer);
        firstPiece.setPlaced(true);

        boolean ok = controller.makeMove(firstPiece, 0, 0);

        assertFalse(ok);
    }

    /**
     * Verifies that passing null as the piece returns false.
     */
    @Test
    void testMakeMoveRejectsNullPiece() {
        assertFalse(controller.makeMove(null, 0, 0));
    }

    /**
     * Verifies that a piece belonging to a different player's color is rejected.
     */
    @Test
    void testMakeMoveRejectsWrongColorPiece() {
        Player yellowPlayer = controller.getPlayers()[1];
        Piece yellowPiece = yellowPlayer.getPlayerPieceList().get(0);

        assertFalse(controller.makeMove(yellowPiece, 0, 0));
    }

    /**
     * Verifies that remainingValueOfPieces returns the correct sum of unplaced piece values.
     */
    @Test
    void testRemainingValueOfPiecesEqualsSumOfShapeValues() {
        int expected = 0;
        for (Piece p : firstPlayer.getUnplacedPlayerPieceList()) {
            expected += p.getShape().getValue();
        }

        assertEquals(expected, controller.remainingValueOfPieces(firstPlayer));
    }

    /**
     * Verifies that updateScores sets each player's score to their remaining piece value.
     */
    @Test
    void testUpdateScoresSetsRemainingValueAsScore() {
        controller.updateScores();

        for (Player p : controller.getPlayers()) {
            assertEquals(controller.remainingValueOfPieces(p), p.getScore());
        }
    }

    /**
     * Verifies that getWinner returns null while the game is still running.
     */
    @Test
    void testGetWinnerReturnsNullBeforeGameOver() {
        assertNull(controller.getWinner());
    }

    /**
     * Verifies that getLeaderboard returns all four players sorted by score ascending.
     */
    @Test
    void testGetLeaderboardReturnsAllPlayers() {
        List<Player> board = controller.getLeaderboard();

        assertEquals(4, board.size());
        for (int i = 1; i < board.size(); i++) {
            assertTrue(board.get(i - 1).getScore() <= board.get(i).getScore());
        }
    }

    /**
     * Verifies that setCurrentPlayerIndex changes the active player to the given index.
     */
    @Test
    void testSetCurrentPlayerIndexAcceptsValidIndex() {
        controller.setCurrentPlayerIndex(2);

        assertSame(controller.getPlayers()[2], controller.getCurrentPlayer());
    }

    /**
     * Verifies that an out-of-range index leaves the current player unchanged.
     */
    @Test
    void testSetCurrentPlayerIndexIgnoresOutOfRange() {
        controller.setCurrentPlayerIndex(0);
        controller.setCurrentPlayerIndex(99);

        assertSame(controller.getPlayers()[0], controller.getCurrentPlayer());
    }

    /**
     * Verifies that resetGame clears the board and marks all pieces as unplaced.
     */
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

    /**
     * Returns the single-square piece for a player, falling back to the first piece.
     */
    private Piece firstFirstMoveCapablePiece(Player p) {
        for (Piece piece : p.getPlayerPieceList()) {
            if (piece.getShape().getIdNumber() == 1) {
                return piece;
            }
        }
        return p.getPlayerPieceList().get(0);
    }
}