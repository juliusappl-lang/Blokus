//@author sestreit
package de.blokus.ai;

import de.blokus.game.*;
import java.util.ArrayList;
import java.util.List;

public class MoveFinder {

    //This method returns a list of all legal moves for the given player and the board
    public static List<Move> getAllLegalMoves(Player player, AbstractBoard board){
        List<Move> legalMoves = new ArrayList<>();

        for(Piece piece : player.getUnplacedPlayerPieceList()){

            //Simulate all ortientations of the piece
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
