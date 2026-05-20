/**
 * @author sestreit
 */
package de.blokus.ai;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;

public interface BlokusBot {
    /**
     * This method returns the move the bot is going to make or null if no move is possible
     * @author sestreit
     */
    Move findNextMove(Player player, AbstractBoard board);
}
