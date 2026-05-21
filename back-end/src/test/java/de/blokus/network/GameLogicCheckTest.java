package de.blokus.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.modes.BlokusMode;
import de.blokus.network.server.GameLogicCheck;
import de.blokus.network.server.GameSession;
import java.util.List;

/**
 * Tests the move availability checks in GameLogicCheck for various game states.
 *
 * @author sdyulger
 */
class GameLogicCheckTest {

    /**
     * Creates a Classic session with one human and three bots for use in tests.
     */
    private GameSession createClassicSession() {
        return new GameSession("lobby-logic-1", BlokusMode.CLASSIC,
                List.of("Alice", "Bot 1", "Bot 2", "Bot 3"));
    }

    /**
     * Verifies that the current player has valid moves at the start of a Classic game.
     */
    @Test
    void testCurrentPlayerHasMoves_atStart() {
        GameSession session = createClassicSession();
        boolean result = GameLogicCheck.currentPlayerHasMoves(session.getGameController());
        assertTrue(result);
    }

    /**
     * Verifies that noPlayerHasMoves returns true when the controller is null.
     */
    @Test
    void testNoPlayerHasMoves_nullController() {
        boolean result = GameLogicCheck.noPlayerHasMoves(null);
        assertTrue(result);
    }

    /**
     * Verifies that currentPlayerHasMoves returns false when the controller is null.
     */
    @Test
    void testCurrentPlayerHasMoves_nullController() {
        boolean result = GameLogicCheck.currentPlayerHasMoves(null);
        assertFalse(result);
    }

    /**
     * Verifies that noPlayerHasMoves returns false at the start of a game
     * since all players still have valid moves.
     */
    @Test
    void testNoPlayerHasMoves_atStart_returnsFalse() {
        GameSession session = createClassicSession();
        boolean result = GameLogicCheck.noPlayerHasMoves(session.getGameController());
        assertFalse(result);
    }

    /**
     * Verifies that currentPlayerHasMoves still returns true after forceEndGame
     * because the board is not actually drained.
     */
    @Test
    void testCurrentPlayerHasMoves_returnsTrue_evenAfterForceEnd() {
        GameSession session = createClassicSession();
        session.forceEndGame();
        boolean result = GameLogicCheck.currentPlayerHasMoves(session.getGameController());
        assertTrue(result);
    }

    /**
     * Verifies that the current player has valid moves at the start of a Duo game.
     */
    @Test
    void testCurrentPlayerHasMoves_duoMode_atStart() {
        GameSession session = new GameSession("lobby-logic-2", BlokusMode.DUO,
                List.of("Alice", "Bob"));
        boolean result = GameLogicCheck.currentPlayerHasMoves(session.getGameController());
        assertTrue(result);
    }
}