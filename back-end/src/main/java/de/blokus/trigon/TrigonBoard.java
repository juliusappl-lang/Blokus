package de.blokus.trigon;

import de.blokus.game.AbstractBoard;
import de.blokus.game.Piece;
import de.blokus.game.Point;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;
import de.blokus.modes.BlokusMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the board for the Trigon mode.
 *
 * @author sestreit
 */
public class TrigonBoard extends AbstractBoard {
    private static final int[] fieldsInRows = {19, 21, 23, 25, 27, 29, 31, 33, 35,
                                               35, 33, 31, 29, 27, 25, 23, 21, 19};
    private static final int width = 35;
    private static final int height = 18;

    private static final int[][] START_POINTS = {
        {17, 3}, {9, 6},
        {25, 6}, {9, 11},
        {25, 11}, {17, 14}
    };

    /**
     * @author sestreit
     */
    public TrigonBoard() {
        super(width, height);
    }

    /**
     * @author sestreit
     */
    public int[] getFieldsInRows() {
        return fieldsInRows;
    }

    /**
     * @author sestreit
     */
    public int getWidth() {
        return width;
    }

    /**
     * @author sestreit
     */
    public int getHeight() {
        return height;
    }

    /**
     * @author sestreit
     */
    public int[][] getStartPoints() {
        return START_POINTS;
    }

    /**
     * Initializes the board with OUT_OF_BOUNDS for all cells outside the
     * hexagonal boundary and null for all valid playable cells.
     *
     * @author sestreit
     */
    @Override
    public void initialize() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                board[j][i] = PlayerColor.OUT_OF_BOUNDS;
            }
        }

        for (int i = 0; i < height; i++) {
            int a = (width - fieldsInRows[i]) / 2;
            for (int j = a; j < a + fieldsInRows[i]; j++) {
                board[j][i] = null;
            }
        }
    }

    /**
     * Checks if the cell at (x, y) shares a triangle edge with any cell of the same color.
     * Edge directions differ depending on whether the triangle is tip-up or tip-down.
     *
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
            if (isInsideBounds(nx, ny) && board[nx][ny] == color) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the cell at (x, y) touches a corner of any cell of the same color.
     * Corner directions differ depending on whether the triangle is tip-up or tip-down.
     *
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

    /**
     * @author sestreit
     */
    @Override
    public BlokusMode getMode() {
        return BlokusMode.TRIGON;
    }

    /**
     * Generates all distinct orientations for a Trigon piece by applying all
     * six 60-degree rotations and their mirrors, then deduplicating by normalized
     * point pattern and filtering out any disjoint variants.
     *
     * @author sestreit
     */
    @Override
    public List<Shape> getAllOrientations(Shape shape) {
        List<Shape> result = new ArrayList<>();
        if (!(shape instanceof TrigonShape)) {
            return super.getAllOrientations(shape);
        }
        Shape current = shape;
        for (int i = 0; i < 6; i++) {
            addIfShapeAndNotPresent(result, current);
            addIfShapeAndNotPresent(result, current.mirror());
            current = current.rotate();
        }
        return result;
    }

    /**
     * Adds the given shape to the result list only if it is a connected TrigonShape
     * and no shape with the same normalized key is already present.
     *
     * @author sestreit
     */
    private void addIfShapeAndNotPresent(List<Shape> result, Shape s) {
        if (!(s instanceof TrigonShape ts)) {
            return;
        }
        if (!isShapeConnected(ts)) {
            return;
        }
        String key = shapeKey(ts);
        for (Shape existing : result) {
            if (existing instanceof TrigonShape ets && shapeKey(ets).equals(key)) {
                return;
            }
        }
        result.add(s);
    }

    /**
     * Builds a canonical string key for a TrigonShape by sorting its points
     * and prepending the tip-up flag, used for deduplication.
     *
     * @author sestreit
     */
    private String shapeKey(TrigonShape ts) {
        List<int[]> rc = new ArrayList<>();
        for (Point p : ts.getPointList()) {
            rc.add(new int[] { p.getX(), p.getY() });
        }
        rc.sort((a, b) -> a[0] != b[0]
                ? Integer.compare(a[0], b[0])
                : Integer.compare(a[1], b[1]));
        StringBuilder sb = new StringBuilder();
        sb.append(ts.isTipUpAtOrigin()).append('|');
        for (int[] a : rc) {
            sb.append(a[0]).append(',').append(a[1]).append(';');
        }
        return sb.toString();
    }

    /**
     * Validates a move with Trigon-specific checks: rejects placements whose shape
     * is not edge-connected and ensures the piece orientation matches the board cell parity.
     *
     * @author sestreit
     */
    @Override
    public boolean isValidMove(Piece piece, int x, int y, Player player) {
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
     * Returns true if all points in the shape form a single edge-connected component
     * on the triangle grid. Uses a BFS over triangle-edge adjacency to verify connectivity.
     *
     * @author sestreit
     */
    private boolean isShapeConnected(TrigonShape ts) {
        List<Point> pts = ts.getPointList();
        int n = pts.size();
        if (n <= 1) {
            return true;
        }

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
                if (visited[j]) {
                    continue;
                }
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
     * Checks if the piece covers one of the six Trigon starting coordinates.
     *
     * @author sestreit
     */
    @Override
    protected boolean coversStartCoordinate(Piece piece, int x, int y, PlayerColor color) {
        for (Point point : piece.getShape().getPointList()) {
            int px = x + point.getY();
            int py = y + point.getX();
            for (int[] startPoint : START_POINTS) {
                if (px == startPoint[0] && py == startPoint[1]) {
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
     *
     * @author sestreit
     */
    @Override
    protected int[] getStartCoordinate(PlayerColor color) {
        return null;
    }

    /**
     * Creates a deep copy of this board so the AI can simulate moves without
     * changing the real game state.
     *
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