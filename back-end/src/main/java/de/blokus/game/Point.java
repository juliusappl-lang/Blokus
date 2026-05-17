package de.blokus.game;
//@author sagarip -> wohle class
public class Point {
    int x,y; 

    //@author sagarip
    // Stores one grid coordinate with its x and y values.
    public Point(int x, int y) {
        this.x = x; 
        this.y = y; 
    }

    //@author sagarip
    public int getX() {
        return x;
    }

    //@author sagarip
    public int getY() {
        return y;
    }
}
