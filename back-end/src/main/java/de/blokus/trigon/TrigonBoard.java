//@author sestreit
package de.blokus.trigon;

import de.blokus.exceptions.IllegalColorException;
import de.blokus.game.AbstractBoard;
import de.blokus.game.Piece;
import de.blokus.game.PlayerColor;
import de.blokus.modes.BlokusMode;
import de.blokus.game.Point;

//This class represents the board for the Trigon mode
public class TrigonBoard extends AbstractBoard {
    private static final int [] fieldsInRows = {19, 21, 23, 25, 27, 29, 31, 33, 35,
                                                35, 33, 31, 29, 27, 25, 23, 21, 19};
    private static final int width = 35;
    private static final int height = 18;

    private static final int[][] START_POINTS = {
        {17, 3},  {9, 6}, 
        {25, 6},   {9, 11},  
        {25, 11},  {17, 14}  
    };

    public TrigonBoard() {
        super(width, height);
    }

    public int[] getFieldsInRows() {
        return fieldsInRows;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
    
    public int [][] getStartPoints() {
        return START_POINTS;
    }

    //@author sestreit
    //This method initializes the board with the correct dimensions for the Trigon mode
    @Override
    public void initialize(){
        for(int i = 0;i < height;i++){
            for(int j = 0;j < width;j++){
                board[j][i] = PlayerColor.OUT_OF_BOUNDS;
            }
        }

        for(int i = 0;i < height;i++){
            int a = (width - fieldsInRows[i]) / 2; 
            for(int j = a;j < a + fieldsInRows[i];j++){
                board[j][i] = null;
            }
        }  
    }

    //@author sestreit
    //This method checks if the move would touch the edge of the same color 
    @Override
    protected boolean touchesOwnEdge(int x, int y, PlayerColor color) {
        int[][] directions;
        if ((x + y) % 2 == 0) {
            directions = new int[][]{ {1, 0}, {-1, 0}, {0, 1} };
        } else {
            directions = new int[][]{ {1, 0}, {-1, 0}, {0, -1} };
        }
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            if (isInsideBounds(nx, ny) && board[nx][ny] == color) return true;
        }
        return false;
    }

    //@author sestreit
    //This method checks if the move would touch a corner of the same color 
    @Override
    protected boolean touchesOwnCorner(int x, int y, PlayerColor color) {
        int[][] directions;
        if ((x + y) % 2 == 0) {
            directions = new int[][]{ {0, -1}, {1, 1}, {-1, 1} };
        } else {
            directions = new int[][]{ {0, 1}, {1, -1}, {-1, -1} };
        }
        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            if (isInsideBounds(nx, ny) && board[nx][ny] == color) return true;
        }
        return false;
    }

    @Override
    public BlokusMode getMode() {
        return BlokusMode.TRIGON;
    }

    //@author sestreit
    //This method checks if the piece covers a starting coordinate 
    @Override
    protected boolean coversStartCoordinate(Piece piece, int x, int y, PlayerColor color) {
        for(Point point : piece.getShape().getPointList()){
            int px = x + point.getY(); // col offset
            int py = y + point.getX(); // row offset
            for(int[] startPoint : START_POINTS){
                 if(px == startPoint[0] && py == startPoint[1]){
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected int[] getStartCoordinate(PlayerColor color) {
        return null;
    }

    @Override
    public AbstractBoard cloneBoard() {
        TrigonBoard cloned = new TrigonBoard();
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                cloned.board[j][i] = this.board[j][i];
            }
        }
        return cloned;
    }
}
