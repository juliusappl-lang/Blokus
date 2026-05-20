package de.blokus.ai;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;
import java.util.ArrayList;
import java.util.List;

/**
 * Medium difficulty bot that uses a greedy algorithm to select moves.
 * Evaluates all possible moves and selects the one with the highest value.
 * Ties are broken at random.
 *
 * @author sestreit
 */
public class MediumBot implements BlokusBot {

    /**
     * Picks the highest-value legal move and breaks ties at random.
     * Returns null when no legal move exists.
     *
     * @author sestreit
     */
    @Override
    public Move findNextMove(Player player, AbstractBoard board) {
        List<Move> allMoves = MoveFinder.getAllLegalMoves(player, board);
        if (allMoves.isEmpty()) {
            return null;
        }

        int bestValue = allMoves.get(0).getShape().getValue();
        List<Move> bestMoves = new ArrayList<>();
        for (Move move : allMoves) {
            int moveValue = move.getShape().getValue();
            if (moveValue > bestValue) {
                bestValue = moveValue;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (moveValue == bestValue) {
                bestMoves.add(move);
            }
        }
        return bestMoves.get((int) (Math.random() * bestMoves.size()));
    }
}