package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the Point coordinate getters for positive, zero and negative values.
 *
 * @author sestreit
 */
class PointTest {

    private Point point;

    /**
     * Creates a point at (3, 7) before each test.
     */
    @BeforeEach
    void setUp() {
        point = new Point(3, 7);
    }

    /**
     * Verifies that getX returns the correct x coordinate.
     */
    @Test
    void testGetX() {
        assertEquals(3, point.getX());
    }

    /**
     * Verifies that getY returns the correct y coordinate.
     */
    @Test
    void testGetY() {
        assertEquals(7, point.getY());
    }

    /**
     * Verifies that both getters return zero for a point constructed at the origin.
     */
    @Test
    void testGettersForZeroCoordinates() {
        Point zero = new Point(0, 0);

        assertEquals(0, zero.getX());
        assertEquals(0, zero.getY());
    }

    /**
     * Verifies that both getters return the correct negative values.
     */
    @Test
    void testGettersForNegativeCoordinates() {
        Point negative = new Point(-2, -5);

        assertEquals(-2, negative.getX());
        assertEquals(-5, negative.getY());
    }
}