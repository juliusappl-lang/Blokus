//@author sdyulger
package de.blokus.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.modes.BlokusMode;
import de.blokus.network.server.GameLogicCheck;
import de.blokus.network.server.GameSession;
import java.util.List;

public class GameLogicCheckTest {
    
    private GameSession createClassicSession() {
        return new GameSession("lobby-logic-1", BlokusMode.CLASSIC,
                List.of("Alice", "Bot 1", "Bot 2", "Bot 3"));
    }
 
    @Test
    void testCurrentPlayerHasMoves_atStart() {
        GameSession session = createClassicSession();
        boolean result = GameLogicCheck.currentPlayerHasMoves(session.getGameController());
        assertTrue(result);
    }
 
    @Test
    void testNoPlayerHasMoves_nullController() {
        boolean result = GameLogicCheck.noPlayerHasMoves(null);
        assertTrue(result);
    }
 
    @Test
    void testCurrentPlayerHasMoves_nullController() {
        boolean result = GameLogicCheck.currentPlayerHasMoves(null);
        assertFalse(result);
    }
 
    @Test
    void testNoPlayerHasMoves_atStart_returnsFalse() {
        GameSession session = createClassicSession();
        boolean result = GameLogicCheck.noPlayerHasMoves(session.getGameController());
        assertFalse(result);
    }
 
    @Test
    void testCurrentPlayerHasMoves_returnsTrue_evenAfterForceEnd() {
        GameSession session = createClassicSession();
        session.forceEndGame();
        boolean result = GameLogicCheck.currentPlayerHasMoves(session.getGameController());

        assertTrue(result);
    }
 
    @Test
    void testCurrentPlayerHasMoves_duoMode_atStart() {
        GameSession session = new GameSession("lobby-logic-2", BlokusMode.DUO,
                List.of("Alice", "Bob"));
        boolean result = GameLogicCheck.currentPlayerHasMoves(session.getGameController());
        assertTrue(result);
    }
}
