package de.blokus.gui.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controller for the between-round transition screen in round-based mode.
 * Shows the cumulative scoreboard, the upcoming round variant, and lets the
 * host start the next round or any player quit the session.
 *
 * @author juliappl
 */
public class RoundTransitionController {

    private static final Logger LOG = Logger.getLogger(RoundTransitionController.class.getName());

    private Timeline lobbyPolling;

    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane particleLayer;

    @FXML private Label roundCompletedLabel;
    @FXML private Label nextRoundLabel;

    @FXML private Button continueButton;
    @FXML private Button quitButton;

    @FXML private HBox scoreRow1;
    @FXML private HBox scoreRow2;
    @FXML private HBox scoreRow3;
    @FXML private HBox scoreRow4;

    @FXML private ImageView rank1Icon;
    @FXML private ImageView rank2Icon;
    @FXML private ImageView rank3Icon;

    @FXML private ImageView avatar1;
    @FXML private ImageView avatar2;
    @FXML private ImageView avatar3;
    @FXML private ImageView avatar4;

    @FXML private Label name1Label;
    @FXML private Label name2Label;
    @FXML private Label name3Label;
    @FXML private Label name4Label;

    @FXML private Label score1Label;
    @FXML private Label score2Label;
    @FXML private Label score3Label;
    @FXML private Label score4Label;

    /**
     * Initializes the transition screen: binds background, starts particle animation,
     * sets round-progress labels, populates the scoreboard, configures button
     * animations, starts lobby polling, and updates button visibility based on host status.
     *
     * @author juliappl
     */
    @FXML
    private void initialize() {
        if (backgroundImage != null && rootPane != null) {
            backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
            backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
        }
        if (particleLayer != null && rootPane != null) {
            particleLayer.prefWidthProperty().bind(rootPane.widthProperty());
            particleLayer.prefHeightProperty().bind(rootPane.heightProperty());
            BackgroundAnimations.startFallingPieces(particleLayer, rootPane);
        }

        int justFinished = RoundSession.getCurrentRound();
        int total = RoundSession.getTotalRounds();

        if (roundCompletedLabel != null) {
            roundCompletedLabel.setText("Round " + justFinished + " of " + total + " Complete!");
        }
        if (nextRoundLabel != null) {
            int next = justFinished + 1;
            nextRoundLabel.setText("Next: Round " + next + " — " + RoundSession.currentVariantName());
        }

        populateScoreboard();

        if (continueButton != null) {
            UiAnimations.setupButtonHoverAnimation(continueButton);
            UiAnimations.fancyButtonSound(continueButton);
        }
        if (quitButton != null) {
            UiAnimations.setupButtonHoverAnimation(quitButton);
            UiAnimations.clickButtonSound(quitButton);
        }

        startLobbyPolling();
        updateButtonVisibility();
    }

    /**
     * Shows "Start Next Round" for the host and a disabled "Waiting for Host..."
     * label for all other players.
     *
     * @author juliappl
     */
    private void updateButtonVisibility() {
        String host = SessionStore.getHostUsername();
        String current = SessionStore.getCurrentUsername();
        boolean isHost = host != null && current != null && host.equals(current);

        if (continueButton != null) {
            if (isHost) {
                continueButton.setText("Start Next Round");
                continueButton.setDisable(false);
                continueButton.setMouseTransparent(false);
                continueButton.setOpacity(1.0);
            } else {
                continueButton.setText("Waiting for Host...");
                continueButton.setDisable(true);
                continueButton.setMouseTransparent(true);
                continueButton.setOpacity(0.5);
            }
        }
    }

    /**
     * Starts a 2-second polling timeline that watches the lobby status.
     * When the lobby transitions to RUNNING with a new game ID, polling stops
     * and the next round screen is loaded automatically (for non-host players).
     *
     * @author juliappl
     */
    private void startLobbyPolling() {
        String lobbyId = SessionStore.getCurrentLobbyId();
        if (lobbyId == null || lobbyId.isBlank()) return;

        lobbyPolling = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            try {
                AuthService auth = new AuthService();
                de.blokus.shared.LobbyResponse lobby = auth.getLobby(lobbyId);

                List<String> players = lobby.getPlayers();
                if (players != null && !players.isEmpty()) {
                    String[] names = new String[4];
                    boolean[] active = new boolean[4];
                    for (int i = 0; i < 4 && i < players.size(); i++) {
                        names[i] = players.get(i);
                        active[i] = names[i] != null && !names[i].isBlank();
                    }
                    SessionStore.setPlayerNames(names);
                    SessionStore.setActiveSlots(active);
                    RoundSession.updatePlayerNames(names);
                }

                if ("RUNNING".equals(lobby.getStatus())) {
                    String gameId = lobby.getGameId();
                    if (gameId != null && !gameId.equals(SessionStore.getCurrentGameId())) {
                        stopLobbyPolling();
                        SessionStore.setCurrentGameId(gameId);
                        javafx.application.Platform.runLater(this::navigateToNextRound);
                    }
                }
            } catch (Exception ex) {
                LOG.log(Level.FINE, "Ignored exception while updating round transition UI", ex);
            }
        }));
        lobbyPolling.setCycleCount(Animation.INDEFINITE);
        lobbyPolling.play();
    }

    /**
     * Stops the lobby polling timeline and releases it.
     *
     * @author juliappl
     */
    private void stopLobbyPolling() {
        if (lobbyPolling != null) {
            lobbyPolling.stop();
            lobbyPolling = null;
        }
    }

    /**
     * Populates the scoreboard rows with the cumulative scores from
     * {@link RoundSession}, sorted highest-score first, hiding unused rows.
     *
     * @author juliappl
     */
    private void populateScoreboard() {
        int[] scores = RoundSession.getCumulativeScores();
        String[] names = RoundSession.getPlayerNames();
        boolean[] active = SessionStore.getActiveSlots();
        String currentUser = SessionStore.getCurrentUsername();

        record Entry(String name, int score, boolean isHuman) {}
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String name = (names != null && i < names.length && names[i] != null && !names[i].isBlank())
                    ? names[i] : null;

            boolean isActive = (active != null && i < active.length) ? active[i] : (name != null);
            if (!isActive || name == null) continue;

            boolean isHuman = (i == 0)
                    || "You".equalsIgnoreCase(name)
                    || (currentUser != null && currentUser.equalsIgnoreCase(name));
            entries.add(new Entry(name, scores[i], isHuman));
        }
        entries.sort(Comparator.comparingInt(Entry::score).reversed());

        HBox[] rows           = { scoreRow1, scoreRow2, scoreRow3, scoreRow4 };
        Label[] nameLabels    = { name1Label, name2Label, name3Label, name4Label };
        Label[] scoreLabels   = { score1Label, score2Label, score3Label, score4Label };
        ImageView[] avatars   = { avatar1, avatar2, avatar3, avatar4 };

        for (int i = 0; i < 4; i++) {
            if (i < entries.size()) {
                Entry e = entries.get(i);
                if (nameLabels[i] != null)  nameLabels[i].setText(e.name());
                if (scoreLabels[i] != null) scoreLabels[i].setText(e.score() + " px");
                if (rows[i] != null) { rows[i].setVisible(true); rows[i].setManaged(true); }
                if (avatars[i] != null) {
                    setAvatar(avatars[i], avatarFileFor(e.name(), e.isHuman()));
                }
            } else {
                if (rows[i] != null) { rows[i].setVisible(false); rows[i].setManaged(false); }
            }
        }
    }

    /**
     * Resolves the avatar filename for a scoreboard entry.
     * Bot entries always get the bot avatar; human entries use the stored avatar index.
     *
     * @param entryName the player name from the scoreboard
     * @param isHuman   {@code true} if the entry belongs to the local human player
     * @return avatar filename relative to the images resource directory
     * @author juliappl
     */
    private String avatarFileFor(String entryName, boolean isHuman) {
        if (entryName != null && entryName.startsWith("Bot")) {
            return "Bot-Avatar.png";
        }
        String[] names = SessionStore.getPlayerNames();
        int[] avatarIdx = SessionStore.getPlayerAvatars();
        if (names != null && avatarIdx != null) {
            for (int i = 0; i < names.length && i < avatarIdx.length; i++) {
                if (entryName != null && entryName.equalsIgnoreCase(names[i]) && avatarIdx[i] >= 0) {
                    return AvatarSelectOverlay.getAvatarFilename(avatarIdx[i]);
                }
            }
        }
        if (isHuman) {
            return AvatarSelectOverlay.getAvatarFilename(AvatarSelectOverlay.getCurrentSelectedAvatarIndex());
        }
        return "Bot-Avatar.png";
    }

    /**
     * Loads an avatar image by filename and sets it on the given ImageView.
     *
     * @param view     the target ImageView
     * @param filename the avatar filename within the images resource directory
     * @author juliappl
     */
    private void setAvatar(ImageView view, String filename) {
        if (view == null || filename == null) return;
        if (!AvatarSelectOverlay.setAvatarImage(view, filename, 80.0)) {
            LOG.log(Level.WARNING, "Avatar image not found: {0}", filename);
        }
    }

    /**
     * Handles the continue button (host only): updates the lobby mode, starts the
     * next game on the server, stores the new game state in {@link SessionStore},
     * and navigates to the next round screen.
     *
     * @author juliappl
     */
    @FXML
    private void onContinueClicked() {
        String host = SessionStore.getHostUsername();
        String current = SessionStore.getCurrentUsername();
        boolean isHost = host != null && current != null && host.equals(current);
        if (!isHost) return;

        if (continueButton != null) continueButton.setDisable(true);
        String lobbyId = SessionStore.getCurrentLobbyId();
        if (lobbyId == null || lobbyId.isBlank()) {
            navigateToNextRound();
            return;
        }
        new Thread(() -> {
            try {
                AuthService auth = new AuthService();
                String nextVariant = RoundSession.currentVariantName();
                auth.updateLobbyMode(lobbyId, nextVariant);
                SessionStore.setCurrentGameMode(nextVariant.toUpperCase());

                GameStateResponse gameState = auth.startGame(lobbyId);
                SessionStore.setCurrentGameId(gameState.getGameId());
                if (gameState.getGameMode() != null) {
                    SessionStore.setCurrentGameMode(gameState.getGameMode());
                }

                java.util.List<String> players = gameState.getPlayers();
                String[] names = new String[4];
                boolean[] active = new boolean[4];
                int count = 0;
                if (players != null) {
                    for (int i = 0; i < names.length && i < players.size(); i++) {
                        names[i] = players.get(i);
                        active[i] = names[i] != null && !names[i].isBlank();
                        if (active[i]) count++;
                    }
                }
                SessionStore.setPlayerNames(names);
                SessionStore.setActiveSlots(active);
                SessionStore.setPlayerCount(count);
                RoundSession.updatePlayerNames(names);

                javafx.application.Platform.runLater(this::navigateToNextRound);
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Failed to start next round", e);
                javafx.application.Platform.runLater(() -> {
                    if (continueButton != null) continueButton.setDisable(false);
                });
            }
        }).start();
    }

    /**
     * Stops lobby polling and switches to the FXML view for the next round variant.
     *
     * @author juliappl
     */
    private void navigateToNextRound() {
        stopLobbyPolling();
        try {
            String nextFxml = RoundSession.currentVariantFxml();
            Stage stage = SceneManager.getStage(rootPane);
            SceneManager.switchTo(stage, nextFxml);
            stage.setFullScreen(true);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to navigate to next round screen", e);
        }
    }

    /**
     * Handles the quit button: shows a confirmation dialog, and on acceptance resets
     * the round session, clears the game context, and returns to the home screen.
     *
     * @author juliappl
     */
    @FXML
    private void onQuitClicked() {
        de.blokus.gui.ConfirmDialog.show(
                rootPane,
                "Quit Round Session?",
                "Are you sure you want to quit? Your round progress will be lost.",
                "Quit",
                "Stay",
                () -> {
                    RoundSession.reset();
                    SessionStore.clearGameContext();
                    try {
                        Stage stage = SceneManager.getStage(rootPane);
                        SceneManager.switchTo(stage, "HomeView.fxml");
                    } catch (IOException e) {
                        LOG.log(Level.WARNING, "Failed to navigate to HomeView", e);
                    }
                });
    }
}
