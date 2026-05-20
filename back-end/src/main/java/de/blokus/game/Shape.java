package de.blokus.game;

import java.util.ArrayList;
import java.util.List;

public class Shape {
    private int value;  // one square equals one point for the Score
    private List<Point> pointList;
    private int idNumber; 

    // @author sagarip
    // Creates a shape with its value, occupied points and piece id.
    public Shape(int value, List<Point> pointList, int idNumber) {
        this.value = value; 
        this.pointList = pointList;
        this.idNumber = idNumber; 

    }

    // @author sagarip
    // Returns how many board cells this shape is worth.
    public int getValue() {
        return  value;
    }

    // @author sagarip
    // Returns the grid points that make up this shape.
    public List<Point> getPointList() {
        return pointList;
    }

    // @author sagarip
    // Returns the id used to identify this shape.
    public int getIdNumber() {
        return idNumber;
    }

    /**
     * This method rotates the shape 90 degrees clockwise.
     * @author sestreit
     */
    public Shape rotate(){
        List<Point> rotatedPoints = new ArrayList<>();
        for (Point point : pointList) {
            int newX = point.getY();
            int newY = -point.getX();
            rotatedPoints.add(new Point(newX, newY));
        }
        return normalizeBackToOrigin(rotatedPoints);
    }
    
    /**
     * This method mirrors the shape vertically.
     * This is done by changing the x coordinate to the negative x coordinate.
     * @author sestreit
     */
    public Shape mirror(){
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
     * Idea: This method normalizes the shape back to the origin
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

    // @author sagarip
    // One piece square, with 1 score point
    public static Shape createOnePieceSquare() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0)); 
        return new Shape(1, pointList,1); 
    }
    // @author sagarip
    // Creates I --> 2 piece
    public static Shape createTwoPieceLine() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1)); 
        return new Shape(2, pointList, 2);
    }
    // @author sagarip
    // Creates I --> 3 piece
    public static Shape createThreePieceLine() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2));
        return new Shape(3, pointList,3);
    }
    // @author sagarip
    // Creates L  --> 3 Piece
    public static Shape createThreePieceL() { 
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        return new Shape(3, pointList,4);
    }
    // @author sagarip
    // Creates I --> 4 piece
    public static Shape createFourPieceLine(){
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(0,3));
        return new Shape(4, pointList,5);
    }
    // @author sagarip
    // Creates L --> 4 piece
    public static Shape createFourPieceL() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(1,2)); 
        return new Shape(4, pointList,6);
    }
    // @author sagarip
    /*                   *
    // Creates shape -->  * *
                         *    */

    public static Shape createFourPieceT() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(1,1)); 
        return new Shape(4, pointList,7);
    }
    // @author sagarip
    // Creates Square --> 4 piece
    public static Shape createFourPieceSquare() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,0)); 
        pointList.add(new Point(1,1)); 
        return new Shape(4, pointList,8);
    }
    // @author sagarip
    /*                                  * *
    Creates  (4 piece)  this shape  -->   * *   
     */

    public static Shape createFourPieceZ() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1)); 
        pointList.add(new Point(2,1)); 
        return new Shape(4, pointList,9);
    }
    // @author sagarip
    // Creates line like I -> 5 piece
    public static Shape createFivePieceI() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(0,3));
        pointList.add(new Point(0,4)); 
        return new Shape(5, pointList,10);
    }
    // @author sagarip
    // Creates L -> 5 piece
    public static Shape createFivePieceL() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(0,3));
        pointList.add(new Point(1,3)); 
        return new Shape(5, pointList,11);
    }
    // @author sagarip
    /* Creates this shape  N : 
                    *
                    *
                    * *
                      * 
     */
    public static Shape createFivePieceN() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(1,2)); 
        pointList.add(new Point(1,3));       
        return new Shape(5, pointList,12);
    }

    // @author sagarip
     /* Creates this shape P : 
                    
                        *
                        * *
                        * *
     */
    public static Shape createFivePieceP() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1)); 
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,2)); 
        return new Shape(5, pointList,13);
    }
    // @author sagarip
    /*
    Creates the shape U :
            * *
            *
            * *
    */
    public static Shape createFivePieceU() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,2)); 
        return new Shape(5, pointList,14);
    }
    // @author sagarip
    /*
    Creates the shape F : 
                    *
                    *
                    * *
                    *
    */
    public static Shape createFivePieceF() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(0,3));
        pointList.add(new Point(1,2)); 
        return new Shape(5, pointList,15);
    }
    // @author sagarip
    /*
    Creates the shape T : 
                  *
                  *
                * * *
    */
    public static Shape createFivePieceT() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,2));
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1)); 
        pointList.add(new Point(1,2));
        pointList.add(new Point(2,2)); 
        return new Shape(5, pointList,16);
    }
    // @author sagarip
    /*
        Creates the shape V : 

                *
                *
                * * * 
                
         */
    public static Shape createFivePieceV() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(0,2)); 
        pointList.add(new Point(1,2));
        pointList.add(new Point(2,2)); 
        return new Shape(5, pointList,17);
    }
    // @author sagarip
    /*
    Creates the shape W : 
        *
        * *
          * *

    */

    public static Shape createFivePieceW() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1)); 
        pointList.add(new Point(2,2));
        pointList.add(new Point(1,2)); 
        return new Shape(5, pointList,18);
    }

    // @author sagarip
    /*
    Creates the shape Z : 
        *
        * * *
            * 
    */
    public static Shape createFivePieceZ() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,0));
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1)); 
        pointList.add(new Point(2,1));
        pointList.add(new Point(2,2)); 
        return new Shape(5, pointList,19);
    }
    // @author sagarip
    /*
    Creates the shape Y : 

             * *
           * *
             *
    */
    public static Shape createFivePieceY() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(1,2)); 
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0)); 
        return new Shape(5, pointList,20);
    }
    // @author sagarip
    /* 

    Creates the shape X : 
        *
      * * *
        *

    */
    public static Shape createX() {
        List<Point> pointList = new ArrayList<>(); 
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,1)); 
        pointList.add(new Point(1,2));
        pointList.add(new Point(1,0)); 
        return new Shape(5, pointList,21);
    }

    
    
}
