/**
 * This class represents the board for the Trigon mode
 * @author sestreit
 */
package de.blokus.trigon;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Piece;
import de.blokus.game.PlayerColor;
import de.blokus.modes.BlokusMode;
import de.blokus.game.Point;

// This class represents the board for the Trigon mode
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

    /**
     * This method initializes the board with the correct dimensions for the Trigon mode
     * @author sestreit
     */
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

    /**
     * This method checks if the move would touch the edge of the same color
     * @author sestreit
     */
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

    /**
     * This method checks if the move would touch a corner of the same color
     * @author sestreit
     */
    @Override
    protected boolean touchesOwnCorner(int x, int y, PlayerColor color) {
        int[][] directions;

        if ((x + y) % 2 == 0) {
            directions = new int[][] {
                    {-1, -1}, {0, -1}, {1, -1},
                    {-2,  0},          {2,  0},
                    {-2,  1}, {-1, 1}, {1, 1}, {2, 1}
            };
        } else {
            directions = new int[][] {
                    {-2, -1}, {-1, -1}, {1, -1}, {2, -1},
                    {-2,  0},           {2,  0},
                    {-1,  1}, {0,  1},  {1,  1}
            };
        }

        for (int[] dir : directions) {
            int nx = x + dir[0];
            int ny = y + dir[1];

            if (isInsideBounds(nx, ny) && board[nx][ny] == color) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlokusMode getMode() {
        return BlokusMode.TRIGON;
    }

    /**
     * Trigon-specific orientation generation. Triangle pieces have 6 rotational
     * orientations (60° each) plus mirror, for up to 12 distinct shapes.
     * Generate all of them and deduplicate by their (normalized) point pattern.
     * Filter out any disjoint variants so bots never pick a broken placement.
     * @author sestreit
     */
    @Override
    public java.util.List<de.blokus.game.Shape> getAllOrientations(de.blokus.game.Shape shape) {
        java.util.List<de.blokus.game.Shape> result = new java.util.ArrayList<>();
        if (!(shape instanceof TrigonShape)) {
            return super.getAllOrientations(shape);
        }
        de.blokus.game.Shape current = shape;
        for (int i = 0; i < 6; i++) {
            addIfShapeAndNotPresent(result, current);
            addIfShapeAndNotPresent(result, current.mirror());
            current = current.rotate();
        }
        return result;
    }

    /**
     * @author sestreit
     */
    private void addIfShapeAndNotPresent(java.util.List<de.blokus.game.Shape> result, de.blokus.game.Shape s) {
        if (!(s instanceof TrigonShape ts)) return;
        if (!isShapeConnected(ts)) return;
        String key = shapeKey(ts);
        for (de.blokus.game.Shape existing : result) {
            if (existing instanceof TrigonShape ets && shapeKey(ets).equals(key)) {
                return;
            }
        }
        result.add(s);
    }

    /**
     * @author sestreit
     */
    private String shapeKey(TrigonShape ts) {
        java.util.List<int[]> rc = new java.util.ArrayList<>();
        for (de.blokus.game.Point p : ts.getPointList()) {
            rc.add(new int[] { p.getX(), p.getY() });
        }
        rc.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
        StringBuilder sb = new StringBuilder();
        sb.append(ts.isTipUpAtOrigin()).append('|');
        for (int[] a : rc) sb.append(a[0]).append(',').append(a[1]).append(';');
        return sb.toString();
    }

    /**
     * Trigon-specific move validation: in addition to the standard checks,
     * reject any placement whose shape's points are not edge-connected on the
     * triangle grid. This catches geometrically broken rotated/mirrored
     * variants that the orientation filter might miss.
     * @author sestreit
     */
    @Override
    public boolean isValidMove(Piece piece, int x, int y, de.blokus.game.Player player) {
        if (piece != null && piece.getShape() instanceof TrigonShape ts) {
            if (!isShapeConnected(ts)) {
                return false;
            }

            boolean boardCellTipUp = ((x + y) % 2 == 0);

            if (ts.isTipUpAtOrigin() != boardCellTipUp) {
                return false;
            }
        }

        return super.isValidMove(piece, x, y, player);
    }

    /**
     * Returns true iff the shape's points form a single edge-connected
     * component on the triangle grid. Triangle at piece coord (r, c) has
     * tip-up iff ((r + c) % 2 == 0) == shape.tipUpAtOrigin.
     * Tip-up shares edges with (r, c-1), (r, c+1), (r+1, c).
     * Tip-down shares edges with (r, c-1), (r, c+1), (r-1, c).
     * @author sestreit
     */
    private boolean isShapeConnected(TrigonShape ts) {
        java.util.List<de.blokus.game.Point> pts = ts.getPointList();
        int n = pts.size();
        if (n <= 1) return true;

        boolean tipUpOrigin = ts.isTipUpAtOrigin();
        boolean[] visited = new boolean[n];
        java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<>();
        q.add(0);
        visited[0] = true;
        int count = 1;
        while (!q.isEmpty()) {
            int i = q.poll();
            int ri = pts.get(i).getX();
            int ci = pts.get(i).getY();
            boolean tipUp = (((ri + ci) % 2) == 0) == tipUpOrigin;
            int[][] dirs = tipUp
                    ? new int[][]{ {0, -1}, {0, 1}, {1, 0} }
                    : new int[][]{ {0, -1}, {0, 1}, {-1, 0} };
            for (int j = 0; j < n; j++) {
                if (visited[j]) continue;
                int rj = pts.get(j).getX();
                int cj = pts.get(j).getY();
                for (int[] d : dirs) {
                    if (rj == ri + d[0] && cj == ci + d[1]) {
                        visited[j] = true;
                        count++;
                        q.add(j);
                        break;
                    }
                }
            }
        }
        return count == n;
    }

    /**
     * This method checks if the piece covers a starting coordinate
     * @author sestreit
     */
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

    /**
     * Trigon uses six fixed start points instead of one per color, so this
     * single-color lookup is not used. coversStartCoordinate() handles the
     * Trigon-specific logic.
     * @author sestreit
     */
    @Override
    protected int[] getStartCoordinate(PlayerColor color) {
        return null;
    }

    /**
     * Creates a deep copy of this board so the AI can simulate moves without
     * changing the real game state.
     * @author sestreit
     */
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
