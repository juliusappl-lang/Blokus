/**
 * @author sestreit
 */
package de.blokus.trigon;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.blokus.game.Point;
import de.blokus.game.Shape;

class TrigonShapeTest {

    @Test
    void testCreateShape1HasSingleTriangle() {
        TrigonShape shape = TrigonShape.createShape1();

        assertEquals(1, shape.getValue());
        assertEquals(1, shape.getPointList().size());
        assertEquals(101, shape.getIdNumber());
        assertFalse(shape.isTipUpAtOrigin());
    }

    @Test
    void testCreateShape13HasSixTrianglesAndTipUp() {
        TrigonShape shape = TrigonShape.createShape13();

        assertEquals(6, shape.getValue());
        assertEquals(6, shape.getPointList().size());
        assertEquals(113, shape.getIdNumber());
        assertTrue(shape.isTipUpAtOrigin());
    }

    @Test
    void testShapeValueMatchesTriangleCount() {
        TrigonShape[] all = {
                TrigonShape.createShape1(),  TrigonShape.createShape2(),
                TrigonShape.createShape3(),  TrigonShape.createShape4(),
                TrigonShape.createShape5(),  TrigonShape.createShape6(),
                TrigonShape.createShape7(),  TrigonShape.createShape8(),
                TrigonShape.createShape9(),  TrigonShape.createShape10(),
                TrigonShape.createShape11(), TrigonShape.createShape12(),
                TrigonShape.createShape13(), TrigonShape.createShape14(),
                TrigonShape.createShape15(), TrigonShape.createShape16(),
                TrigonShape.createShape17(), TrigonShape.createShape18(),
                TrigonShape.createShape19(), TrigonShape.createShape20(),
                TrigonShape.createShape21(), TrigonShape.createShape22()
        };
        for (TrigonShape s : all) {
            assertEquals(s.getPointList().size(), s.getValue(),
                    "value/size mismatch for id " + s.getIdNumber());
        }
    }

    @Test
    void testIdNumbersAreInRange101To122() {
        assertEquals(101, TrigonShape.createShape1().getIdNumber());
        assertEquals(107, TrigonShape.createShape7().getIdNumber());
        assertEquals(122, TrigonShape.createShape22().getIdNumber());
    }

    @Test
    void testRotateReturnsTrigonShapeWithSameSizeAndValue() {
        TrigonShape original = TrigonShape.createShape2();

        Shape rotated = original.rotate();

        assertInstanceOf(TrigonShape.class, rotated);
        assertEquals(original.getValue(), rotated.getValue());
        assertEquals(original.getPointList().size(), rotated.getPointList().size());
    }

    @Test
    void testMirrorReturnsTrigonShapeWithSameSizeAndValue() {
        TrigonShape original = TrigonShape.createShape5();

        Shape mirrored = original.mirror();

        assertInstanceOf(TrigonShape.class, mirrored);
        assertEquals(original.getValue(), mirrored.getValue());
        assertEquals(original.getPointList().size(), mirrored.getPointList().size());
    }

    @Test
    void testRotateNormalizesPointsBackToOrigin() {
        TrigonShape original = TrigonShape.createShape4();
        Shape rotated = original.rotate();

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (Point p : rotated.getPointList()) {
            if (p.getX() < minX) minX = p.getX();
            if (p.getY() < minY) minY = p.getY();
        }
        assertEquals(0, minX);
        assertEquals(0, minY);
    }

    @Test
    void testResolveZeroStepsNoMirrorReturnsEquivalentShape() {
        TrigonShape original = TrigonShape.createShape2();

        TrigonShape resolved = original.resolve(0, false);

        assertEquals(original.getPointList().size(), resolved.getPointList().size());
        assertEquals(original.isTipUpAtOrigin(), resolved.isTipUpAtOrigin());
        List<Point> a = original.getPointList();
        List<Point> b = resolved.getPointList();
        for (int i = 0; i < a.size(); i++) {
            assertEquals(a.get(i).getX(), b.get(i).getX());
            assertEquals(a.get(i).getY(), b.get(i).getY());
        }
    }

    @Test
    void testResolveSixRotationsIsIdentity() {
        TrigonShape original = TrigonShape.createShape3();

        TrigonShape resolved = original.resolve(6, false);

        assertEquals(original.getPointList().size(), resolved.getPointList().size());
        assertEquals(original.isTipUpAtOrigin(), resolved.isTipUpAtOrigin());
    }
}
