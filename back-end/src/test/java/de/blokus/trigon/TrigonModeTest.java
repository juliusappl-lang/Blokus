package de.blokus.trigon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

/**
 * Tests the TrigonMode player setup, piece count and bot strategy assignment.
 *
 * @author sdyulger
 */
class TrigonModeTest {

    /**
     * Creates a Trigon game with four human players for use in tests.
     */
    private TrigonMode createMode() {
        return new TrigonMode(
                "Alice", false,
                "Bob",   false,
                "Charlie", false,
                "Dave",  false
        );
    }

    /**
     * Verifies that the Trigon mode creates exactly four players.
     */
    @Test
    void trigonMode_hasFourPlayers() {
        TrigonMode mode = createMode();

        assertEquals(4, mode.getPlayers().length);
    }

    /**
     * Verifies that colors are assigned in the order BLUE, YELLOW, RED, GREEN.
     */
    @Test
    void trigonMode_colorsAssignedInOrder() {
        TrigonMode mode = createMode();
        Player[] players = mode.getPlayers();

        assertEquals(PlayerColor.BLUE,   players[0].getColor());
        assertEquals(PlayerColor.YELLOW, players[1].getColor());
        assertEquals(PlayerColor.RED,    players[2].getColor());
        assertEquals(PlayerColor.GREEN,  players[3].getColor());
    }

    /**
     * Verifies that each player receives the full set of 22 Trigon pieces.
     */
    @Test
    void trigonMode_eachPlayerHas22Pieces() {
        TrigonMode mode = createMode();

        for (Player player : mode.getPlayers()) {
            assertEquals(TrigonMode.NUMBER_OF_TRIGON_PIECES,
                    player.getPlayerPieceList().size());
        }
    }

    /**
     * Verifies that the board is not null after construction.
     */
    @Test
    void trigonMode_boardIsNotNull() {
        TrigonMode mode = createMode();

        assertNotNull(mode.getBoard());
    }

    /**
     * Verifies that the game controller is not null after construction.
     */
    @Test
    void trigonMode_controllerIsNotNull() {
        TrigonMode mode = createMode();

        assertNotNull(mode.getTrigonController());
    }

    /**
     * Verifies that bot players receive a bot strategy and human players do not.
     */
    @Test
    void trigonMode_botPlayersHaveStrategy() {
        TrigonMode mode = new TrigonMode(
                "Alice", false,
                "Bot 1", true,
                "Bot 2", true,
                "Dave",  false
        );
        Player[] players = mode.getPlayers();

        assertNull(players[0].getBotStrategy());
        assertNotNull(players[1].getBotStrategy());
        assertNotNull(players[2].getBotStrategy());
        assertNull(players[3].getBotStrategy());
    }

    /**
     * Verifies that player names are assigned in the correct order.
     */
    @Test
    void trigonMode_playerNamesAssignedCorrectly() {
        TrigonMode mode = createMode();
        Player[] players = mode.getPlayers();

        assertEquals("Alice",   players[0].getName());
        assertEquals("Bob",     players[1].getName());
        assertEquals("Charlie", players[2].getName());
        assertEquals("Dave",    players[3].getName());
    }
}