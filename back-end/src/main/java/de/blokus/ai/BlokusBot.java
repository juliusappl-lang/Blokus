//@author sestreit
package de.blokus.ai;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;

public interface BlokusBot {
    //This method returns the move or null if no move is possible
    Move findNextMove(Player player, AbstractBoard board);
}
