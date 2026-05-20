/**
 * @author sestreit
 */
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PointTest {

    private Point point;

    @BeforeEach
    void setUp() {
        point = new Point(3, 7);
    }

    @Test
    void testGetX() {
        assertEquals(3, point.getX());
    }

    @Test
    void testGetY() {
        assertEquals(7, point.getY());
    }

    @Test
    void testGettersForZeroCoordinates() {
        Point zero = new Point(0, 0);

        assertEquals(0, zero.getX());
        assertEquals(0, zero.getY());
    }

    @Test
    void testGettersForNegativeCoordinates() {
        Point negative = new Point(-2, -5);

        assertEquals(-2, negative.getX());
        assertEquals(-5, negative.getY());
    }
}
