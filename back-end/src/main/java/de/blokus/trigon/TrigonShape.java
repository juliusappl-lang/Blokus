//@author sestreit
package de.blokus.trigon;

import de.blokus.game.Shape;
import de.blokus.game.Point;
import java.util.List;
import java.util.ArrayList;

//This class creates all Trigon shapes and contains the rotation and mirroring methods
public class TrigonShape extends Shape {
    private int value;
    private List<Point> pointList;
    private int idNumber;
    private final boolean tipUpAtOrigin;
    
    public TrigonShape(int value, List<Point> pointList, int idNumber, boolean tipUpAtOrigin) {
        super(value, pointList, idNumber);
        this.tipUpAtOrigin = tipUpAtOrigin;
    }

    public int getValue() {
        return value;
    }

    public List<Point> getPointList() {
        return pointList;
    }

    public int getIdNumber() {
        return idNumber;
    }

    public boolean isTipUpAtOrigin() {
        return tipUpAtOrigin;
    }

    //@author sestreit
    //This method rotates the shape 60 degrees
    @Override
    public Shape rotate() {
        List<Point> rotatedPoints = new ArrayList<>();
        for (Point p : getPointList()) {
            int x = p.getX();
            int y = p.getY();
            int newX = x - y;
            int newY = x; 
            rotatedPoints.add(new Point(newX, newY));
        }
        return normalizeBackToOrigin(rotatedPoints, !tipUpAtOrigin);
    }
    
    //@author sestreit
    //This method mirrors the shape horizontally
    @Override
    public Shape mirror() {
        List<Point> mirroredPoints = new ArrayList<>();
        for (Point p : getPointList()) {
            int newX = p.getX();
            int newY = -p.getY();
            mirroredPoints.add(new Point(newX, newY));
        }
        return normalizeBackToOrigin(mirroredPoints, !tipUpAtOrigin);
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
    //This method normalizes the shape back to origin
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

        return new TrigonShape(getValue(), normalizedPoints, getIdNumber(), newTipUpAtOrigin);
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
    public static TrigonShape createShape2(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        return new TrigonShape(2, pointList, 102, false);
    }

    // ----- 3 Triangles ------

    //@author sestreit
    //Three piece line, with 3 score points
    public static TrigonShape createShape3(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        return new TrigonShape(3, pointList, 103, false);  
    }

    // ----- 4 Triangles -----

    //@author sestreit
    //Four piece line, with 4 score points
    public static TrigonShape createShape4(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(3,0));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
        return new TrigonShape(4, pointList, 106, true);
    }

    // ----- 5 Triangles -----

    //@author sestreit
    //Five piece line, with 5 score points
    public static TrigonShape createShape7(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(3,0));
        pointList.add(new Point(4,0));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));          
        pointList.add(new Point(3,0));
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
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(3,0));          
        pointList.add(new Point(3,1));
        return new TrigonShape(5, pointList, 110, false);
    }

    // ----- 6 Triangles -----

    //@author sestreit
    //Six piece line, with 6 score points
    public static TrigonShape createShape11(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,0));
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(3,0));
        pointList.add(new Point(4,0));
        pointList.add(new Point(5,0));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));        
        pointList.add(new Point(3,0));      
        pointList.add(new Point(4,0));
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
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(3,0));
        pointList.add(new Point(4,0));
        pointList.add(new Point(4,1));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
        pointList.add(new Point(3,0));
        pointList.add(new Point(4,0));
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
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));
        pointList.add(new Point(3,0));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
        pointList.add(new Point(3,0));
        pointList.add(new Point(3,1));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
        pointList.add(new Point(3,0));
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
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
        return new TrigonShape(6, pointList, 119, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * *
            * * *
    */
    public static TrigonShape createShape20(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0, 1));
        pointList.add(new Point(1, 1));
        pointList.add(new Point(2, 0));
        pointList.add(new Point(2, 1));
        pointList.add(new Point(3, 0));
        pointList.add(new Point(4, 0));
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
        pointList.add(new Point(1,0));
        pointList.add(new Point(2,0));
        pointList.add(new Point(3,0));
        pointList.add(new Point(3,1));
        pointList.add(new Point(4,1));
        return new TrigonShape(6, pointList, 121, false);
    }

    //@author sestreit
    /*Six piece, with 6 score points
        * * * 
          * * *
    */
    public static TrigonShape createShape22(){
        List<Point> pointList = new ArrayList<>();
        pointList.add(new Point(0,1));
        pointList.add(new Point(1,0));
        pointList.add(new Point(1,1));
        pointList.add(new Point(2,0));
        pointList.add(new Point(2,1));
        pointList.add(new Point(3,0));
        return new TrigonShape(6, pointList, 122, true);
    }
}
