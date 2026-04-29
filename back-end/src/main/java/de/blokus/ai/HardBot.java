//@author sestreit
package de.blokus.ai;

import java.util.List;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Player;
import de.blokus.game.Piece;

/*This Bot represents a hard difficulty level 
by simulating multiple random playouts for each 
legal move. It chooses the move that leads to the 
highest total score (minimizing remaining piece 
values) after several simulated steps.*/
public class HardBot implements BlokusBot{

    private static final int simPerMove = 50;
    private static final int simDepth = 5;

    @Override
    public Move findNextMove(Player player, AbstractBoard board) {
        List<Move> allMoves = MoveFinder.getAllLegalMoves(player, board);
        if(allMoves.isEmpty()){
            return null;
        }
        
        Move bestMove = null;
        double bestValue = -1.0;
        
        for(Move move : allMoves){
            double moveValue = 0;

            /*The value is 1000 minus the value of the remaining pieces
            meaning: the higher the value, the better the move.*/
            for(int i = 0;i < simPerMove;i++){
                moveValue += simulateMove(board, move, player);
            }
            if(moveValue > bestValue){
                bestValue = moveValue;
                bestMove = move;
            }
        }
        return bestMove;
    }

    //This method simulates random moves after making the given move
    private double simulateMove(AbstractBoard board, Move move, Player player){
        AbstractBoard simBoard = board.cloneBoard();
        simBoard.move(move.getPiece(), move.getX(), move.getY(), player);

        for(int i = 0;i < simDepth;i++){
            List<Move> nextMove = MoveFinder.getAllLegalMoves(player, simBoard);
            if(nextMove.isEmpty()){
                break;  
            }
            Move randomMove = nextMove.get((int) Math.random() * nextMove.size());
            simBoard.move(randomMove.getPiece(), randomMove.getX(), randomMove.getY(), player);
        }
        return simScore(player, simBoard);
    }

    /*This method calculates the value of the remaining pieces
    and then returns 1000 minus this value.*/  
    private double simScore(Player player, AbstractBoard board){
        int remValue = 0;
        for(Piece piece : player.getUnplacedPlayerPieceList()){
            remValue += piece.getShape().getValue();
        }
        return 1000 - remValue;
    }
}