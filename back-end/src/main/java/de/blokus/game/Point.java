package de.blokus.game;
// @author sagarip
// Represents one coordinate on a board or shape grid.
public class Point {
    int x,y; 

    // @author sagarip
    // Stores one grid coordinate with its x and y values.
    public Point(int x, int y) {
        this.x = x; 
        this.y = y; 
    }

    // @author sagarip
    // Returns the x coordinate.
    public int getX() {
        return x;
    }

    // @author sagarip
    // Returns the y coordinate.
    public int getY() {
        return y;
    }
}
