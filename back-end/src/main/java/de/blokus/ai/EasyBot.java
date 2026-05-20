package de.blokus.ai;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;
import java.util.List;

/**
 * Easy difficulty bot that selects a random move from the list of all legal moves.
 *
 * @author sestreit
 */
public class EasyBot implements BlokusBot {

    /**
     * Returns a randomly selected legal move, or null if no legal move exists.
     *
     * @author sestreit
     */
    @Override
    public Move findNextMove(Player player, AbstractBoard board) {
        List<Move> allMoves = MoveFinder.getAllLegalMoves(player, board);
        if (allMoves.isEmpty()) {
            return null;
        }
        return allMoves.get((int) (Math.random() * allMoves.size()));
    }
}