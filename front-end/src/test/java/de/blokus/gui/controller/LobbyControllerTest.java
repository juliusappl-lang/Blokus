package de.blokus.gui.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LobbyControllerTest {

    /**
     * Verifies that a null mode resolves to the default game view.
     *
     * @author lohuber
     */
    @Test
    void resolveModeFxml_nullMode_returnsDefaultGameView() {
        assertEquals("GameView.fxml", LobbyController.resolveModeFxml(null));
    }

    /**
     * Verifies that the classic mode resolves to the default game view.
     *
     * @author lohuber
     */
    @Test
    void resolveModeFxml_classicMode_returnsDefaultGameView() {
        assertEquals("GameView.fxml", LobbyController.resolveModeFxml("Classic"));
    }

    /**
     * Verifies that the junior mode resolves to the default game view.
     *
     * @author lohuber
     */
    @Test
    void resolveModeFxml_juniorMode_returnsDefaultGameView() {
        assertEquals("GameView.fxml", LobbyController.resolveModeFxml("Junior"));
    }

    /**
     * Verifies that the duo mode resolves to the default game view.
     *
     * @author lohuber
     */
    @Test
    void resolveModeFxml_duoMode_returnsDefaultGameView() {
        assertEquals("GameView.fxml", LobbyController.resolveModeFxml("Duo"));
    }

    /**
     * Verifies that the trigon mode resolves to its dedicated game view.
     *
     * @author lohuber
     */
    @Test
    void resolveModeFxml_trigonMode_returnsTrigonGameView() {
        assertEquals("TrigonModeGameView.fxml", LobbyController.resolveModeFxml("Trigon"));
    }

    /**
     * Verifies that mode matching is case-insensitive.
     *
     * @author lohuber
     */
    @Test
    void resolveModeFxml_isCaseInsensitive() {
        assertEquals("TrigonModeGameView.fxml", LobbyController.resolveModeFxml("trigon"));
        assertEquals("TrigonModeGameView.fxml", LobbyController.resolveModeFxml("TRIGON"));
        assertEquals("GameView.fxml", LobbyController.resolveModeFxml("junior"));
    }

    /**
     * Verifies that an unknown mode falls back to the default game view.
     *
     * @author lohuber
     */
    @Test
    void resolveModeFxml_unknownMode_fallsBackToDefaultGameView() {
        assertEquals("GameView.fxml", LobbyController.resolveModeFxml("SomeFutureMode"));
    }

    /**
     * Verifies that Junior is recognised as a two-player mode.
     *
     * @author lohuber
     */
    @Test
    void isTwoPlayerMode_juniorMode_returnsTrue() {
        assertTrue(LobbyController.isTwoPlayerMode("Junior"));
    }

    /**
     * Verifies that Duo is recognised as a two-player mode.
     *
     * @author lohuber
     */
    @Test
    void isTwoPlayerMode_duoMode_returnsTrue() {
        assertTrue(LobbyController.isTwoPlayerMode("Duo"));
    }

    /**
     * Verifies that Classic is not a two-player mode.
     *
     * @author lohuber
     */
    @Test
    void isTwoPlayerMode_classicMode_returnsFalse() {
        assertFalse(LobbyController.isTwoPlayerMode("Classic"));
    }

    /**
     * Verifies that Trigon is not a two-player mode.
     *
     * @author lohuber
     */
    @Test
    void isTwoPlayerMode_trigonMode_returnsFalse() {
        assertFalse(LobbyController.isTwoPlayerMode("Trigon"));
    }

    /**
     * Verifies that two-player detection is case-insensitive.
     *
     * @author lohuber
     */
    @Test
    void isTwoPlayerMode_isCaseInsensitive() {
        assertTrue(LobbyController.isTwoPlayerMode("junior"));
        assertTrue(LobbyController.isTwoPlayerMode("DUO"));
    }

    /**
     * Verifies that null is not treated as a two-player mode.
     *
     * @author lohuber
     */
    @Test
    void isTwoPlayerMode_nullInput_returnsFalse() {
        assertFalse(LobbyController.isTwoPlayerMode(null));
    }

    /**
     * Verifies that a null raw mode normalises to Classic.
     *
     * @author lohuber
     */
    @Test
    void normalizeMode_nullInput_returnsClassic() {
        assertEquals("Classic", LobbyController.normalizeMode(null));
    }

    /**
     * Verifies that the uppercase JUNIOR string normalises to Junior.
     *
     * @author lohuber
     */
    @Test
    void normalizeMode_uppercaseJunior_returnsJunior() {
        assertEquals("Junior", LobbyController.normalizeMode("JUNIOR"));
    }

    /**
     * Verifies that the uppercase DUO string normalises to Duo.
     *
     * @author lohuber
     */
    @Test
    void normalizeMode_uppercaseDuo_returnsDuo() {
        assertEquals("Duo", LobbyController.normalizeMode("DUO"));
    }

    /**
     * Verifies that the uppercase TRIGON string normalises to Trigon.
     *
     * @author lohuber
     */
    @Test
    void normalizeMode_uppercaseTrigon_returnsTrigon() {
        assertEquals("Trigon", LobbyController.normalizeMode("TRIGON"));
    }

    /**
     * Verifies that mixed-case inputs are normalised correctly.
     *
     * @author lohuber
     */
    @Test
    void normalizeMode_mixedCaseInputs_normalizeCorrectly() {
        assertEquals("Junior", LobbyController.normalizeMode("junior"));
        assertEquals("Duo", LobbyController.normalizeMode("Duo"));
        assertEquals("Trigon", LobbyController.normalizeMode("trIgOn"));
    }

    /**
     * Verifies that an unknown raw mode falls back to Classic.
     *
     * @author lohuber
     */
    @Test
    void normalizeMode_unknownMode_fallsBackToClassic() {
        assertEquals("Classic", LobbyController.normalizeMode("UNKNOWN"));
        assertEquals("Classic", LobbyController.normalizeMode(""));
    }
}
