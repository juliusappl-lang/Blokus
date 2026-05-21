package de.blokus.modes;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.ai.EasyBot;
import de.blokus.game.JuniorBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

/**
 * Tests the JuniorMode player setup, piece distribution and bot strategy assignment.
 *
 * @author sestreit
 */
class JuniorModeTest {

    private JuniorMode mode;

    /**
     * Creates a Junior game with one human and one bot player before each test.
     */
    @BeforeEach
    void setUp() {
        mode = new JuniorMode(
                "Alice", false,
                "Bot 1", true);
    }

    /**
     * Verifies that the board is a JuniorBoard instance and is not null.
     */
    @Test
    void testGetBoardIsJuniorBoard() {
        assertNotNull(mode.getBoard());
        assertInstanceOf(JuniorBoard.class, mode.getBoard());
    }

    /**
     * Verifies that the controller is initialized and references the same board.
     */
    @Test
    void testGetJuniorControllerIsInitialized() {
        assertNotNull(mode.getJuniorController());
        assertSame(mode.getBoard(), mode.getJuniorController().getBoard());
    }

    /**
     * Verifies that the player array contains exactly two slots.
     */
    @Test
    void testGetPlayersHasTwoSlots() {
        Player[] players = mode.getPlayers();

        assertNotNull(players);
        assertEquals(2, players.length);
    }

    /**
     * Verifies that each player receives the correct name, color and bot flag.
     */
    @Test
    void testPlayersGetCorrectNamesAndColorsAndBotFlags() {
        Player[] players = mode.getPlayers();

        assertEquals("Alice", players[0].getName());
        assertEquals(PlayerColor.BLUE, players[0].getColor());
        assertFalse(players[0].isBot());

        assertEquals("Bot 1", players[1].getName());
        assertEquals(PlayerColor.YELLOW, players[1].getColor());
        assertTrue(players[1].isBot());
    }

    /**
     * Verifies that every player receives the full set of Junior pieces.
     */
    @Test
    void testEveryPlayerGetsAllJuniorPieces() {
        for (Player p : mode.getPlayers()) {
            assertEquals(JuniorBoard.NUMBER_OF_PIECES, p.getPlayerPieceList().size());
            assertEquals(JuniorBoard.NUMBER_OF_PIECES, p.getNumberOfRemainingPieces());
        }
    }

    /**
     * Verifies that each piece belongs to its player's color and starts unplaced.
     */
    @Test
    void testPlayerPiecesHaveMatchingColor() {
        for (Player p : mode.getPlayers()) {
            for (Piece piece : p.getPlayerPieceList()) {
                assertEquals(p.getColor(), piece.getPlayerColor());
                assertFalse(piece.isPlaced());
            }
        }
    }

    /**
     * Verifies that every player's pieces use valid Junior map ids from 1 to 24
     * with no id missing.
     */
    @Test
    void testPlayerPiecesUseJuniorMapIds() {
        for (Player p : mode.getPlayers()) {
            boolean[] seen = new boolean[JuniorBoard.NUMBER_OF_PIECES + 1];
            for (Piece piece : p.getPlayerPieceList()) {
                int id = piece.getPieceId();
                assertTrue(id >= 1 && id <= JuniorBoard.NUMBER_OF_PIECES,
                        "unexpected piece id: " + id);
                seen[id] = true;
            }
            for (int id = 1; id <= JuniorBoard.NUMBER_OF_PIECES; id++) {
                assertTrue(seen[id], "missing junior piece id " + id);
            }
        }
    }

    /**
     * Verifies that the bot player is assigned an EasyBot strategy.
     */
    @Test
    void testBotGetsEasyBotStrategy() {
        assertInstanceOf(EasyBot.class, mode.getPlayers()[1].getBotStrategy());
    }

    /**
     * Verifies that the human player has no bot strategy assigned.
     */
    @Test
    void testHumanPlayerHasNoBotStrategy() {
        assertNull(mode.getPlayers()[0].getBotStrategy());
    }
}