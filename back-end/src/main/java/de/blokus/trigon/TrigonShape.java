//@author sestreit
package de.blokus.trigon;

import de.blokus.game.Shape;
import de.blokus.game.Point;
import java.util.List;
import java.util.ArrayList;

//This class creates all Trigon shapes and contains the rotation and mirroring methods
public class TrigonShape extends Shape {
    private final boolean tipUpAtOrigin;

    public TrigonShape(int value, List<Point> pointList, int idNumber, boolean tipUpAtOrigin) {
        super(value, pointList, idNumber);
        this.tipUpAtOrigin = tipUpAtOrigin;
    }

    public boolean isTipUpAtOrigin() {
        return tipUpAtOrigin;
    }

    //@author sestreit
    /*
     * Rotates the shape 60 degrees counter-clockwise on the triangle grid.
     * Rotating the three integer-grid vertices of every triangle keeps edge
     * adjacency exact; centroid snapping can split connected pieces apart.
     */
    @Override
    public Shape rotate() {
        List<RotatedCell> rotatedCells = new ArrayList<>();
        for (Point p : getPointList()) {
            int r = p.getX();
            int c = p.getY() + (tipUpAtOrigin ? 0 : 1);
            boolean tipUp = ((r + c) & 1) == 0;
            int[][] vertices = triangleVertices(r, c, tipUp);
            for (int[] vertex : vertices) {
                rotateVertexCounterClockwise(vertex);
            }
            rotatedCells.add(cellFromVertices(vertices));
        }
        return normalizeCellsBackToOrigin(rotatedCells);
    }

    //@author sestreit
    /*
     * Mirrors the shape across the vertical axis (col -> -col), preserving
     * triangle geometry. Uses the same pixel-centroid mapping as rotate() so
     * the result remains edge-connected.
     */
    @Override
    public Shape mirror() {
        final double H = Math.sqrt(3) / 2.0;
        boolean newTipUp = tipUpAtOrigin;

        List<Point> mirrored = new ArrayList<>();
        for (Point p : getPointList()) {
            int r = p.getX();
            int c = p.getY();
            boolean tipUpAbs = (((r + c) & 1) == 0) == tipUpAtOrigin;
            double x = c * 0.5;
            double y = r * H + (tipUpAbs ? H / 3.0 : 2.0 * H / 3.0);
            double xm = -x;
            double ym = y;
            int[] rc = cartesianToCell(xm, ym, newTipUp);
            mirrored.add(new Point(rc[0], rc[1]));
        }
        return normalizeBackToOrigin(mirrored, newTipUp);
    }

    //@author sestreit
    private static int[] cartesianToCell(double x, double y, boolean tipUpOrigin) {
        final double H = Math.sqrt(3) / 2.0;
        int bestRow = 0, bestCol = 0;
        double bestDist = Double.POSITIVE_INFINITY;
        int rGuess = (int) Math.round(y / H);
        int cGuess = (int) Math.round(x / 0.5);
        for (int dr = -2; dr <= 2; dr++) {
            for (int dc = -3; dc <= 3; dc++) {
                int r = rGuess + dr;
                int c = cGuess + dc;
                boolean tipUpAbs = (((r + c) & 1) == 0) == tipUpOrigin;
                double cx = c * 0.5;
                double cy = r * H + (tipUpAbs ? H / 3.0 : 2.0 * H / 3.0);
                double d = (cx - x) * (cx - x) + (cy - y) * (cy - y);
                if (d < bestDist) {
                    bestDist = d;
                    bestRow = r;
                    bestCol = c;
                }
            }
        }
        return new int[] { bestRow, bestCol };
    }
    private static int[][] triangleVertices(int row, int col, boolean tipUp) {
        if (tipUp) {
            return new int[][] {
                    { col, row + 1 },
                    { col + 1, row },
                    { col + 2, row + 1 }
            };
        }
        return new int[][] {
                { col, row },
                { col + 2, row },
                { col + 1, row + 1 }
        };
    }
    /*
     * Vertices are converted from screen-style (x2, y) into the oblique lattice
     * basis (i, j), where a 60 degree turn is simply (i, j) -> (i - j, i).
     */
    private static void rotateVertexCounterClockwise(int[] vertex) {
        int i = (vertex[0] + vertex[1] - 1) / 2;
        int j = vertex[1];
        int rotatedI = i - j;
        int rotatedJ = i;
        vertex[0] = 1 + (2 * rotatedI) - rotatedJ;
        vertex[1] = rotatedJ;
    }

    private static RotatedCell cellFromVertices(int[][] vertices) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minYCount = 0;

        for (int[] vertex : vertices) {
            minX = Math.min(minX, vertex[0]);
            if (vertex[1] < minY) {
                minY = vertex[1];
                minYCount = 1;
            } else if (vertex[1] == minY) {
                minYCount++;
            }
        }

        return new RotatedCell(minY, minX, minYCount == 1);
    }

    private TrigonShape normalizeCellsBackToOrigin(List<RotatedCell> cells) {
        int minRow = Integer.MAX_VALUE;
        int minCol = Integer.MAX_VALUE;
        for (RotatedCell cell : cells) {
            minRow = Math.min(minRow, cell.row);
            minCol = Math.min(minCol, cell.col);
        }

        List<Point> normalizedPoints = new ArrayList<>();
        for (RotatedCell cell : cells) {
            normalizedPoints.add(new Point(cell.row - minRow, cell.col - minCol));
        }

        RotatedCell first = cells.get(0);
        int normalizedRow = first.row - minRow;
        int normalizedCol = first.col - minCol;
        boolean newTipUpAtOrigin = (((normalizedRow + normalizedCol) & 1) == 0)
                ? first.tipUp
                : !first.tipUp;
        return new TrigonShape(getValue(), normalizedPoints, getIdNumber(), newTipUpAtOrigin);
    }

    private static final class RotatedCell {
        final int row;
        final int col;
        final boolean tipUp;

        RotatedCell(int row, int col, boolean tipUp) {
            this.row = row;
            this.col = col;
            this.tipUp = tipUp;
        }
    }

    /**
     * Returns this shape after applying mirror (if requested) then rotation.
     * Uses 6 rotation steps (60° each) instead of 4.
     * @author juliappl
     */
    @Override
    public TrigonShape resolve(int rotationSteps, boolean doMirror) {
        TrigonShape s = doMirror ? (TrigonShape) this.mirror() : this;
        int steps = Math.floorMod(rotationSteps, 6);
        for (int i = 0; i < steps; i++) s = (TrigonShape) s.rotate();
        return s;
    }

    //@author sestreit
    /*
     * Shifts the point cloud so the minimum row and col are zero. If the shift
     * (minX, minY) has odd parity sum, the origin cell's absolute tip changes,
     * so newTipUpAtOrigin is flipped to keep every cell's absolute orientation
     * identical. Must match frontend TrigonPieceShape.normalize exactly.
     */
    private TrigonShape normalizeBackToOrigin(List<Point> pointList, boolean newTipUpAtOrigin) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;

        for (Point point : pointList) {
            if (point.getX() < minX) {
                minX = point.getX();
            }
            if (point.getY() < minY) {
                minY = point.getY();
            }
        }

        List<Point> normalizedPoints = new ArrayList<>();
        for (Point point : pointList) {
            int newX = point.getX() - minX;
            int newY = point.getY() - minY;
            normalizedPoints.add(new Point(newX, newY));
        }

        boolean adjustedTip = (((minX + minY) & 1) == 0) ? newTipUpAtOrigin : !newTipUpAtOrigin;
        return new TrigonShape(getValue(), normalizedPoints, getIdNumber(), adjustedTip);
    }

    // ----- 1 Triangle -----

    //@author sestreit
    //One piece triangle, with 1 score point
    public static TrigonShape createShape1(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        return new TrigonShape(1, pointList, 101, false);
    }

    // ----- 2 Triangles -----

    //@author sestreit
    //Two piece line, with 2 score points
    // Points are (row, col) to match frontend convention and placePiece's
    // board[anchorCol + p.y][anchorRow + p.x] addressing.
    public static TrigonShape createShape2(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        return new TrigonShape(2, pointList, 102, false);
    }

    // ----- 3 Triangles ------

    //@author sestreit
    //Three piece line, with 3 score points
    public static TrigonShape createShape3(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        return new TrigonShape(3, pointList, 103, false);
    }

    // ----- 4 Triangles -----

    //@author sestreit
    //Four piece line, with 4 score points
    public static TrigonShape createShape4(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        return new TrigonShape(4, pointList, 104, false);
    }

    //@author sestreit
    /*Four piece triangle, with 4 score points
        * * *
          *
    */
    public static TrigonShape createShape5(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        return new TrigonShape(4, pointList, 105, false);
    }

    //@author sestreit
    /*Four piece, with 4 score points
        * * *
            *
    */
    public static TrigonShape createShape6(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        return new TrigonShape(4, pointList, 106, true);
    }

    // ----- 5 Triangles -----

    //@author sestreit
    //Five piece line, with 5 score points
    public static TrigonShape createShape7(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(0,4));
        return new TrigonShape(5, pointList, 107, false);
    }

     //@author sestreit
    /*Five piece, with 5 score points
        * * * *
          *
    */
    public static TrigonShape createShape8(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        return new TrigonShape(5, pointList, 108, false);
    }

    //@author sestreit
    /*Five piece, with 5 score points
        * * *
        *   *
    */
    public static TrigonShape createShape9(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        return new TrigonShape(5, pointList, 109, true);
    }

    //@author sestreit
    /*Five piece, with 5 score points
        * * * *
              *
    */
    public static TrigonShape createShape10(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(1,3));
        return new TrigonShape(5, pointList, 110, false);
    }

    // ----- 6 Triangles -----

    //@author sestreit
    //Six piece line, with 6 score points
    public static TrigonShape createShape11(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(0,4));
        pointList.add(new Point(0,5));
        return new TrigonShape(6, pointList, 111, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * * *
          *
    */
    public static TrigonShape createShape12(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(0,4));
        return new TrigonShape(6, pointList, 112, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * *
        * * *
    */
    public static TrigonShape createShape13(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        return new TrigonShape(6, pointList, 113, true);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * * *
                *
    */
    public static TrigonShape createShape14(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(0,4));
        pointList.add(new Point(1,4));
        return new TrigonShape(6, pointList, 114, true);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * * *
            *
    */
    public static TrigonShape createShape15(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(0,4));
        return new TrigonShape(6, pointList, 115, true);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * *
        * *
    */
    public static TrigonShape createShape16(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        return new TrigonShape(6, pointList, 116, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * *
            * *
    */
    public static TrigonShape createShape17(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(1,3));
        return new TrigonShape(6, pointList, 117, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * *
          * *
    */
    public static TrigonShape createShape18(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        pointList.add(new Point(0,3));
        return new TrigonShape(6, pointList, 118, true);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * *
        * * *
    */
    public static TrigonShape createShape19(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        return new TrigonShape(6, pointList, 119, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * *
            * * *
    */
    public static TrigonShape createShape20(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(1, 0));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(0, 4));
        return new TrigonShape(6, pointList, 120, true);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * *
              * *
    */
    public static TrigonShape createShape21(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(1,3));
        pointList.add(new Point(1,4));
        return new TrigonShape(6, pointList, 121, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * *
          * * *
    */
    public static TrigonShape createShape22(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(1,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2));
        pointList.add(new Point(0,3));
        return new TrigonShape(6, pointList, 122, true);
    }
}
