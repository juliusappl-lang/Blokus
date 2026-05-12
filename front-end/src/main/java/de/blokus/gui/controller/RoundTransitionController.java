package de.blokus.gui.controller;

// @author juliappl

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import javafx.scene.image.Image;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class RoundTransitionController {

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
    }

    /**
     * Creates the scoreboard between the games in the roundbased mode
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
            boolean isActive = (active == null || i >= active.length) || active[i];
            if (!isActive) continue;
            String name = (names != null && i < names.length && names[i] != null && !names[i].isBlank())
                    ? names[i] : ("Player " + (i + 1));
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
                    String avatarFile = e.isHuman()
                            ? AvatarSelectOverlay.getAvatarFilename(AvatarSelectOverlay.getCurrentSelectedAvatarIndex())
                            : "Bot-Avatar.png";
                    setAvatar(avatars[i], avatarFile);
                }
            } else {
                if (rows[i] != null) { rows[i].setVisible(false); rows[i].setManaged(false); }
            }
        }
    }

    private void setAvatar(ImageView view, String filename) {
        if (view == null || filename == null) return;
        try {
            view.setImage(new Image(getClass().getResource("/de/blokus/images/" + filename).toExternalForm()));
        } catch (Exception e) {
            System.out.println("Warning: Avatar image not found: " + filename);
        }
    }

    /**
     * Method handles the roundbased mode, and sets up the next game in queue
     *
     * @author juliappl
     **/
    @FXML
    private void onContinueClicked() {
        if (continueButton != null) continueButton.setDisable(true);
        String lobbyId = SessionStore.getCurrentLobbyId();
        if (lobbyId == null || lobbyId.isBlank()) {
            navigateToNextRound();
            return;
        }
        new Thread(() -> {
            try {
                AuthService auth = new AuthService();
                GameStateResponse gameState = auth.startGame(lobbyId);
                SessionStore.setCurrentGameId(gameState.getGameId());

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
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    if (continueButton != null) continueButton.setDisable(false);
                });
            }
        }).start();
    }

    private void navigateToNextRound() {
        try {
            String nextFxml = RoundSession.currentVariantFxml();
            Stage stage = SceneManager.getStage(rootPane);
            SceneManager.switchTo(stage, nextFxml);
            stage.setFullScreen(true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method handles the quit session button on roundbased mode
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
                        e.printStackTrace();
                    }
                });
    }
}
