/**
 * @author sestreit
 */
package de.blokus.modes;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.ai.EasyBot;
import de.blokus.game.DuoBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

class DuoModeTest {

    private DuoMode mode;

    @BeforeEach
    void setUp() {
        mode = new DuoMode(
                "Alice", false,
                "Bot 1", true);
    }

    @Test
    void testGetBoardIsDuoBoard() {
        assertNotNull(mode.getBoard());
        assertInstanceOf(DuoBoard.class, mode.getBoard());
    }

    @Test
    void testGetDuoControllerIsInitialized() {
        assertNotNull(mode.getDuoController());
        assertSame(mode.getBoard(), mode.getDuoController().getBoard());
    }

    @Test
    void testGetPlayersHasTwoSlots() {
        Player[] players = mode.getPlayers();

        assertNotNull(players);
        assertEquals(2, players.length);
    }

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

    @Test
    void testEveryPlayerGetsAllDuoPieces() {
        for (Player p : mode.getPlayers()) {
            assertEquals(DuoBoard.NUMBER_OF_PIECES, p.getPlayerPieceList().size());
            assertEquals(DuoBoard.NUMBER_OF_PIECES, p.getNumberOfRemainingPieces());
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
    void testBotGetsEasyBotStrategy() {
        assertInstanceOf(EasyBot.class, mode.getPlayers()[1].getBotStrategy());
    }

    @Test
    void testHumanPlayerHasNoBotStrategy() {
        assertNull(mode.getPlayers()[0].getBotStrategy());
    }
}
