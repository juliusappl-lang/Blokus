/**
 * @author sestreit
 */
package de.blokus.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ShapeTest {

    @Test
    void testCreateOnePieceSquareHasValueAndPoint() {
        Shape shape = Shape.createOnePieceSquare();

        assertEquals(1, shape.getValue());
        assertEquals(1, shape.getPointList().size());
        assertEquals(0, shape.getPointList().get(0).getX());
        assertEquals(0, shape.getPointList().get(0).getY());
    }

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

    @Test
    void testMirrorKeepsPointCountAndValue() {
        Shape original = Shape.createThreePieceL();
        Shape mirrored = original.mirror();

        assertNotNull(mirrored);
        assertEquals(original.getPointList().size(), mirrored.getPointList().size());
        assertEquals(original.getValue(), mirrored.getValue());
    }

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

    @Test
    void testShapeFactoryIds() {
        assertEquals(1, Shape.createOnePieceSquare().getIdNumber());
        assertEquals(2, Shape.createTwoPieceLine().getIdNumber());
        assertEquals(8, Shape.createFourPieceSquare().getIdNumber());
        assertEquals(21, Shape.createX().getIdNumber());
    }
}
