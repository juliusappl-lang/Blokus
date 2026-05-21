package de.blokus.modes;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.ai.EasyBot;
import de.blokus.game.ClassicBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

/**
 * Tests the ClassicMode player setup, piece distribution and bot strategy assignment.
 *
 * @author sestreit
 */
class ClassicModeTest {

    private ClassicMode mode;

    /**
     * Creates a Classic game with two human and two bot players before each test.
     */
    @BeforeEach
    void setUp() {
        mode = new ClassicMode(
                "Alice", false,
                "Bob",   false,
                "Carol", true,
                "Dave",  true);
    }

    /**
     * Verifies that the board is a ClassicBoard instance and is not null.
     */
    @Test
    void testGetBoardIsClassicBoard() {
        assertNotNull(mode.getBoard());
        assertInstanceOf(ClassicBoard.class, mode.getBoard());
    }

    /**
     * Verifies that the controller is initialized and references the same board.
     */
    @Test
    void testGetClassicControllerIsInitialized() {
        assertNotNull(mode.getClassicController());
        assertSame(mode.getBoard(), mode.getClassicController().getBoard());
    }

    /**
     * Verifies that the player array contains exactly four slots.
     */
    @Test
    void testGetPlayersHasFourSlots() {
        Player[] players = mode.getPlayers();

        assertNotNull(players);
        assertEquals(4, players.length);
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

        assertEquals("Bob", players[1].getName());
        assertEquals(PlayerColor.YELLOW, players[1].getColor());
        assertFalse(players[1].isBot());

        assertEquals("Carol", players[2].getName());
        assertEquals(PlayerColor.RED, players[2].getColor());
        assertTrue(players[2].isBot());

        assertEquals("Dave", players[3].getName());
        assertEquals(PlayerColor.GREEN, players[3].getColor());
        assertTrue(players[3].isBot());
    }

    /**
     * Verifies that every player receives the full set of Classic pieces.
     */
    @Test
    void testEveryPlayerGetsAllClassicPieces() {
        for (Player p : mode.getPlayers()) {
            assertEquals(ClassicBoard.NUMBER_OF_PIECES, p.getPlayerPieceList().size());
            assertEquals(ClassicBoard.NUMBER_OF_PIECES, p.getNumberOfRemainingPieces());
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
     * Verifies that bot players are assigned an EasyBot strategy.
     */
    @Test
    void testBotPlayersGetEasyBotStrategy() {
        assertInstanceOf(EasyBot.class, mode.getPlayers()[2].getBotStrategy());
        assertInstanceOf(EasyBot.class, mode.getPlayers()[3].getBotStrategy());
    }

    /**
     * Verifies that human players have no bot strategy assigned.
     */
    @Test
    void testHumanPlayersHaveNoBotStrategy() {
        assertNull(mode.getPlayers()[0].getBotStrategy());
        assertNull(mode.getPlayers()[1].getBotStrategy());
    }
}