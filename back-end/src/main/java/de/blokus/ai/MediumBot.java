/**
 * This Bot represents a medium difficulty by using the Greedy Algorithm.
 * It eveluates all possible moves and selects the one with the highest value.
 * If there are multiple moves with the same value, it selects one at random.
 * @author sestreit
 */
package de.blokus.ai;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;
import java.util.ArrayList;
import java.util.List;

public class MediumBot implements BlokusBot{

    //Picks the highest-value legal move; ties are broken at random.
    //Returns null when no legal move exists.
    @Override
    public Move findNextMove(Player player, AbstractBoard board) {
        List<Move> allMoves = MoveFinder.getAllLegalMoves(player, board);
        if(allMoves.isEmpty()){
            return null;
        }

        int bestValue = allMoves.get(0).getShape().getValue();
        List<Move> bestMoves = new ArrayList<>();
        for(Move move : allMoves){
            int moveValue = move.getShape().getValue();
            if(moveValue > bestValue){
                bestValue = moveValue;
                bestMoves.clear();
                bestMoves.add(move);
            } else if(moveValue == bestValue){
                bestMoves.add(move);
            }
        }
        return bestMoves.get((int) (Math.random() * bestMoves.size()));
    }
}
