/**
 * @author sestreit
 */
package de.blokus.trigon;

import de.blokus.game.Shape;
import de.blokus.game.Point;
import java.util.List;
import java.util.ArrayList;

/**
 * This class creates all Trigon shapes and contains the rotation and mirroring methods
 * @author sestreit
 */
public class TrigonShape extends Shape {
    private final boolean tipUpAtOrigin;

    public TrigonShape(int value, List<Point> pointList, int idNumber, boolean tipUpAtOrigin) {
        super(value, pointList, idNumber);
        this.tipUpAtOrigin = tipUpAtOrigin;
    }

    public boolean isTipUpAtOrigin() {
        return tipUpAtOrigin;
    }

    /**
     * Rotates the shape 60 degrees counter-clockwise on the triangle grid.
     * Rotating the three integer-grid vertices of every triangle keeps edge
     * adjacency exact; centroid snapping can split connected pieces apart.
     * @author sestreit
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

    /**
     * Mirrors the shape across the vertical axis (col -> -col), preserving
     * triangle geometry. Uses the same pixel-centroid mapping as rotate() so
     * the result remains edge-connected.
     * @author sestreit
     */
    @Override
    public Shape mirror() {
        List<RotatedCell> mirroredCells = new ArrayList<>();

        for (Point p : getPointList()) {
            int row = p.getX();
            int col = p.getY() + (tipUpAtOrigin ? 0 : 1);

            boolean tipUp = ((row + col) & 1) == 0;
            int[][] vertices = triangleVertices(row, col, tipUp);

            for (int[] vertex : vertices) {
                mirrorVertex(vertex);
            }

            mirroredCells.add(cellFromVertices(vertices));
        }

        return normalizeCellsBackToOrigin(mirroredCells);
    }

    // @author sagarip
    // Mirrors one triangle vertex across the vertical axis.
    private static void mirrorVertex(int[] vertex) {
        vertex[0] = -vertex[0];
    }

    // @author sagarip
    // Builds the three corner points for one triangle cell.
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
     * Vertices are converted from screen style coordinates into the oblique
     * lattice basis. There a 60 degree turn is a simple coordinate change.
     */
    // @author sagarip
    // Rotates one vertex using the triangle grid coordinate system.
    private static void rotateVertexCounterClockwise(int[] vertex) {
        int i = (vertex[0] + vertex[1] - 1) / 2;
        int j = vertex[1];
        int rotatedI = i - j;
        int rotatedJ = i;
        vertex[0] = 1 + (2 * rotatedI) - rotatedJ;
        vertex[1] = rotatedJ;
    }

    // @author sagarip
    // Finds the triangle cell that belongs to the transformed vertices.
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

    // @author sagarip
    // Moves all transformed cells back so the shape starts at row and column zero.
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

        // @author sagarip
        // Stores one transformed triangle cell with its position and direction.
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

    // ----- 1 Triangle -----

    /**
     * One piece triangle, with 1 score point
     * @author sestreit
     */
    public static TrigonShape createShape1(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        return new TrigonShape(1, pointList, 101, false);
    }

    // ----- 2 Triangles -----

    /**
     * Two piece line, with 2 score points
     * Points are (row, col) to match frontend convention and placePiece's
     * board[anchorCol + p.y][anchorRow + p.x] addressing.
     * @author sestreit
     */
    public static TrigonShape createShape2(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        return new TrigonShape(2, pointList, 102, false);
    }

    // ----- 3 Triangles ------

    /**
     * Three piece line, with 3 score points
     * @author sestreit
     */
    public static TrigonShape createShape3(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        return new TrigonShape(3, pointList, 103, false);
    }

    // ----- 4 Triangles -----

    /**
     * Four piece line, with 4 score points
     * @author sestreit
     */
    public static TrigonShape createShape4(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        return new TrigonShape(4, pointList, 104, false);
    }

    /**
     * Four piece triangle, with 4 score points
     *     * * *
     *       *
     * @author sestreit
     */
    public static TrigonShape createShape5(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(0,2));
        return new TrigonShape(4, pointList, 105, false);
    }

    /**
     * Four piece, with 4 score points
     *     * * *
     *         *
     * @author sestreit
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

    /**
     * Five piece line, with 5 score points
     * @author sestreit
     */
    public static TrigonShape createShape7(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        pointList.add(new Point(0,3));
        pointList.add(new Point(0,4));
        return new TrigonShape(5, pointList, 107, false);
    }

    /**
     * Five piece, with 5 score points
     *     * * * *
     *       *
     * @author sestreit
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

    /**
     * Five piece, with 5 score points
     *     * * *
     *     *   *
     * @author sestreit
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

    /**
     * Five piece, with 5 score points
     *     * * * *
     *           *
     * @author sestreit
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

    /**
     * Six piece line, with 6 score points
     * @author sestreit
     */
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

    /**
     * Six piece, with 6 score points
     *     * * * * *
     *       *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * *
     *     * * *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * * * *
     *             *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * * * *
     *         *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * * *
     *     * *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * * *
     *         * *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * * *
     *       * *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * *
     *     * * *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * *
     *         * * *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * * *
     *           * *
     * @author sestreit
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

    /**
     * Six piece, with 6 score points
     *     * * *
     *       * * *
     * @author sestreit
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
