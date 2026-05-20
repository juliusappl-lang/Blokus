/**
 * @author sestreit
 */
package de.blokus.modes;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.ai.EasyBot;
import de.blokus.game.JuniorBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

class JuniorModeTest {

    private JuniorMode mode;

    @BeforeEach
    void setUp() {
        mode = new JuniorMode(
                "Alice", false,
                "Bot 1", true);
    }

    @Test
    void testGetBoardIsJuniorBoard() {
        assertNotNull(mode.getBoard());
        assertInstanceOf(JuniorBoard.class, mode.getBoard());
    }

    @Test
    void testGetJuniorControllerIsInitialized() {
        assertNotNull(mode.getJuniorController());
        assertSame(mode.getBoard(), mode.getJuniorController().getBoard());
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
    void testEveryPlayerGetsAllJuniorPieces() {
        for (Player p : mode.getPlayers()) {
            assertEquals(JuniorBoard.NUMBER_OF_PIECES, p.getPlayerPieceList().size());
            assertEquals(JuniorBoard.NUMBER_OF_PIECES, p.getNumberOfRemainingPieces());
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

    @Test
    void testBotGetsEasyBotStrategy() {
        assertInstanceOf(EasyBot.class, mode.getPlayers()[1].getBotStrategy());
    }

    @Test
    void testHumanPlayerHasNoBotStrategy() {
        assertNull(mode.getPlayers()[0].getBotStrategy());
    }
}
