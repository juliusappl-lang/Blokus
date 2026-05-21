package de.blokus.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.modes.BlokusMode;
import de.blokus.shared.GameMoveRequest;
import de.blokus.network.server.GameSession;
import java.util.List;

/**
 * Tests the GameSession initialization, move validation and game-end behaviour
 * across all supported game modes.
 *
 * @author sdyulger
 */
class GameSessionTest {

    /**
     * Creates a Classic session with four human players for use in tests.
     */
    private GameSession createClassicSession() {
        return new GameSession("lobby-1", BlokusMode.CLASSIC,
                List.of("Alice", "Bob", "Charlie", "Dave"));
    }

    /**
     * Creates a Duo session with two human players for use in tests.
     */
    private GameSession createDuoSession() {
        return new GameSession("lobby-2", BlokusMode.DUO,
                List.of("Alice", "Bob"));
    }

    /**
     * Verifies that a Classic session starts with status RUNNING, four players
     * and a 20x20 board.
     */
    @Test
    void testGameSession_classicMode_startsCorrectly() {
        GameSession session = createClassicSession();

        assertEquals("RUNNING", session.getStatus());
        assertEquals(4, session.getPlayers().size());
        assertEquals(20, session.getGameController().getBoard().getWidth());
        assertEquals(20, session.getGameController().getBoard().getHeight());
    }

    /**
     * Verifies that a Duo session starts with status RUNNING and two players.
     */
    @Test
    void testGameSession_duoMode_hasTwoPlayers() {
        GameSession session = createDuoSession();

        assertEquals("RUNNING", session.getStatus());
        assertEquals(2, session.getPlayers().size());
    }

    /**
     * Verifies that applying a null move returns false.
     */
    @Test
    void testApplyMove_nullMove_returnsFalse() {
        GameSession session = createClassicSession();

        boolean result = session.applyMove(null);

        assertFalse(result);
    }

    /**
     * Verifies that a move from a player who is not the current player is rejected.
     */
    @Test
    void testApplyMove_wrongPlayer_returnsFalse() {
        GameSession session = createClassicSession();

        GameMoveRequest move = new GameMoveRequest();
        move.setUsername("Bob");
        move.setPieceId("1");
        move.setAnchorRow(0);
        move.setAnchorCol(0);
        move.setRotation(0);
        move.setMirrored(false);

        boolean result = session.applyMove(move);

        assertFalse(result);
    }

    /**
     * Verifies that the host is always the first current player at index 0.
     */
    @Test
    void testHostStartsFirst_isAlwaysIndexZero() {
        GameSession session = createClassicSession();
        assertEquals(0, session.getCurrentPlayerIndex());
        assertEquals("Alice", session.getCurrentPlayer());
    }

    /**
     * Verifies that the starting player is never a bot when the host is human.
     */
    @Test
    void testHostStartsFirst_isNeverABot() {
        GameSession session = new GameSession("lobby-3", BlokusMode.CLASSIC,
                List.of("Alice", "Bot 1", "Bot 2", "Bot 3"));
        assertFalse(session.getCurrentPlayer().startsWith("Bot"));
        assertEquals("Alice", session.getCurrentPlayer());
    }

    /**
     * Verifies that a Junior session starts with status RUNNING and two players.
     */
    @Test
    void testGameSession_juniorMode_hasTwoPlayers() {
        GameSession session = new GameSession("lobby-4", BlokusMode.JUNIOR,
                List.of("Alice", "Bob"));
        assertEquals("RUNNING", session.getStatus());
        assertEquals(2, session.getPlayers().size());
    }

    /**
     * Verifies that a Trigon session starts with status RUNNING and four players.
     */
    @Test
    void testGameSession_trigonMode_startsCorrectly() {
        GameSession session = new GameSession("lobby-5", BlokusMode.TRIGON,
                List.of("Alice", "Bob", "Charlie", "Dave"));
        assertEquals("RUNNING", session.getStatus());
        assertEquals(4, session.getPlayers().size());
    }

    /**
     * Verifies that forceEndGame marks the session as finished.
     */
    @Test
    void testForceEndGame_setsStatusFinished() {
        GameSession session = createClassicSession();
        session.forceEndGame();
        assertTrue(session.isFinished());
    }

    /**
     * Verifies that moves are rejected after the game has been force-ended.
     */
    @Test
    void testApplyMove_finishedGame_returnsFalse() {
        GameSession session = createClassicSession();
        session.forceEndGame();
        GameMoveRequest move = new GameMoveRequest();
        move.setUsername("Alice");
        move.setPieceId("1");
        move.setAnchorRow(0);
        move.setAnchorCol(0);
        move.setRotation(0);
        move.setMirrored(false);

        boolean result = session.applyMove(move);

        assertFalse(result);
    }
}