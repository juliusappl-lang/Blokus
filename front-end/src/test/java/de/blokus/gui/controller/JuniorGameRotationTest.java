package de.blokus.gui.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JuniorGameRotationTest {

    private JuniorGameScreenController controller;

    /**
     * Creates a fresh controller instance before every test.
     *
     * @author lohuber
     */
    @BeforeEach
    void setUp() {
        controller = new JuniorGameScreenController();
    }

    /**
     * Verifies that zero turns return the original shape unchanged.
     *
     * @author lohuber
     */
    @Test
    void rotate_zeroTurns_returnsOriginalShape() {
        boolean[][] shape = {
                {true, false},
                {true, true}
        };

        boolean[][] result = controller.rotate(shape, 0);

        assertArrayEquals(shape, result);
    }

    /**
     * Verifies that one quarter turn rotates the shape 90 degrees clockwise.
     *
     * @author lohuber
     */
    @Test
    void rotate_oneQuarterTurn_rotatesShape90Degrees() {
        boolean[][] shape = {
                {true, false},
                {true, true}
        };
        boolean[][] expected = {
                {true, true},
                {true, false}
        };

        boolean[][] result = controller.rotate(shape, 1);

        assertArrayEquals(expected, result);
    }

    /**
     * Verifies that two quarter turns mirror the shape 180 degrees.
     *
     * @author lohuber
     */
    @Test
    void rotate_twoQuarterTurns_rotatesShape180Degrees() {
        boolean[][] shape = {
                {true, false, false},
                {true, true, true}
        };
        boolean[][] expected = {
                {true, true, true},
                {false, false, true}
        };

        boolean[][] result = controller.rotate(shape, 2);

        assertArrayEquals(expected, result);
    }

    /**
     * Verifies that four quarter turns return to the original shape.
     *
     * @author lohuber
     */
    @Test
    void rotate_fourQuarterTurns_returnsToOriginal() {
        boolean[][] shape = {
                {true, false},
                {true, true}
        };

        boolean[][] result = controller.rotate(shape, 4);

        assertArrayEquals(shape, result);
    }

    /**
     * Verifies that eight quarter turns are equivalent to zero turns.
     *
     * @author lohuber
     */
    @Test
    void rotate_eightQuarterTurns_isEquivalentToZero() {
        boolean[][] shape = {
                {true, false},
                {true, true}
        };

        boolean[][] result = controller.rotate(shape, 8);

        assertArrayEquals(shape, result);
    }

    /**
     * Verifies that a negative turn count is normalised correctly.
     *
     * @author lohuber
     */
    @Test
    void rotate_negativeTurns_isNormalisedModulo() {
        boolean[][] shape = {
                {true, false},
                {true, true}
        };

        boolean[][] oneTurn = controller.rotate(shape, 1);
        boolean[][] minusThreeTurns = controller.rotate(shape, -3);

        assertArrayEquals(oneTurn, minusThreeTurns);
    }

    /**
     * Verifies that a single-cell shape stays unchanged under any rotation.
     *
     * @author lohuber
     */
    @Test
    void rotate_singleCellShape_remainsUnchanged() {
        boolean[][] shape = {{true}};

        assertArrayEquals(shape, controller.rotate(shape, 0));
        assertArrayEquals(shape, controller.rotate(shape, 1));
        assertArrayEquals(shape, controller.rotate(shape, 2));
        assertArrayEquals(shape, controller.rotate(shape, 3));
    }

    /**
     * Verifies that a 1x4 line shape becomes a 4x1 line shape after a quarter turn.
     *
     * @author lohuber
     */
    @Test
    void rotate_lineShape_changesDimensions() {
        boolean[][] line = {{true, true, true, true}};

        boolean[][] result = controller.rotate(line, 1);

        assertEquals(4, result.length);
        assertEquals(1, result[0].length);
        for (int i = 0; i < 4; i++) {
            assertTrue(result[i][0]);
        }
    }

    /**
     * Verifies that toQuarterTurns clamps a positive value into the [0,4) range.
     *
     * @author lohuber
     */
    @Test
    void toQuarterTurns_positiveValue_isNormalisedTo0to3() {
        assertEquals(0, controller.toQuarterTurns(0));
        assertEquals(1, controller.toQuarterTurns(1));
        assertEquals(3, controller.toQuarterTurns(3));
        assertEquals(0, controller.toQuarterTurns(4));
        assertEquals(1, controller.toQuarterTurns(5));
    }

    /**
     * Verifies that toQuarterTurns normalises a negative value into the [0,4) range.
     *
     * @author lohuber
     */
    @Test
    void toQuarterTurns_negativeValue_isNormalisedTo0to3() {
        assertEquals(3, controller.toQuarterTurns(-1));
        assertEquals(2, controller.toQuarterTurns(-2));
        assertEquals(1, controller.toQuarterTurns(-3));
        assertEquals(0, controller.toQuarterTurns(-4));
    }

    /**
     * Verifies that the start cell of player one is owned by player one.
     *
     * @author lohuber
     */
    @Test
    void startPointOwner_atPlayerOneStart_returnsZero() {
        assertEquals(0, controller.startPointOwner(4, 4));
    }

    /**
     * Verifies that the start cell of player two is owned by player two.
     *
     * @author lohuber
     */
    @Test
    void startPointOwner_atPlayerTwoStart_returnsOne() {
        assertEquals(1, controller.startPointOwner(10, 10));
    }

    /**
     * Verifies that a non-start cell has no owner and returns -1.
     *
     * @author lohuber
     */
    @Test
    void startPointOwner_atNonStartCell_returnsMinusOne() {
        assertEquals(-1, controller.startPointOwner(0, 0));
        assertEquals(-1, controller.startPointOwner(7, 7));
        assertEquals(-1, controller.startPointOwner(13, 13));
    }
}
