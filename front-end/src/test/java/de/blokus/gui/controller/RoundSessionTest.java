package de.blokus.gui.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RoundSessionTest {

    /**
     * Resets the static round session state before every test.
     *
     * @author lohuber
     */
    @BeforeEach
    void setUp() {
        RoundSession.reset();
    }

    /**
     * Resets the static round session state after every test to avoid leaking state.
     *
     * @author lohuber
     */
    @AfterEach
    void tearDown() {
        RoundSession.reset();
    }

    /**
     * Verifies that a fresh session is reported as inactive.
     *
     * @author lohuber
     */
    @Test
    void isActive_freshSession_returnsFalse() {
        assertFalse(RoundSession.isActive());
    }

    /**
     * Verifies that start activates the session and records the total round count.
     *
     * @author lohuber
     */
    @Test
    void start_activatesSessionAndStoresTotalRounds() {
        List<String> variants = List.of("Classic", "Trigon", "Classic");
        String[] names = {"a", "b", "c", "d"};

        RoundSession.start(variants, names);

        assertTrue(RoundSession.isActive());
        assertEquals(3, RoundSession.getTotalRounds());
        assertEquals(0, RoundSession.getCurrentRound());
    }

    /**
     * Verifies that starting with an empty variant list yields zero remaining rounds.
     *
     * @author lohuber
     */
    @Test
    void start_withEmptyVariantList_hasNoMoreRounds() {
        RoundSession.start(List.of(), new String[]{"a"});

        assertTrue(RoundSession.isActive());
        assertEquals(0, RoundSession.getTotalRounds());
        assertFalse(RoundSession.hasMoreRounds());
    }

    /**
     * Verifies that start accepts null names and falls back to an empty four-slot array.
     *
     * @author lohuber
     */
    @Test
    void start_withNullNames_doesNotThrow() {
        RoundSession.start(List.of("Classic"), null);

        assertTrue(RoundSession.isActive());
        assertEquals(4, RoundSession.getPlayerNames().length);
    }

    /**
     * Verifies that hasMoreRounds is true before any round has been recorded.
     *
     * @author lohuber
     */
    @Test
    void hasMoreRounds_beforeAnyRoundRecorded_returnsTrue() {
        RoundSession.start(List.of("Classic", "Junior"), new String[]{"a", "b"});

        assertTrue(RoundSession.hasMoreRounds());
    }

    /**
     * Verifies that hasMoreRounds is false after the last round has been recorded.
     *
     * @author lohuber
     */
    @Test
    void hasMoreRounds_afterLastRoundRecorded_returnsFalse() {
        RoundSession.start(List.of("Classic", "Junior"), new String[]{"a", "b"});
        RoundSession.recordRoundResult(new int[]{1, 2, 3, 4});
        RoundSession.recordRoundResult(new int[]{1, 2, 3, 4});

        assertFalse(RoundSession.hasMoreRounds());
    }

    /**
     * Verifies that successive recordRoundResult calls accumulate per-slot scores.
     *
     * @author lohuber
     */
    @Test
    void recordRoundResult_addsScoresCumulatively() {
        RoundSession.start(List.of("Classic", "Classic"), new String[]{"a", "b", "c", "d"});

        RoundSession.recordRoundResult(new int[]{10, 20, 30, 40});
        RoundSession.recordRoundResult(new int[]{5, 5, 5, 5});

        int[] cumulative = RoundSession.getCumulativeScores();
        assertEquals(15, cumulative[0]);
        assertEquals(25, cumulative[1]);
        assertEquals(35, cumulative[2]);
        assertEquals(45, cumulative[3]);
    }

    /**
     * Verifies that recordRoundResult advances the current round counter.
     *
     * @author lohuber
     */
    @Test
    void recordRoundResult_advancesCurrentRound() {
        RoundSession.start(List.of("Classic", "Trigon"), new String[]{"a", "b"});

        RoundSession.recordRoundResult(new int[]{1, 2, 3, 4});

        assertEquals(1, RoundSession.getCurrentRound());
    }

    /**
     * Verifies that recordRoundResult with null scores still advances the round counter.
     *
     * @author lohuber
     */
    @Test
    void recordRoundResult_withNullScores_stillAdvancesRound() {
        RoundSession.start(List.of("Classic", "Trigon"), new String[]{"a", "b"});

        RoundSession.recordRoundResult(null);

        assertEquals(1, RoundSession.getCurrentRound());
        int[] cumulative = RoundSession.getCumulativeScores();
        assertEquals(0, cumulative[0]);
        assertEquals(0, cumulative[1]);
        assertEquals(0, cumulative[2]);
        assertEquals(0, cumulative[3]);
    }

    /**
     * Verifies that recordRoundResult only writes to slots covered by the score array.
     *
     * @author lohuber
     */
    @Test
    void recordRoundResult_withShorterScoreArray_onlyAppliesProvidedSlots() {
        RoundSession.start(List.of("Classic"), new String[]{"a", "b", "c", "d"});

        RoundSession.recordRoundResult(new int[]{7, 8});

        int[] cumulative = RoundSession.getCumulativeScores();
        assertEquals(7, cumulative[0]);
        assertEquals(8, cumulative[1]);
        assertEquals(0, cumulative[2]);
        assertEquals(0, cumulative[3]);
    }

    /**
     * Verifies that currentVariantName tracks the active round's variant.
     *
     * @author lohuber
     */
    @Test
    void currentVariantName_returnsActiveVariant() {
        RoundSession.start(List.of("Junior", "Duo"), new String[]{"a", "b"});

        assertEquals("Junior", RoundSession.currentVariantName());

        RoundSession.recordRoundResult(new int[]{1, 2, 3, 4});

        assertEquals("Duo", RoundSession.currentVariantName());
    }

    /**
     * Verifies that currentVariantName falls back to the default once all rounds are done.
     *
     * @author lohuber
     */
    @Test
    void currentVariantName_afterAllRounds_returnsDefault() {
        RoundSession.start(List.of("Junior"), new String[]{"a", "b"});
        RoundSession.recordRoundResult(new int[]{1, 2, 3, 4});

        assertEquals("Classic", RoundSession.currentVariantName());
    }

    /**
     * Verifies that getCumulativeScores returns a defensive copy that cannot mutate state.
     *
     * @author lohuber
     */
    @Test
    void getCumulativeScores_returnsDefensiveCopy() {
        RoundSession.start(List.of("Classic"), new String[]{"a", "b"});
        RoundSession.recordRoundResult(new int[]{10, 0, 0, 0});

        int[] first = RoundSession.getCumulativeScores();
        first[0] = 9999;
        int[] second = RoundSession.getCumulativeScores();

        assertEquals(10, second[0]);
    }

    /**
     * Verifies that updatePlayerNames stores the provided names.
     *
     * @author lohuber
     */
    @Test
    void updatePlayerNames_storesNames() {
        RoundSession.start(List.of("Classic"), new String[]{"a", "b", "c", "d"});

        RoundSession.updatePlayerNames(new String[]{"w", "x", "y", "z"});

        String[] names = RoundSession.getPlayerNames();
        assertEquals("w", names[0]);
        assertEquals("z", names[3]);
    }

    /**
     * Verifies that updatePlayerNames with null leaves the existing names untouched.
     *
     * @author lohuber
     */
    @Test
    void updatePlayerNames_withNull_keepsExistingNames() {
        RoundSession.start(List.of("Classic"), new String[]{"a", "b", "c", "d"});

        RoundSession.updatePlayerNames(null);

        String[] names = RoundSession.getPlayerNames();
        assertEquals("a", names[0]);
        assertEquals("d", names[3]);
    }

    /**
     * Verifies that reset clears every piece of session state.
     *
     * @author lohuber
     */
    @Test
    void reset_clearsAllState() {
        RoundSession.start(List.of("Classic", "Trigon"), new String[]{"a", "b"});
        RoundSession.recordRoundResult(new int[]{10, 20, 30, 40});

        RoundSession.reset();

        assertFalse(RoundSession.isActive());
        assertEquals(0, RoundSession.getTotalRounds());
        assertEquals(0, RoundSession.getCurrentRound());
        int[] cumulative = RoundSession.getCumulativeScores();
        assertEquals(0, cumulative[0]);
        assertEquals(0, cumulative[1]);
        assertEquals(0, cumulative[2]);
        assertEquals(0, cumulative[3]);
    }
}
