//@author sestreit
package de.blokus.ai;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;
import java.util.List;

/*This Bot represents a medium difficulty by using the Greedy Algorithm.
It eveluates all possible moves and selects the one with the highest value.*/
public class MediumBot implements BlokusBot{

    @Override
    public Move findNextMove(Player player, AbstractBoard board) {
        List<Move> allMoves = MoveFinder.getAllLegalMoves(player, board);
        if(allMoves.isEmpty()){
            return null;
        }

        Move bestMove = allMoves.get(0);
        for(Move move : allMoves){
            if(move.getShape().getValue() > bestMove.getShape().getValue()){
                bestMove = move;
            }
        }
        return bestMove;
    }
}
