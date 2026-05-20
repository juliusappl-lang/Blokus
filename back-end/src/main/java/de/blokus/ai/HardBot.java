/**
 * This Bot represents a hard difficulty level. Instead of random
 * playouts it evaluates every legal move with a Blokus-aware
 * heuristic: it rewards placing large pieces, keeping many of its
 * own corner anchor points open (future placement options) and
 * reducing the opponents' anchor points (blocking).
 * @author sestreit
 */
package de.blokus.ai;

import java.util.List;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

public class HardBot implements BlokusBot{
    private static final double opponentAnchorWeight = 1.5;
    private static final double ownAnchorWeight = 1.0;
    private static final double centerWeight = 0.05;

    //Picks the legal move with the highest heuristic score; returns null when
    //no legal move exists.
    @Override
    public Move findNextMove(Player player, AbstractBoard board) {
        List<Move> allMoves = MoveFinder.getAllLegalMoves(player, board);
        if(allMoves.isEmpty()){
            return null;
        }

        Move bestMove = null;
        double bestValue = Double.NEGATIVE_INFINITY;
        for(Move move : allMoves){
            double value = evaluateMove(board, move, player);
            if(value > bestValue){
                bestValue = value;
                bestMove = move;
            }
        }
        return bestMove;
    }

    /*Applies the move on a cloned board and scores the resulting
    position from the given player's perspective.*/
    private double evaluateMove(AbstractBoard board, Move move, Player player){
        AbstractBoard simBoard = board.cloneBoard();
        Piece orientedPiece = new Piece(move.getShape(), player.getColor());
        simBoard.move(orientedPiece, move.getX(), move.getY(), player);

        PlayerColor me = player.getColor();

        double pieceValue = move.getShape().getValue();
        int ownAnchors = countAnchors(simBoard, me);
        int opponentAnchors = countOpponentAnchors(simBoard, me);

        double score = pieceValue
                + ownAnchorWeight * ownAnchors
                - opponentAnchorWeight * opponentAnchors;

        if(player.isFirstMove()){
            score -= centerWeight * distanceToCenter(simBoard, move);
        }
        return score;
    }

    /*Counts the corner anchor points for a colour: empty cells that
    diagonally touch that colour but do not orthogonally touch it
    (i.e. legal future attachment squares per Blokus rules).*/
    private int countAnchors(AbstractBoard board, PlayerColor color){
        int width = board.getWidth();
        int height = board.getHeight();
        int anchors = 0;

        for(int x = 0;x < width;x++){
            for(int y = 0;y < height;y++){
                if(board.getOccupant(x, y) != null){
                    continue;
                }
                if(touchesColorDiagonally(board, x, y, color)
                        && !touchesColorOrthogonally(board, x, y, color)){
                    anchors++;
                }
            }
        }
        return anchors;
    }

    /*Sums the anchor points of every opposing colour present on the
    board. The bot does not know which colours are opponents, so it
    treats every non-empty colour that is not its own as hostile.*/
    private int countOpponentAnchors(AbstractBoard board, PlayerColor me){
        int total = 0;
        for(PlayerColor color : PlayerColor.values()){
            if(color == me || color == PlayerColor.OUT_OF_BOUNDS){
                continue;
            }
            if(colorIsOnBoard(board, color)){
                total += countAnchors(board, color);
            }
        }
        return total;
    }

    //Returns true if any cell on the board is currently occupied by the given color.
    private boolean colorIsOnBoard(AbstractBoard board, PlayerColor color){
        for(int x = 0;x < board.getWidth();x++){
            for(int y = 0;y < board.getHeight();y++){
                if(board.getOccupant(x, y) == color){
                    return true;
                }
            }
        }
        return false;
    }

    //Returns true if (x, y) diagonally touches a cell of the given color.
    private boolean touchesColorDiagonally(AbstractBoard board, int x, int y, PlayerColor color){
        int[][] dirs = { {1,1}, {1,-1}, {-1,1}, {-1,-1} };
        for(int[] d : dirs){
            int nx = x + d[0];
            int ny = y + d[1];
            if(board.isInsideBounds(nx, ny) && board.getOccupant(nx, ny) == color){
                return true;
            }
        }
        return false;
    }

    //Returns true if (x, y) shares an edge with a cell of the given color.
    private boolean touchesColorOrthogonally(AbstractBoard board, int x, int y, PlayerColor color){
        int[][] dirs = { {1,0}, {-1,0}, {0,1}, {0,-1} };
        for(int[] d : dirs){
            int nx = x + d[0];
            int ny = y + d[1];
            if(board.isInsideBounds(nx, ny) && board.getOccupant(nx, ny) == color){
                return true;
            }
        }
        return false;
    }

    //Manhattan distance from the move's anchor to the center of the board;
    //used as a small first-move bias toward central placements.
    private double distanceToCenter(AbstractBoard board, Move move){
        double cx = board.getWidth() / 2.0;
        double cy = board.getHeight() / 2.0;
        return Math.abs(move.getX() - cx) + Math.abs(move.getY() - cy);
    }
}