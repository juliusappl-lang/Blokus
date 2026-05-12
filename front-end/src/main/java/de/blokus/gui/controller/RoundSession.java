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
        return "Trigon".equals(variantSequence.get(currentRound))
                ? "TrigonModeGameView.fxml"
                : "GameView.fxml";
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
