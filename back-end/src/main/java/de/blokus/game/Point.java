package de.blokus.game;

/**
 * Represents one coordinate on a board or shape grid.
 *
 * @author sagarip
 */
public class Point {
    int x, y;

    /**
     * @author sagarip
     */
    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * @author sagarip
     */
    public int getX() {
        return x;
    }

    /**
     * @author sagarip
     */
    public int getY() {
        return y;
    }
}