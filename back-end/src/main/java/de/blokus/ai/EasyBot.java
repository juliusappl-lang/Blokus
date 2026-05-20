/**
 * This bot represents an easy difficulty by selecting
 * a random move from the list of all legal moves.
 * @author sestreit
 */
package de.blokus.ai;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;
import java.util.List;

public class EasyBot implements BlokusBot {
    
    @Override
    public Move findNextMove(Player player, AbstractBoard board) {
        List<Move> allMoves = MoveFinder.getAllLegalMoves(player, board);
        if(allMoves.isEmpty()){
            return null;
        }
        return allMoves.get((int) (Math.random() * allMoves.size()));
    }
}
