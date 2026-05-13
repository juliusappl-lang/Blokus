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
     * Rotates the shape 60° counter-clockwise using true triangle-grid geometry.
     * Each piece cell is mapped to its centroid in Cartesian space, rotated,
     * then snapped back to the nearest triangle cell. This must match the
     * frontend rotation exactly (TrigonGameScreenController.rotate) so that
     * placements computed on either side describe the same shape.
     */
    @Override
    public Shape rotate() {
        final double H = Math.sqrt(3) / 2.0;
        final double COS60 = 0.5;
        final double SIN60 = H;
        boolean newTipUp = !tipUpAtOrigin;

        List<Point> rotated = new ArrayList<>();
        for (Point p : getPointList()) {
            int r = p.getX();
            int c = p.getY();
            boolean tipUpAbs = (((r + c) & 1) == 0) == tipUpAtOrigin;
            double x = c * 0.5;
            double y = r * H + (tipUpAbs ? H / 3.0 : 2.0 * H / 3.0);
            double xr = x * COS60 - y * SIN60;
            double yr = x * SIN60 + y * COS60;
            int[] rc = cartesianToCell(xr, yr, newTipUp);
            rotated.add(new Point(rc[0], rc[1]));
        }
        return normalizeBackToOrigin(rotated, newTipUp);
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
