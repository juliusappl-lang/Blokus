/**
 * @author sestreit
 */
package de.blokus.ai;

import java.util.ArrayList;
import java.util.List;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.Shape;

public class MoveFinder {

    /**
     * This method returns a list of all legal moves for the given player and the board
     * @author sestreit
     */
    public static List<Move> getAllLegalMoves(Player player, AbstractBoard board){
        List<Move> legalMoves = new ArrayList<>();

        for(Piece piece : player.getUnplacedPlayerPieceList()){

            for(Shape variant : board.getAllOrientations(piece.getShape())){
                Piece testPiece = new Piece(variant,player.getColor());

                for(int x = 0;x < board.getWidth();x++){
                    for(int y = 0;y < board.getHeight();y++){
                        if(board.isValidMove(testPiece, x, y, player)){
                            legalMoves.add(new Move(piece, variant, x, y));
                        }
                    }
                }
            }
        }
        return legalMoves;
    }

}
