package de.blokus.gui.controller;

import java.util.ArrayList;
import java.util.List;

/**
 * Static state for a round-based game session.
 * Tracks which variants to play, how many rounds remain, and cumulative scores.
 *
 * @author juliappl
 */
public final class RoundSession {

    private static boolean active = false;
    private static int totalRounds = 0;
    private static int currentRound = 0;
    private static List<String> variantSequence = new ArrayList<>();
    private static int[] cumulativeScores = new int[4];
    private static String[] playerNames = new String[4];

    private RoundSession() {}

    /**
     * Starts a new round session.
     *
     * @author juliappl
     */
    public static void start(List<String> variants, String[] names) {
        variantSequence = new ArrayList<>(variants);
        totalRounds = variants.size();
        currentRound = 0;
        cumulativeScores = new int[4];
        playerNames = names != null ? names.clone() : new String[4];
        active = true;
    }

    public static boolean isActive() {
        return active;
    }


    public static int getCurrentRound() {
        return currentRound;
    }

    public static int getTotalRounds() {
        return totalRounds;
    }

    /**
     * The FXML target for the current round's variant.
     *
     * @author juliappl
     */
    public static String currentVariantFxml() {
        if (currentRound >= variantSequence.size()) return "GameView.fxml";
        return LobbyController.resolveModeFxml(variantSequence.get(currentRound));
    }

    /**
     * Readable name of the current round's variant.
     *
     * @author juliappl
     */
    public static String currentVariantName() {
        if (currentRound >= variantSequence.size()) return "Classic";
        return variantSequence.get(currentRound);
    }

    /**
     * Add scores from the just-finished round and advance the round counter.
     *
     * @author juliappl
     */
    public static void recordRoundResult(int[] roundScores) {
        if (roundScores != null) {
            for (int i = 0; i < cumulativeScores.length && i < roundScores.length; i++) {
                cumulativeScores[i] += roundScores[i];
            }
        }
        currentRound++;
    }

    /**
     * Converts raw game scores into placement points (e.g. 4/3/2/1 for four players)
     * and adds them to the cumulative totals. lowerIsBetter controls sort direction
     * so that modes where fewer remaining squares is better are handled correctly.
     * @author sestreit
     */
    public static void recordRoundResultByPlacement(int[] rawScores, boolean lowerIsBetter) {
        if (rawScores == null) {
            currentRound++;
            return;
        }

        boolean[] sessionActive = de.blokus.gui.service.SessionStore.getActiveSlots();
        String[] sessionNames   = de.blokus.gui.service.SessionStore.getPlayerNames();
        List<int[]> activeEntries = new ArrayList<>(); // {slotIndex, rawScore}
        for (int i = 0; i < cumulativeScores.length && i < rawScores.length; i++) {
            boolean nameHereActive = playerNames[i] != null && !playerNames[i].isBlank();
            boolean nameInStoreActive = sessionNames != null
                    && i < sessionNames.length
                    && sessionNames[i] != null
                    && !sessionNames[i].isBlank();
            boolean flagInStoreActive = sessionActive != null
                    && i < sessionActive.length
                    && sessionActive[i];
            boolean isActive = nameHereActive || nameInStoreActive || flagInStoreActive;
            if (isActive) {
                activeEntries.add(new int[]{ i, rawScores[i] });
            }
        }

        activeEntries.sort((a, b) -> lowerIsBetter
                ? Integer.compare(a[1], b[1])
                : Integer.compare(b[1], a[1]));

        String variant = (currentRound < variantSequence.size())
                ? variantSequence.get(currentRound) : null;
        boolean twoPlayerVariant = variant != null
                && ("Duo".equalsIgnoreCase(variant) || "Junior".equalsIgnoreCase(variant));
        int n = twoPlayerVariant ? 2 : 4;

        int entryCount = activeEntries.size();
        int i = 0;
        while (i < entryCount) {
            int j = i;
            while (j + 1 < entryCount && activeEntries.get(j + 1)[1] == activeEntries.get(i)[1]) {
                j++;
            }
            int place = i + 1;
            int points = Math.max(0, n - place + 1);
            for (int k = i; k <= j; k++) {
                int slot = activeEntries.get(k)[0];
                cumulativeScores[slot] += points;
            }
            i = j + 1;
        }
        currentRound++;
    }

    public static boolean hasMoreRounds() {
        return currentRound < totalRounds;
    }

    public static int[] getCumulativeScores() {
        return cumulativeScores.clone();
    }

    public static String[] getPlayerNames() {
        return playerNames.clone();
    }

    public static void updatePlayerNames(String[] names) {
        if (names != null) playerNames = names.clone();
    }

    /**
     * Clears all round state. Call this after the final round's EndGame screen.
     *
     * @author juliappl
     * */
    public static void reset() {
        active = false;
        totalRounds = 0;
        currentRound = 0;
        variantSequence.clear();
        cumulativeScores = new int[4];
        playerNames = new String[4];
    }
}
