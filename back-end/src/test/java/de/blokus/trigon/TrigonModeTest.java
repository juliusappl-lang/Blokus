//@author sdyulger
package de.blokus.trigon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

public class TrigonModeTest {
    
     private TrigonMode createMode() {
        return new TrigonMode(
                "Alice", false,
                "Bob",   false,
                "Charlie", false,
                "Dave",  false
        );
    }
 
    @Test
    void trigonMode_hasFourPlayers() {
        TrigonMode mode = createMode();
 
        assertEquals(4, mode.getPlayers().length);
    }
 
    @Test
    void trigonMode_colorsAssignedInOrder() {
        TrigonMode mode = createMode();
        Player[] players = mode.getPlayers();
 
        assertEquals(PlayerColor.BLUE,   players[0].getColor());
        assertEquals(PlayerColor.YELLOW, players[1].getColor());
        assertEquals(PlayerColor.RED,    players[2].getColor());
        assertEquals(PlayerColor.GREEN,  players[3].getColor());
    }
 
    @Test
    void trigonMode_eachPlayerHas22Pieces() {
        TrigonMode mode = createMode();
 
        for (Player player : mode.getPlayers()) {
            assertEquals(TrigonMode.NUMBER_OF_TRIGON_PIECES,
                    player.getPlayerPieceList().size());
        }
    }
 
    @Test
    void trigonMode_boardIsNotNull() {
        TrigonMode mode = createMode();
 
        assertNotNull(mode.getBoard());
    }
 
    @Test
    void trigonMode_controllerIsNotNull() {
        TrigonMode mode = createMode();
 
        assertNotNull(mode.getTrigonController());
    }
 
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
