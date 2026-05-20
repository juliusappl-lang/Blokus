package de.blokus.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Blokus piece shape defined by a list of grid points.
 *
 * @author sagarip
 */
public class Shape {
    private int value;
    private List<Point> pointList;
    private int idNumber;

    /**
     * Creates a shape with its value, occupied points and piece id.
     *
     * @author sagarip
     */
    public Shape(int value, List<Point> pointList, int idNumber) {
        this.value = value;
        this.pointList = pointList;
        this.idNumber = idNumber;
    }

    /**
     * @author sagarip
     */
    public int getValue() {
        return value;
    }

    /**
     * @author sagarip
     */
    public List<Point> getPointList() {
        return pointList;
    }

    /**
     * @author sagarip
     */
    public int getIdNumber() {
        return idNumber;
    }

    /**
     * Rotates the shape 90 degrees clockwise.
     *
     * @author sestreit
     */
    public Shape rotate() {
        List<Point> rotatedPoints = new ArrayList<>();
        for (Point point : pointList) {
            int newX = point.getY();
            int newY = -point.getX();
            rotatedPoints.add(new Point(newX, newY));
        }
        return normalizeBackToOrigin(rotatedPoints);
    }

    /**
     * Mirrors the shape vertically by negating each point's y coordinate.
     *
     * @author sestreit
     */
    public Shape mirror() {
        List<Point> mirroredPoints = new ArrayList<>();
        for (Point point : pointList) {
            int newX = point.getX();
            int newY = -point.getY();
            mirroredPoints.add(new Point(newX, newY));
        }
        return normalizeBackToOrigin(mirroredPoints);
    }

    /**
     * Returns this shape after applying mirror (if requested) then rotation.
     * Mirror is applied first to match backend convention.
     *
     * @author juliappl
     */
    public Shape resolve(int rotationSteps, boolean doMirror) {
        Shape s = doMirror ? this.mirror() : this;
        int steps = Math.floorMod(rotationSteps, 4);
        for (int i = 0; i < steps; i++) s = s.rotate();
        return s;
    }

    /**
     * Converts the point list to a 2-D boolean grid (row = x, col = y).
     * Useful for grid-based rendering in the frontend.
     *
     * @author juliappl
     */
    public boolean[][] toGrid() {
        int maxRow = 0, maxCol = 0;
        for (Point p : pointList) {
            if (p.getX() > maxRow) maxRow = p.getX();
            if (p.getY() > maxCol) maxCol = p.getY();
        }
        boolean[][] grid = new boolean[maxRow + 1][maxCol + 1];
        for (Point p : pointList) grid[p.getX()][p.getY()] = true;
        return grid;
    }

    /**
     * Translates all points so the minimum row and column become zero.
     *
     * @author sestreit
     */
    private Shape normalizeBackToOrigin(List<Point> pointList) {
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
        return new Shape(value, normalizedPoints, idNumber);
    }

    /**
     * One piece square worth 1 score point.
     *
     * @author sagarip
     */
    public static Shape createOnePieceSquare() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        return new Shape(1, pointList, 1);
    }

    /**
     * Two piece I-shape worth 2 score points.
     *
     * @author sagarip
     */
    public static Shape createTwoPieceLine() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        return new Shape(2, pointList, 2);
    }

    /**
     * Three piece I-shape worth 3 score points.
     *
     * @author sagarip
     */
    public static Shape createThreePieceLine() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        return new Shape(3, pointList, 3);
    }

    /**
     * Three piece L-shape worth 3 score points.
     *
     * @author sagarip
     */
    public static Shape createThreePieceL() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        return new Shape(3, pointList, 4);
    }

    /**
     * Four piece I-shape worth 4 score points.
     *
     * @author sagarip
     */
    public static Shape createFourPieceLine() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        return new Shape(4, pointList, 5);
    }

    /**
     * Four piece L-shape worth 4 score points.
     *
     * @author sagarip
     */
    public static Shape createFourPieceL() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        return new Shape(4, pointList, 6);
    }

    /**
     * Four piece T-shape worth 4 score points.
     *
     * @author sagarip
     */
    public static Shape createFourPieceT() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 1));
        return new Shape(4, pointList, 7);
    }

    /**
     * Four piece square worth 4 score points.
     *
     * @author sagarip
     */
    public static Shape createFourPieceSquare() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(1, 1));
        return new Shape(4, pointList, 8);
    }

    /**
     * Four piece Z-shape worth 4 score points.
     *
     * @author sagarip
     */
    public static Shape createFourPieceZ() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(2, 1));
        return new Shape(4, pointList, 9);
    }

    /**
     * Five piece I-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceI() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(0, 4));
        return new Shape(5, pointList, 10);
    }

    /**
     * Five piece L-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceL() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(1, 3));
        return new Shape(5, pointList, 11);
    }

    /**
     * Five piece N-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceN() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(1, 3));
        return new Shape(5, pointList, 12);
    }

    /**
     * Five piece P-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceP() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        return new Shape(5, pointList, 13);
    }

    /**
     * Five piece U-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceU() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(1, 2));
        return new Shape(5, pointList, 14);
    }

    /**
     * Five piece F-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceF() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(0, 3));
        pointList.add(new Point(1, 2));
        return new Shape(5, pointList, 15);
    }

    /**
     * Five piece T-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceT() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(2, 2));
        return new Shape(5, pointList, 16);
    }

    /**
     * Five piece V-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceV() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(0, 2));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(2, 2));
        return new Shape(5, pointList, 17);
    }

    /**
     * Five piece W-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceW() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(2, 2));
        pointList.add(new Point(1, 2));
        return new Shape(5, pointList, 18);
    }

    /**
     * Five piece Z-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceZ() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 0));
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(2, 1));
        pointList.add(new Point(2, 2));
        return new Shape(5, pointList, 19);
    }

    /**
     * Five piece Y-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createFivePieceY() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(1, 0));
        pointList.add(new Point(2, 0));
        return new Shape(5, pointList, 20);
    }

    /**
     * Five piece X-shape worth 5 score points.
     *
     * @author sagarip
     */
    public static Shape createX() {
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(2, 1));
        pointList.add(new Point(1, 2));
        pointList.add(new Point(1, 0));
        return new Shape(5, pointList, 21);
    }
}