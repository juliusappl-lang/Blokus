/**
 * @author sestreit
 */
package de.blokus.modes;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.ai.EasyBot;
import de.blokus.game.ClassicBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

class ClassicModeTest {
    
    private ClassicMode mode;

    @BeforeEach
    void setUp() {
        mode = new ClassicMode(
                "Alice", false,
                "Bob",   false,
                "Carol", true,
                "Dave",  true);
    }

    @Test
    void testGetBoardIsClassicBoard() {
        assertNotNull(mode.getBoard());
        assertInstanceOf(ClassicBoard.class, mode.getBoard());
    }

    @Test
    void testGetClassicControllerIsInitialized() {
        assertNotNull(mode.getClassicController());
        assertSame(mode.getBoard(), mode.getClassicController().getBoard());
    }

    @Test
    void testGetPlayersHasFourSlots() {
        Player[] players = mode.getPlayers();

        assertNotNull(players);
        assertEquals(4, players.length);
    }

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

    @Test
    void testEveryPlayerGetsAllClassicPieces() {
        for (Player p : mode.getPlayers()) {
            assertEquals(ClassicBoard.NUMBER_OF_PIECES, p.getPlayerPieceList().size());
            assertEquals(ClassicBoard.NUMBER_OF_PIECES, p.getNumberOfRemainingPieces());
        }
    }

    @Test
    void testPlayerPiecesHaveMatchingColor() {
        for (Player p : mode.getPlayers()) {
            for (Piece piece : p.getPlayerPieceList()) {
                assertEquals(p.getColor(), piece.getPlayerColor());
                assertFalse(piece.isPlaced());
            }
        }
    }

    @Test
    void testBotPlayersGetEasyBotStrategy() {
        assertInstanceOf(EasyBot.class, mode.getPlayers()[2].getBotStrategy());
        assertInstanceOf(EasyBot.class, mode.getPlayers()[3].getBotStrategy());
    }

    @Test
    void testHumanPlayersHaveNoBotStrategy() {
        assertNull(mode.getPlayers()[0].getBotStrategy());
        assertNull(mode.getPlayers()[1].getBotStrategy());
    }
}
