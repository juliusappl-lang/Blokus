package de.blokus.trigon;

import de.blokus.game.Point;
import de.blokus.game.Shape;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates all Trigon shapes and contains the rotation and mirroring methods.
 *
 * @author sestreit
 */
public class TrigonShape extends Shape {
    private final boolean tipUpAtOrigin;

    /**
     * @author sestreit
     */
    public TrigonShape(int value, List<Point> pointList, int idNumber, boolean tipUpAtOrigin) {
        super(value, pointList, idNumber);
        this.tipUpAtOrigin = tipUpAtOrigin;
    }

    /**
     * @author sestreit
     */
    public boolean isTipUpAtOrigin() {
        return tipUpAtOrigin;
    }

    /**
     * Rotates the shape 60 degrees counter-clockwise on the triangle grid.
     * Rotating the three integer-grid vertices of every triangle keeps edge
     * adjacency exact; centroid snapping can split connected pieces apart.
     *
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
     *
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

    /**
     * Mirrors one triangle vertex across the vertical axis.
     *
     * @author sagarip
     */
    private static void mirrorVertex(int[] vertex) {
        vertex[0] = -vertex[0];
    }

    /**
     * Builds the three corner points for one triangle cell.
     *
     * @author sagarip
     */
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

    /**
     * Rotates one vertex using the triangle grid coordinate system.
     *
     * @author sagarip
     */
    private static void rotateVertexCounterClockwise(int[] vertex) {
        int i = (vertex[0] + vertex[1] - 1) / 2;
        int j = vertex[1];
        int rotatedI = i - j;
        int rotatedJ = i;
        vertex[0] = 1 + (2 * rotatedI) - rotatedJ;
        vertex[1] = rotatedJ;
    }

    /**
     * Finds the triangle cell that belongs to the transformed vertices.
     *
     * @author sagarip
     */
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

    /**
     * Moves all transformed cells back so the shape starts at row and column zero.
     *
     * @author sagarip
     */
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

        /**
         * Stores one transformed triangle cell with its position and direction.
         *
         * @author sagarip
         */
        RotatedCell(int row, int col, boolean tipUp) {
            this.row = row;
            this.col = col;
            this.tipUp = tipUp;
        }
    }

    /**
     * Returns this shape after applying mirror (if requested) then rotation.
     * Uses 6 rotation steps (60° each) instead of 4.
     *
     * @author juliappl
     */
    @Override
    public TrigonShape resolve(int rotationSteps, boolean doMirror) {
        TrigonShape s = doMirror ? (TrigonShape) this.mirror() : this;
        int steps = Math.floorMod(rotationSteps, 6);
        for (int i = 0; i < steps; i++) s = (TrigonShape) s.rotate();
        return s;
    }

    /**
     * One triangle piece worth 1 score point.
     *
     * @author sestreit
     */
    public static TrigonShape createShape1() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        return new TrigonShape(1, pointList, 101, false);
    }

    /**
     * Two triangle line worth 2 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape2() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        return new TrigonShape(2, pointList, 102, false);
    }

    /**
     * Three triangle line worth 3 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape3() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        return new TrigonShape(3, pointList, 103, false);
    }

    /**
     * Four triangle line worth 4 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape4() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        return new TrigonShape(4, pointList, 104, false);
    }

    /**
     * Four triangle T-shape worth 4 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape5() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        return new TrigonShape(4, pointList, 105, false);
    }

    /**
     * Four triangle L-shape worth 4 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape6() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        return new TrigonShape(4, pointList, 106, true);
    }

    /**
     * Five triangle line worth 5 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape7() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(0, 4));
        return new TrigonShape(5, pointList, 107, false);
    }

    /**
     * Five triangle T-shape worth 5 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape8() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        return new TrigonShape(5, pointList, 108, false);
    }

    /**
     * Five triangle U-shape worth 5 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape9() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        return new TrigonShape(5, pointList, 109, true);
    }

    /**
     * Five triangle L-shape worth 5 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape10() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(1, 3));
        return new TrigonShape(5, pointList, 110, false);
    }

    /**
     * Six triangle line worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape11() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(0, 4));
        pointList.add(new Point(0, 5));
        return new TrigonShape(6, pointList, 111, false);
    }

    /**
     * Six triangle T-shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape12() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(0, 4));
        return new TrigonShape(6, pointList, 112, false);
    }

    /**
     * Six triangle double-row shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape13() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        return new TrigonShape(6, pointList, 113, true);
    }

    /**
     * Six triangle L-shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape14() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(0, 4));
        pointList.add(new Point(1, 4));
        return new TrigonShape(6, pointList, 114, true);
    }

    /**
     * Six triangle T-shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape15() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(0, 4));
        return new TrigonShape(6, pointList, 115, true);
    }

    /**
     * Six triangle P-shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape16() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        return new TrigonShape(6, pointList, 116, false);
    }

    /**
     * Six triangle S-shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape17() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(1, 3));
        return new TrigonShape(6, pointList, 117, false);
    }

    /**
     * Six triangle Z-shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape18() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(0, 3));
        return new TrigonShape(6, pointList, 118, true);
    }

    /**
     * Six triangle double-row shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape19() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        return new TrigonShape(6, pointList, 119, false);
    }

    /**
     * Six triangle staircase shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape20() {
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
     * Six triangle L-shape with tail worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape21() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(1, 3));
        pointList.add(new Point(1, 4));
        return new TrigonShape(6, pointList, 121, false);
    }

    /**
     * Six triangle S-shape worth 6 score points.
     *
     * @author sestreit
     */
    public static TrigonShape createShape22() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(1, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(0, 3));
        return new TrigonShape(6, pointList, 122, true);
    }
}