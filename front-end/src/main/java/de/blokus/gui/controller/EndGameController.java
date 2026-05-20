package de.blokus.gui.controller;

import java.io.IOException;
import java.io.File;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.imageio.ImageIO;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.SessionStore;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controller for the end-game screen.
 * Displays the sorted leaderboard, handles screenshot sharing, and records wins.
 *
 * @author juliappl
 */
public class EndGameController {

    private static final Logger LOG = Logger.getLogger(EndGameController.class.getName());

    private static final String RANK_1_ICON = "/de/blokus/images/FirstPlace-logo.png";
    private static final String RANK_2_ICON = "/de/blokus/images/SecondPlace-logo.png";
    private static final String RANK_3_ICON = "/de/blokus/images/ThirdPlace-logo.png";

    private static List<LeaderboardEntry> finalLeaderboard = defaultLeaderboard();
    private static boolean roundBasedFinal = false;

    /**
     * Sets the flag that tells the end screen to sort the leaderboard
     * by highest cumulative placement points instead of by raw game score.
     * @author sestreit
     */
    public static void setRoundBasedFinal(boolean value) {
        roundBasedFinal = value;
    }

    @FXML
    private StackPane rootPane;
    @FXML
    private ImageView backgroundImage;
    @FXML
    private Pane particleLayer;
    @FXML
    private Button shareButton;
    @FXML
    private Button homeButton;
    @FXML
    private ImageView rank1Icon;
    @FXML
    private ImageView rank2Icon;
    @FXML
    private ImageView rank3Icon;
    @FXML
    private HBox player1Row;
    @FXML
    private HBox player2Row;
    @FXML
    private HBox player3Row;
    @FXML
    private HBox player4Row;
    @FXML
    private Label player1NameLabel;
    @FXML
    private Label player2NameLabel;
    @FXML
    private Label player3NameLabel;
    @FXML
    private Label player4NameLabel;
    @FXML
    private Label player1ScoreLabel;
    @FXML
    private Label player2ScoreLabel;
    @FXML
    private Label player3ScoreLabel;
    @FXML
    private Label player4ScoreLabel;
    @FXML
    private ImageView player1AvatarImage;
    @FXML
    private ImageView player2AvatarImage;
    @FXML
    private ImageView player3AvatarImage;
    @FXML
    private ImageView player4AvatarImage;

    /**
     * Populates the static leaderboard with the provided names and scores,
     * sorted ascending (lowest score wins) except in TRIGON mode (highest wins).
     *
     * @param names  player names, indexed 0–3; {@code null} entries are skipped
     * @param scores player scores, indexed 0–3
     * @author juliappl
     */
    public static void setFinalScores(String[] names, int[] scores) {
        winRecordedForCurrentEnd = false;
        boolean[] active = SessionStore.getActiveSlots();
        List<LeaderboardEntry> entries = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String name = (names != null && i < names.length && names[i] != null && !names[i].isEmpty())
                    ? names[i] : null;

            boolean isActive = (active != null && i < active.length) ? active[i] : (name != null);
            
            if (isActive && name != null) {
                int score = (scores != null && i < scores.length) ? scores[i] : 0;
                entries.add(new LeaderboardEntry(name, score));
            }
        }
        if (entries.isEmpty())
            entries = defaultLeaderboard();
        String mode = SessionStore.getCurrentGameMode();
        boolean lowestWins = !roundBasedFinal && !"TRIGON".equalsIgnoreCase(mode);
        if (lowestWins) {
            entries.sort(Comparator.comparingInt(LeaderboardEntry::score)
                    .thenComparing(LeaderboardEntry::name));
        } else {
            entries.sort(Comparator.comparingInt(LeaderboardEntry::score).reversed()
                    .thenComparing(LeaderboardEntry::name));
        }
        finalLeaderboard = entries;
    }

    /**
     * Initialises the end-game screen: binds background, starts particle animation,
     * populates the leaderboard, sets up button effects, and records a win if applicable.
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

        applyFinalLeaderboard();

        UiAnimations.setupButtonHoverAnimation(shareButton);
        UiAnimations.clickButtonSound(shareButton);
        UiAnimations.setupButtonHoverAnimation(homeButton);
        UiAnimations.clickButtonSound(homeButton);

        recordWinIfApplicable();
    }

    private static boolean winRecordedForCurrentEnd = false;

    /**
     * If the currently logged-in user finished first, increments their
     * {@code allTimeWins} counter in the database via
     * {@code POST /users/increment-wins/{userId}}.
     * Runs in a background thread so the JavaFX thread is never blocked; idempotent
     * because a static flag guards against duplicate calls per game-end transition.
     *
     * @author sestreit
     */
    private void recordWinIfApplicable() {
        if (winRecordedForCurrentEnd) return;
        if (finalLeaderboard == null || finalLeaderboard.isEmpty()) return;
        if (!isCurrentUser(finalLeaderboard.get(0).name())) return;
        if (!SessionStore.isLoggedIn()) return;
        Integer userId = SessionStore.getCurrentUserId();
        if (userId == null) return;
        winRecordedForCurrentEnd = true;

        String authHeader = "Basic " + java.util.Base64.getEncoder()
                .encodeToString((SessionStore.getCurrentUsername() + ":"
                        + SessionStore.getCurrentPassword()).getBytes());
        new Thread(() -> {
            try {
                java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
                String url = de.blokus.network.server.NetworkManager.getBaseUrl()
                        + "/users/increment-wins/" + userId;
                java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder()
                        .uri(java.net.URI.create(url))
                        .header("Authorization", authHeader)
                        .POST(java.net.http.HttpRequest.BodyPublishers.noBody())
                        .build();
                java.net.http.HttpResponse<String> resp = client.send(
                        req, java.net.http.HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 200) {
                    LOG.log(Level.INFO,
                            "Win recorded for userId={0}, username={1}",
                            new Object[] {userId, SessionStore.getCurrentUsername()});
                } else {
                    LOG.log(Level.WARNING,
                            "Win increment failed: userId={0}, status={1}, body={2}",
                            new Object[] {userId, resp.statusCode(), resp.body()});
                    winRecordedForCurrentEnd = false;
                }
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Win increment request threw", e);
                winRecordedForCurrentEnd = false;
            }
        }, "win-recorder").start();
    }

    /**
     * Handles the share button click: prompts the user to choose a save path,
     * takes a PNG snapshot of the scoreboard, and writes it to disk.
     *
     * @author juliappl
     */
    @FXML
    private void onShareClicked() {
        if (rootPane == null) {
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Scoreboard Screenshot");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        chooser.setInitialFileName("blokus-scoreboard-" + timestamp() + ".png");

        Stage stage = SceneManager.getStage(rootPane);
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        WritableImage snapshot = rootPane.snapshot(params, null);

        boolean saved = savePng(snapshot, file);
        if (saved) {
            shareButton.setText("SAVED");
            playShareSuccessAnimation();
        } else {
            new Alert(Alert.AlertType.ERROR, "Screenshot could not be saved.").showAndWait();
        }
    }

    /**
     * Plays a brief pulse-and-flash animation on the share button after a successful save.
     *
     * @author juliappl
     */
    private void playShareSuccessAnimation() {
        if (rootPane == null || shareButton == null) {
            return;
        }

        ScaleTransition pulse = new ScaleTransition(Duration.millis(180), shareButton);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.08);
        pulse.setToY(1.08);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);

        Pane flashOverlay = new Pane();
        flashOverlay.setMouseTransparent(true);
        flashOverlay.setOpacity(0.0);
        flashOverlay.setStyle("-fx-background-color: rgba(255,255,255,0.65);");
        rootPane.getChildren().add(flashOverlay);

        FadeTransition flashIn = new FadeTransition(Duration.millis(90), flashOverlay);
        flashIn.setFromValue(0.0);
        flashIn.setToValue(0.26);

        FadeTransition flashOut = new FadeTransition(Duration.millis(180), flashOverlay);
        flashOut.setFromValue(0.26);
        flashOut.setToValue(0.0);
        flashOut.setDelay(Duration.millis(90));
        flashOut.setOnFinished(e -> rootPane.getChildren().remove(flashOverlay));

        new ParallelTransition(pulse, flashIn, flashOut).play();

        PauseTransition resetLabel = new PauseTransition(Duration.millis(1600));
        resetLabel.setOnFinished(e -> shareButton.setText("SHARE YOUR SCORE"));
        resetLabel.play();
    }

    /**
     * Handles the home button click: records a win if applicable, clears the game
     * context, and navigates back to the home screen.
     *
     * @author juliappl
     */
    @FXML
    private void onBackHomeClicked() {
        recordWinIfApplicable();
        SessionStore.clearGameContext();
        navigateTo("HomeView.fxml");
    }

    /**
     * Switches the current scene to the given FXML view.
     *
     * @param fxmlFile the FXML filename to navigate to (e.g. {@code "HomeView.fxml"})
     * @author juliappl
     */
    private void navigateTo(String fxmlFile) {
        try {
            Stage stage = SceneManager.getStage(rootPane);
            SceneManager.switchTo(stage, fxmlFile);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to navigate to " + fxmlFile, e);
        }
    }

    /**
     * Populates all four leaderboard rows from the static {@code finalLeaderboard}.
     *
     * @author juliappl
     */
    private void applyFinalLeaderboard() {
        List<LeaderboardEntry> entries = finalLeaderboard == null || finalLeaderboard.isEmpty()
                ? defaultLeaderboard()
                : finalLeaderboard;

        applyRow(0, entries, player1NameLabel, player1ScoreLabel, rank1Icon, player1Row, player1AvatarImage);
        applyRow(1, entries, player2NameLabel, player2ScoreLabel, rank2Icon, player2Row, player2AvatarImage);
        applyRow(2, entries, player3NameLabel, player3ScoreLabel, rank3Icon, player3Row, player3AvatarImage);
        applyRow(3, entries, player4NameLabel, player4ScoreLabel, null, player4Row, player4AvatarImage);
    }

    /**
     * Fills a single leaderboard row with the player data at the given rank index,
     * or hides the row if there are fewer players than rank slots.
     *
     * @param rankIndex    zero-based rank position (0 = 1st place)
     * @param entries      sorted leaderboard entries
     * @param nameLabel    label to display the player name
     * @param scoreLabel   label to display the player score
     * @param rankIconView icon view for the rank medal (only for top 3)
     * @param rowBox       the HBox row container
     * @param avatarView   image view for the player avatar
     * @author juliappl
     */
    private void applyRow(int rankIndex, List<LeaderboardEntry> entries, Label nameLabel, Label scoreLabel,
            ImageView rankIconView, HBox rowBox, ImageView avatarView) {
        if (rowBox != null) {
            rowBox.getStyleClass().remove("endgame-row-you");
            rowBox.setVisible(true);
            rowBox.setManaged(true);
        }

        if (rankIndex >= entries.size()) {
            if (rowBox != null) {
                rowBox.setVisible(false);
                rowBox.setManaged(false);
            }
            return;
        }

        LeaderboardEntry entry = entries.get(rankIndex);
        nameLabel.setText(entry.name());
        scoreLabel.setText(entry.score() + " px");

        boolean isHumanPlayer = isCurrentUser(entry.name());

        if (rowBox != null && isHumanPlayer && !rowBox.getStyleClass().contains("endgame-row-you")) {
            rowBox.getStyleClass().add("endgame-row-you");
        }
        if (rankIconView != null)
            rankIconView.setImage(rankIconFor(rankIndex));

        setAvatar(avatarView, avatarFileFor(entry.name(), isHumanPlayer));
    }

    /**
     * Resolves the avatar filename for a leaderboard entry.
     * Bot entries always get the bot avatar; human entries use the stored avatar index.
     *
     * @param entryName     the player name from the leaderboard
     * @param isHumanPlayer {@code true} if the entry belongs to the local human player
     * @return avatar filename relative to the images resource directory
     * @author juliappl
     */
    private String avatarFileFor(String entryName, boolean isHumanPlayer) {
        if (entryName != null && entryName.startsWith("Bot")) {
            return "Bot-Avatar.png";
        }
        String[] names = SessionStore.getPlayerNames();
        int[] avatars = SessionStore.getPlayerAvatars();
        if (names != null && avatars != null) {
            for (int i = 0; i < names.length && i < avatars.length; i++) {
                if (entryName != null && entryName.equalsIgnoreCase(names[i]) && avatars[i] >= 0) {
                    return AvatarSelectOverlay.getAvatarFilename(avatars[i]);
                }
            }
        }
        if (isHumanPlayer) {
            return AvatarSelectOverlay.getAvatarFilename(AvatarSelectOverlay.getCurrentSelectedAvatarIndex());
        }
        return "Bot-Avatar.png";
    }

    /**
     * Returns {@code true} when the given name belongs to the human player at this
     * client — matches against the logged-in username, the literal "You" fallback,
     * and the host slot from {@link SessionStore}.
     *
     * @param entryName the leaderboard name to check
     * @return {@code true} if the name identifies the local human player
     * @author juliappl
     */
    private boolean isCurrentUser(String entryName) {
        if (entryName == null)
            return false;

        String currentUser = SessionStore.getCurrentUsername();
        if (currentUser != null) {
            return currentUser.equalsIgnoreCase(entryName);
        }

        if ("You".equalsIgnoreCase(entryName))
            return true;

        String[] names = SessionStore.getPlayerNames();
        if (names != null && names.length > 0 && names[0] != null) {
            // In offline mode, the first player is usually the human
            return names[0].equalsIgnoreCase(entryName);
        }

        return false;
    }

    /**
     * Loads an image from {@code /de/blokus/images/} and sets it on the given ImageView.
     *
     * @param view     the target ImageView
     * @param filename the image filename within the images resource directory
     * @author juliappl
     */
    private void setAvatar(ImageView view, String filename) {
        if (view == null || filename == null)
            return;
        if (!AvatarSelectOverlay.setAvatarImage(view, filename, 80.0)) {
            LOG.log(Level.WARNING, "Avatar image not found: {0}", filename);
        }
    }

    /**
     * Returns the medal icon image for the given zero-based rank index (0–2).
     * Returns {@code null} for rank 3 and beyond (no medal icon).
     *
     * @param rankIndex zero-based rank position
     * @return the rank medal {@link Image}, or {@code null} if no icon exists
     * @author juliappl
     */
    private Image rankIconFor(int rankIndex) {
        String path = switch (rankIndex) {
            case 0 -> RANK_1_ICON;
            case 1 -> RANK_2_ICON;
            case 2 -> RANK_3_ICON;
            default -> null;
        };
        if (path == null) {
            return null;
        }
        return new Image(getClass().getResource(path).toExternalForm());
    }

    /**
     * Returns the current date and time formatted as {@code yyyyMMdd-HHmmss}
     * for use in screenshot filenames.
     *
     * @return formatted timestamp string
     * @author juliappl
     */
    private String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }

    /**
     * Converts a JavaFX {@link WritableImage} to a {@link BufferedImage} and writes
     * it to disk as a PNG file.
     *
     * @param image the snapshot to save
     * @param file  the target file
     * @return {@code true} if the file was written successfully
     * @author juliappl
     */
    private boolean savePng(WritableImage image, File file) {
        if (image == null || file == null) {
            return false;
        }

        int width = (int) Math.ceil(image.getWidth());
        int height = (int) Math.ceil(image.getHeight());
        PixelReader reader = image.getPixelReader();
        if (reader == null || width <= 0 || height <= 0) {
            return false;
        }

        BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }

        try {
            return ImageIO.write(buffered, "png", file);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Builds a fallback leaderboard from the current session data (active player slots),
     * or returns a hard-coded four-player list when no session data is available.
     *
     * @return a non-empty list of {@link LeaderboardEntry} objects with score 0
     * @author juliappl
     */
    private static List<LeaderboardEntry> defaultLeaderboard() {
        String[] names = SessionStore.getPlayerNames();
        boolean[] active = SessionStore.getActiveSlots();
        // If session data is available, only include active slots.
        if (names != null && active != null) {
            List<LeaderboardEntry> fallback = new ArrayList<>();
            for (int i = 0; i < Math.min(names.length, active.length); i++) {
                if (active[i] && names[i] != null && !names[i].isEmpty()) {
                    fallback.add(new LeaderboardEntry(names[i], 0));
                }
            }
            if (!fallback.isEmpty())
                return fallback;
        }
        // Hard fallback when no session data exists (e.g. direct scene jump in dev).
        List<LeaderboardEntry> fallback = new ArrayList<>();
        fallback.add(new LeaderboardEntry("You", 0));
        fallback.add(new LeaderboardEntry("Bot 1", 0));
        fallback.add(new LeaderboardEntry("Bot 2", 0));
        fallback.add(new LeaderboardEntry("Bot 3", 0));
        return fallback;
    }

    private record LeaderboardEntry(String name, int score) {
    }
}
