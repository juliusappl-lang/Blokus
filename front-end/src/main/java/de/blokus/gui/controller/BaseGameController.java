package de.blokus.gui.controller;


import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.SessionStore;
import de.blokus.gui.service.AuthService;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Shared base for {@link GameScreenController} and
 * {@link TrigonGameScreenController}.
 * Contains every method and field that is identical (or near-identical) between
 * the two variants so the subclasses only carry game-mode-specific logic.
 *
 * @author juliappl
 */
abstract class BaseGameController {

    protected static final Logger LOGGER = Logger.getLogger(BaseGameController.class.getName());

    /**
     * Returns the current theme's player color array.
     *
     * @return array of four {@link Color} objects, one per player slot
     * @author juliappl
     */
    protected static Color[] PLAYER_COLORS() {
        return de.blokus.gui.ThemeManager.getPlayerColors();
    }


    @FXML protected StackPane rootPane;
    @FXML protected ImageView backgroundImage;
    @FXML protected Pane vignetteLayer;
    @FXML protected Label turnLabel;
    @FXML protected Label timerLabel;

    @FXML protected Label youScoreLabel;
    @FXML protected Label bot1ScoreLabel;
    @FXML protected Label bot2ScoreLabel;
    @FXML protected Label bot3ScoreLabel;

    @FXML protected Label youNameLabel;
    @FXML protected Label bot1NameLabel;
    @FXML protected Label bot2NameLabel;
    @FXML protected Label bot3NameLabel;

    @FXML protected HBox youScoreRow;
    @FXML protected HBox bot1ScoreRow;
    @FXML protected HBox bot2ScoreRow;
    @FXML protected HBox bot3ScoreRow;

    @FXML protected Button backToLobbyButton;
    @FXML protected Button endGameButton;
    @FXML protected Button rotateButton;
    @FXML protected Button mirrorButton;
    @FXML protected Button confirmButton;
    @FXML protected ScrollPane chatScrollPane;
    @FXML protected VBox chatMessagesBox;
    @FXML protected TextField chatInputField;
    @FXML protected Button chatSendButton;
    @FXML protected StackPane boardHost;
    @FXML protected Pane ghostLayer;
    @FXML protected Pane placedPiecesLayer;
    @FXML protected Pane dragLayer;
    @FXML protected Label moveErrorLabel;

    protected int localPlayerIndex = 0;
    protected int currentPlayerIndex = 0;
    protected int[] scores = new int[4];
    protected String[] playerNames = { "You", "Bot 1", "Bot 2", "Bot 3" };
    protected boolean[] activeSlots = { true, true, true, true };

    protected String activeDragPieceId;
    protected String selectedPieceId;
    protected String pendingPieceId;
    protected int pendingAnchorRow = -1;
    protected int pendingAnchorCol = -1;

    private ScaleTransition activeRowPulse;
    private HBox pulsingRow;
    private Label toastLabel;
    private SequentialTransition activeToast;


    /**
     * Rotates the currently dragged or selected piece by 90 degrees.
     *
     * @author juliappl
     */
    protected abstract void rotateActiveDragPiece();

    /**
     * Mirrors the currently dragged or selected piece along its vertical axis.
     *
     * @author juliappl
     */
    protected abstract void mirrorActiveDragPiece();

    /**
     * Handles the confirm button click to place the pending piece on the board.
     *
     * @author juliappl
     */
    @FXML protected abstract void onConfirmButtonClicked();


    /**
     * Wires hover/click animations on the common game buttons.
     *
     * @author juliappl
     */
    protected void setupButtonAnimations() {
        Button[] btns = { backToLobbyButton, endGameButton, rotateButton,
                mirrorButton, confirmButton, chatSendButton };
        for (Button b : btns) {
            if (b == null) continue;
            UiAnimations.setupButtonHoverAnimation(b);
            UiAnimations.clickButtonSound(b);
        }
    }

    /**
     * Binds background image and vignette overlay to root pane dimensions.
     *
     * @author juliappl
     */
    protected void bindBackground() {
        if (backgroundImage != null && rootPane != null) {
            backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
            backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
        }
        if (vignetteLayer != null && rootPane != null) {
            vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
            vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());
        }
    }

    /**
     * Registers keyboard (R/M/Enter) and global drag/release event filters.
     *
     * @author juliappl
     */
    protected void installKeyboardControls() {
        rootPane.setFocusTraversable(true);
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
                oldScene.removeEventFilter(KeyEvent.KEY_TYPED, this::handleKeyTyped);
                oldScene.removeEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
                oldScene.removeEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
            }
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
                newScene.addEventFilter(KeyEvent.KEY_TYPED, this::handleKeyTyped);
                newScene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
                newScene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
            }
        });

        if (rootPane.getScene() != null) {
            rootPane.getScene().addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
            rootPane.getScene().addEventFilter(KeyEvent.KEY_TYPED, this::handleKeyTyped);
            rootPane.getScene().addEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
            rootPane.getScene().addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
        }
    }

    /**
     * Suppresses R, M and Enter key-typed events while a piece is active so
     * they don't propagate to text fields or other controls.
     *
     * @param event the key-typed event
     * @author juliappl
     */
    private void handleKeyTyped(KeyEvent event) {
        if (!hasPendingPlacement() && activeDragPieceId == null) {
            return;
        }

        String character = event.getCharacter();

        if ("r".equalsIgnoreCase(character)
                || "m".equalsIgnoreCase(character)
                || "\r".equals(character)
                || "\n".equals(character)) {
            event.consume();
        }
    }


    /**
     * Handles R (rotate), M (mirror) and Enter (confirm) shortcuts when a piece
     * is being dragged or has a pending placement.
     *
     * @param event the key-pressed event
     * @author juliappl
     */
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.R && (hasPendingPlacement() || activeDragPieceId != null)) {
            rotateActiveDragPiece(); event.consume();
        } else if (event.getCode() == KeyCode.M && (hasPendingPlacement() || activeDragPieceId != null)) {
            mirrorActiveDragPiece(); event.consume();
        } else if (event.getCode() == KeyCode.ENTER && hasPendingPlacement()) {
            onConfirmButtonClicked(); event.consume();
        }
    }

    /**
     * Handles global mouse-dragged events for moving a piece across the board.
     *
     * @param event the mouse-dragged event
     * @author juliappl
     */
    protected abstract void handleMouseDragged(javafx.scene.input.MouseEvent event);

    /**
     * Handles global mouse-released events to drop a dragged piece onto the board.
     *
     * @param event the mouse-released event
     * @author juliappl
     */
    protected abstract void handleMouseReleased(javafx.scene.input.MouseEvent event);


    /**
     * FXML handler for the rotate button; delegates to {@link #rotateActiveDragPiece()}.
     *
     * @author juliappl
     */
    @FXML protected void onRotateButtonClicked() { rotateActiveDragPiece(); }

    /**
     * FXML handler for the mirror button; delegates to {@link #mirrorActiveDragPiece()}.
     *
     * @author juliappl
     */
    @FXML protected void onMirrorButtonClicked() { mirrorActiveDragPiece(); }

    //  Turn / scoreboard

    /**
     * Updates the turn label text and colour for the current player.
     *
     * @author juliappl
     */
    protected void updateTurnLabel() {
        if (turnLabel == null) return;
        String name = playerNames[currentPlayerIndex];
        turnLabel.setText((name != null ? name : "Player") + "'s turn");
        turnLabel.setTextFill(PLAYER_COLORS()[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));
    }

    /**
     * Highlights the current player's leaderboard row and starts a pulse animation.
     *
     * @author juliappl
     */
    protected void updateScoreboardTurnHighlight() {
        HBox[] rows = { youScoreRow, bot1ScoreRow, bot2ScoreRow, bot3ScoreRow };
        for (HBox row : rows)
            if (row != null) row.getStyleClass().remove("game-score-row-active");
        if (currentPlayerIndex >= 0 && currentPlayerIndex < rows.length && rows[currentPlayerIndex] != null) {
            rows[currentPlayerIndex].getStyleClass().add("game-score-row-active");
            startPulseOnRow(rows[currentPlayerIndex]);
        } else {
            stopPulse();
        }
    }

    /**
     * Starts a looping scale-pulse on the given leaderboard row.
     *
     * @author juliappl
     */
    protected void startPulseOnRow(HBox row) {
        if (row == null) return;
        if (pulsingRow == row && activeRowPulse != null && activeRowPulse.getStatus() == Animation.Status.RUNNING) return;
        stopPulse();
        pulsingRow = row;
        activeRowPulse = new ScaleTransition(Duration.millis(850), row);
        activeRowPulse.setFromX(1.0); activeRowPulse.setFromY(1.0);
        activeRowPulse.setToX(1.02);  activeRowPulse.setToY(1.02);
        activeRowPulse.setAutoReverse(true);
        activeRowPulse.setCycleCount(Animation.INDEFINITE);
        activeRowPulse.play();
    }

    /**
     * Stops the leaderboard pulse and resets the row scale to 1.
     *
     * @author juliappl
     */
    protected void stopPulse() {
        if (activeRowPulse != null) { activeRowPulse.stop(); activeRowPulse = null; }
        if (pulsingRow != null) { pulsingRow.setScaleX(1.0); pulsingRow.setScaleY(1.0); pulsingRow = null; }
    }

    /**
     * Refreshes all four score labels from the scores array.
     *
     * @author juliappl
     */
    protected void updateLeaderboard() {
        Label[] scoreLabels = { youScoreLabel, bot1ScoreLabel, bot2ScoreLabel, bot3ScoreLabel };
        Label[] nameLabels = { youNameLabel, bot1NameLabel, bot2NameLabel, bot3NameLabel };
        HBox[] rows = { youScoreRow, bot1ScoreRow, bot2ScoreRow, bot3ScoreRow };

        for (int i = 0; i < 4; i++) {
            boolean isActive = (activeSlots != null && i < activeSlots.length) ? activeSlots[i] : (playerNames[i] != null && !playerNames[i].isBlank());
            if (isActive && i < playerNames.length && playerNames[i] != null && !playerNames[i].isBlank()) {
                if (rows[i] != null) {
                    rows[i].setVisible(true);
                    rows[i].setManaged(true);
                }
                if (nameLabels[i] != null) {
                    String name = playerNames[i];
                    if (i == localPlayerIndex) {
                        nameLabels[i].setText(name + " (You)");
                    } else {
                        nameLabels[i].setText(name);
                    }
                }
                if (scoreLabels[i] != null) {
                    scoreLabels[i].setText(String.valueOf(scores[i]));
                }
            } else {
                if (rows[i] != null) {
                    rows[i].setVisible(false);
                    rows[i].setManaged(false);
                }
            }
        }
    }

    /**
     * Updates the timer label to show the remaining seconds for the current turn.
     * The label changes colour: green (≥30 s), yellow (10–29 s), red (&lt;10 s).
     * Pass 0 to hide the label (e.g. during a bot turn or when the game is over).
     *
     * @param remainingSeconds seconds left in the current turn; ≤0 hides the label
     * @author sestreit
     */
    protected void updateTimerLabel(long remainingSeconds) {
        if (timerLabel == null) return;
        if (remainingSeconds <= 0) {
            timerLabel.setText("");
            timerLabel.setStyle("");
            return;
        }
        timerLabel.setText("⏱ " + remainingSeconds + "s");
        String color;
        if (remainingSeconds >= 30) {
            color = "#4ade80"; // green
        } else if (remainingSeconds >= 10) {
            color = "#facc15"; // yellow
        } else {
            color = "#f87171"; // red
        }
        timerLabel.setStyle(
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: 700;"
        );
    }
    /**
     * Determines the local player's index based on the current username.
     * Defaults to 0 if not found or offline.
     *
     * @author juliappl
     */
    protected void findLocalPlayerIndex() {
        String me = de.blokus.gui.service.SessionStore.getCurrentUsername();
        String[] storedNames = de.blokus.gui.service.SessionStore.getPlayerNames();
        if (storedNames != null) {
            this.playerNames = storedNames;
        }
        boolean[] storedActive = de.blokus.gui.service.SessionStore.getActiveSlots();
        if (storedActive != null) {
            this.activeSlots = storedActive;
        }

        if (me == null) {
            localPlayerIndex = 0;
            updateLeaderboard();
            return;
        }
        for (int i = 0; i < playerNames.length; i++) {
            if (playerNames[i] != null && me.equalsIgnoreCase(playerNames[i])) {
                localPlayerIndex = i;
                updateLeaderboard();
                updateScoreboardTurnHighlight();
                return;
            }
        }
        localPlayerIndex = 0;
        updateLeaderboard();
    }

    /**
     * Creates a small colored circle to indicate a player's color in the leaderboard.
     *
     * @author juliappl
     */
    protected javafx.scene.shape.Circle createColorDot(int playerIndex) {
        javafx.scene.shape.Circle dot = new javafx.scene.shape.Circle(6);
        dot.setFill(PLAYER_COLORS()[playerIndex]);
        dot.setStroke(PLAYER_COLORS()[playerIndex].deriveColor(0, 1, 1.4, 0.6));
        dot.setStrokeWidth(1.5);
        // Add a small glow
        dot.setEffect(new javafx.scene.effect.DropShadow(
                javafx.scene.effect.BlurType.GAUSSIAN,
                PLAYER_COLORS()[playerIndex].deriveColor(0, 1, 1.2, 0.4),
                4, 0.2, 0, 0
        ));
        return dot;
    }


    /**
     * Returns {@code true} when a piece has been positioned but not yet confirmed.
     *
     * @return {@code true} if a pending placement exists
     * @author juliappl
     */
    protected boolean hasPendingPlacement() {
        return pendingPieceId != null && pendingAnchorRow >= 0 && pendingAnchorCol >= 0;
    }

    /**
     * Clears the pending placement state so no piece is awaiting confirmation.
     *
     * @author juliappl
     */
    protected void clearPendingPlacement() {
        pendingPieceId   = null;
        pendingAnchorRow = -1;
        pendingAnchorCol = -1;
    }


    /**
     * Resets all drag-related state and removes any drag visuals from the board.
     *
     * @author juliappl
     */
    protected abstract void clearDragState();

    /**
     * Ends the game and navigates to the next screen.
     * In round mode: records result and either shows the transition screen or the final EndGame.
     * In normal mode: goes straight to EndGame.
     *
     * @author juliappl
     */
    @FXML
    protected void onEndGameClicked() {
        String gameId = de.blokus.gui.service.SessionStore.getCurrentGameId();
        if (gameId != null && !gameId.isBlank()) {
            try {
                // If in a multiplayer session, notify the server first.
                // The polling will then pick up the FINISHED status and trigger the transition for everyone.
                new de.blokus.gui.service.AuthService().endGame(gameId);
                return;
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to end game on server", e);
                // Fallback to local end if server call fails
            }
        }
        triggerGameEndTransition();
    }

    /**
     * Performs the actual UI transition to the endgame or next round screen.
     *
     * @author juliappl
     */
    protected void triggerGameEndTransition() {
        clearDragState();
        stopPulse();
        stopGameStatePolling();
        Stage stage = SceneManager.getStage(rootPane);
        try {
            if (RoundSession.isActive()) {
                String mode = de.blokus.gui.service.SessionStore.getCurrentGameMode();
                boolean lowerIsBetter = !"TRIGON".equalsIgnoreCase(mode);
                RoundSession.recordRoundResultByPlacement(scores, lowerIsBetter);
                de.blokus.gui.service.SessionStore.setCurrentGameId(null);
                if (RoundSession.hasMoreRounds()) {
                    SceneManager.switchTo(stage, "RoundTransitionView.fxml");
                } else {
                    EndGameController.setRoundBasedFinal(true);
                    EndGameController.setFinalScores(RoundSession.getPlayerNames(), RoundSession.getCumulativeScores());
                    RoundSession.reset();
                    SceneManager.switchTo(stage, "EndGameView.fxml");
                }
            } else {
                EndGameController.setRoundBasedFinal(false);
                EndGameController.setFinalScores(playerNames, scores);
                SceneManager.switchTo(stage, "EndGameView.fxml");
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to switch scene after game end", e);
        }
    }

    /**
     * Shows a confirm dialog and returns to the lobby on acceptance.
     *
     * @author juliappl
     */
    @FXML
    protected void onBackToLobbyClicked() {
        de.blokus.gui.ConfirmDialog.show(
                rootPane,
                "Leave Game?",
                "Are you sure you want to leave the game and return to the home menu?",
                "Leave",
                "Stay",
                () -> {
                    clearDragState();
                    stopPulse();
                    stopGameStatePolling();

                    String gameId = SessionStore.getCurrentGameId();
                    if (gameId != null && !gameId.isBlank()) {
                        try {
                            AuthService authService = new AuthService();
                            authService.leaveGame(gameId);
                        } catch (Exception e) {
                            LOGGER.log(Level.WARNING, "Failed to leave game on server", e);
                        }
                    }

                    Stage stage = SceneManager.getStage(rootPane);
                    try {
                        SceneManager.switchTo(stage, "HomeView.fxml");
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Failed to switch to HomeView.fxml", e);
                    }
                });
    }

    /**
     * Override to stop polling
     * default is no-op (offline/Trigon)
     *
     *  @author juliappl
     *  */
    protected void stopGameStatePolling() {}


    /**
     * Shakes the board host to signal an invalid move.
     *
     * @author juliappl
     */
    protected void playInvalidMoveAnimation() {
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), boardHost);
        shake.setFromX(0); shake.setByX(8); shake.setCycleCount(4); shake.setAutoReverse(true);
        shake.setOnFinished(e -> boardHost.setTranslateX(0));
        shake.play();
        if (turnLabel != null) turnLabel.setText("Invalid move");
    }

    /**
     * Shows a brief toast notification at the bottom of the screen.
     *
     * @author juliappl
     */
    protected void showToast(String message) {
        if (rootPane == null) return;
        if (activeToast != null) { activeToast.stop(); activeToast = null; }
        if (toastLabel != null) rootPane.getChildren().remove(toastLabel);

        toastLabel = new Label(message);
        toastLabel.setStyle(
            "-fx-background-color: rgba(20,20,30,0.88);" +
            "-fx-text-fill: #f0e060;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: 700;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-background-radius: 20;" +
            "-fx-border-radius: 20;" +
            "-fx-border-color: rgba(240,224,96,0.55);" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.60),14,0.3,0,3);"
        );
        toastLabel.setMouseTransparent(true);
        StackPane.setAlignment(toastLabel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(toastLabel, new Insets(0, 0, 48, 0));
        toastLabel.setOpacity(0);
        rootPane.getChildren().add(toastLabel);

        FadeTransition fadeIn  = new FadeTransition(Duration.millis(180), toastLabel);
        fadeIn.setFromValue(0); fadeIn.setToValue(1);
        PauseTransition hold   = new PauseTransition(Duration.millis(1800));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), toastLabel);
        fadeOut.setFromValue(1); fadeOut.setToValue(0);

        activeToast = new SequentialTransition(fadeIn, hold, fadeOut);
        Label captured = toastLabel;
        activeToast.setOnFinished(e -> rootPane.getChildren().remove(captured));
        activeToast.play();
    }


    /**
     * Adds the welcome system message on startup.
     *
     * @author juliappl
     */
    protected void setupChat(String welcomeText, String cssClass) {
        if (chatMessagesBox != null && chatMessagesBox.getChildren().isEmpty()) {
            Label sysMsg = new Label(welcomeText);
            sysMsg.getStyleClass().add(cssClass);
            chatMessagesBox.getChildren().add(sysMsg);
        }
    }

    /**
     * Appends a user chat message and scrolls to the bottom.
     *
     * @author juliappl
     */
    protected void sendChatMessage(String cssClass) {
        if (chatInputField == null || chatMessagesBox == null) return;
        String text = chatInputField.getText().trim();
        if (text.isEmpty()) return;
        chatInputField.clear();

        String lobbyId = de.blokus.gui.service.SessionStore.getCurrentLobbyId();
        String sender = de.blokus.gui.service.SessionStore.getCurrentUsername();
        if (sender == null) sender = "You";
        final String finalSender = sender;

        if (lobbyId != null && !lobbyId.isBlank()) {
            new Thread(() -> {
                try {
                    new de.blokus.gui.service.AuthService()
                        .sendLobbyChatMessage(lobbyId, finalSender, text);
                } catch (Exception e) {
                    System.err.println("Could not send chat message: " + e.getMessage());
                }
            }).start();
        } else {
            Label msg = new Label(finalSender + ": " + text);
            msg.getStyleClass().add(cssClass);
            msg.setWrapText(true);
            msg.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            chatMessagesBox.getChildren().add(msg);
            javafx.application.Platform.runLater(() -> {
                try {
                    if (chatScrollPane != null) { chatScrollPane.layout(); chatScrollPane.setVvalue(1.0); }
                } catch (Exception ignored) {}
            });
        }
    }

    protected void pollChatMessages(int[] lastSeenCount) {
        String lobbyId = de.blokus.gui.service.SessionStore.getCurrentLobbyId();
        if (lobbyId == null || lobbyId.isBlank() || chatMessagesBox == null) return;

        new Thread(() -> {
            try {
                java.util.List<String> messages = new de.blokus.gui.service.AuthService()
                    .getLobbyChatMessages(lobbyId);

                javafx.application.Platform.runLater(() -> {
                    for (int i = lastSeenCount[0]; i < messages.size(); i++) {
                        Label msg = new Label(messages.get(i));
                        msg.getStyleClass().add("chat-message-game");
                        msg.setWrapText(true);
                        msg.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
                        chatMessagesBox.getChildren().add(msg);
                    }
                    lastSeenCount[0] = messages.size();
                    if (lastSeenCount[0] > 0 && chatScrollPane != null) {
                        chatScrollPane.setVvalue(1.0);
                    }
                });
            } catch (Exception e) {
                System.err.println("Could not fetch chat messages: " + e.getMessage());
            }
        }).start();
    }


    /**
     * Returns the left inset of the board grid, or 0 if unavailable.
     *
     * @param boardGrid the board grid region
     * @return left inset in pixels
     * @author juliappl
     */
    protected double getBoardInsetLeft(javafx.scene.layout.Region boardGrid) {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getLeft();
    }

    /**
     * Returns the right inset of the board grid, or 0 if unavailable.
     *
     * @param boardGrid the board grid region
     * @return right inset in pixels
     * @author juliappl
     */
    protected double getBoardInsetRight(javafx.scene.layout.Region boardGrid) {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getRight();
    }

    /**
     * Returns the top inset of the board grid, or 0 if unavailable.
     *
     * @param boardGrid the board grid region
     * @return top inset in pixels
     * @author juliappl
     */
    protected double getBoardInsetTop(javafx.scene.layout.Region boardGrid) {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getTop();
    }

    /**
     * Returns the bottom inset of the board grid, or 0 if unavailable.
     *
     * @param boardGrid the board grid region
     * @return bottom inset in pixels
     * @author juliappl
     */
    protected double getBoardInsetBottom(javafx.scene.layout.Region boardGrid) {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getBottom();
    }
}
