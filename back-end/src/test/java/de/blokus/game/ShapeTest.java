package de.blokus.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests the Shape factory methods, rotation, mirroring and normalization logic.
 *
 * @author sestreit
 */
class ShapeTest {

    /**
     * Verifies that the one-piece square has value 1 and a single point at the origin.
     */
    @Test
    void testCreateOnePieceSquareHasValueAndPoint() {
        Shape shape = Shape.createOnePieceSquare();

        assertEquals(1, shape.getValue());
        assertEquals(1, shape.getPointList().size());
        assertEquals(0, shape.getPointList().get(0).getX());
        assertEquals(0, shape.getPointList().get(0).getY());
    }

    /**
     * Verifies that rotating a shape preserves point count and value but changes
     * at least one point's coordinates.
     */
    @Test
    void testRotateKeepsPointCountAndValue() {
        Shape original = Shape.createTwoPieceLine();
        Shape rotated = original.rotate();

        assertNotNull(rotated);
        assertEquals(original.getPointList().size(), rotated.getPointList().size());
        assertEquals(original.getValue(), rotated.getValue());

        Point originalPoint = original.getPointList().get(1);
        Point rotatedPoint = rotated.getPointList().get(1);
        assertTrue(originalPoint.getX() != rotatedPoint.getX()
                || originalPoint.getY() != rotatedPoint.getY());
    }

    /**
     * Verifies that mirroring a shape preserves its point count and value.
     */
    @Test
    void testMirrorKeepsPointCountAndValue() {
        Shape original = Shape.createThreePieceL();
        Shape mirrored = original.mirror();

        assertNotNull(mirrored);
        assertEquals(original.getPointList().size(), mirrored.getPointList().size());
        assertEquals(original.getValue(), mirrored.getValue());
    }

    /**
     * Verifies that after two rotations the shape is normalized back to the origin,
     * meaning minimum x and y are both zero.
     */
    @Test
    void testRotateNormalizesBackToOrigin() {
        Shape shape = Shape.createFourPieceLine();
        Shape rotated = shape.rotate().rotate();

        List<Point> points = rotated.getPointList();
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;

        for (Point p : points) {
            if (p.getX() < minX) {
                minX = p.getX();
            }
            if (p.getY() < minY) {
                minY = p.getY();
            }
        }

        assertEquals(0, minX);
        assertEquals(0, minY);
    }

    /**
     * Verifies that selected shape factory methods return shapes with the expected id numbers.
     */
    @Test
    void testShapeFactoryIds() {
        assertEquals(1, Shape.createOnePieceSquare().getIdNumber());
        assertEquals(2, Shape.createTwoPieceLine().getIdNumber());
        assertEquals(8, Shape.createFourPieceSquare().getIdNumber());
        assertEquals(21, Shape.createX().getIdNumber());
    }
}