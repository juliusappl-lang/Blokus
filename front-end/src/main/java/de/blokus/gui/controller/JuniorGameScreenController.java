package de.blokus.gui.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.SessionStore;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class JuniorGameScreenController {

    private static final Logger LOG = Logger.getLogger(JuniorGameScreenController.class.getName());

    private static final int BOARD_SIZE = 14;
    private static final int PALETTE_CELL_SIZE = 28;
    private static final int GRID_GAP = 1;
    private static final int GRID_PADDING = 4;
    private static final int MIN_CELL_SIZE = 20;
    private static final int MAX_CELL_SIZE = 72;
    private static final int ROTATION_STEPS = 4;
    private static final int PLAYER_COUNT = 2;
    private static final int JUNIOR_STARTING_SCORE = 72;
    private static final long TURN_SECONDS = 60;
    private static final Color[] PLAYER_COLORS = {
            Color.web("#2ae88a"), 
            Color.web("#ff8c1a")  
    };
    private static final String[] DEFAULT_PLAYER_NAMES = {"Player 1", "Player 2"};
    private static final int[][] START_POINTS = {
            {4, 4},   
            {10, 10}  
    };

    private final String[] playerNames = new String[PLAYER_COUNT];

    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private FlowPane piecePalette;
    @FXML private ScrollPane piecePaletteScrollPane;
    @FXML private GridPane boardGrid;
    @FXML private StackPane boardHost;
    @FXML private Pane ghostLayer;
    @FXML private Pane placedPiecesLayer;
    @FXML private Label turnLabel;
    @FXML private Label timerLabel;
    @FXML private Label player1NameLabel;
    @FXML private Label player2NameLabel;
    @FXML private Label player1ScoreLabel;
    @FXML private Label player2ScoreLabel;
    @FXML private HBox player1ScoreRow;
    @FXML private HBox player2ScoreRow;
    @FXML private Button backToLobbyButton;
    @FXML private Button rotateButton;
    @FXML private Button confirmButton;
    @FXML private Button passButton;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    @FXML private Button chatSendButton;

    private final boolean[][] occupied = new boolean[BOARD_SIZE][BOARD_SIZE];
    private final List<Map<String, PieceTemplate>> playerTemplates = new ArrayList<>();
    private final List<Map<String, Integer>> playerRotations = new ArrayList<>();
    private final List<Map<String, StackPane>> playerPaletteNodes = new ArrayList<>();
    private final List<int[]> placedCells = new ArrayList<>();
    private final int[] playerScores = new int[PLAYER_COUNT];
    private final boolean[] firstMoveDone = new boolean[PLAYER_COUNT];
    private final boolean[] lastTurnPassed = new boolean[PLAYER_COUNT];
    private Timeline gameStatePolling;

    private String activeDragPieceId;
    private int hoverRow = -1;
    private int hoverCol = -1;
    private int currentCellSize = PALETTE_CELL_SIZE;
    private int currentPlayerIndex;
    private int localPlayerIndex = -1;

    private ScaleTransition activeRowPulse;
    private HBox pulsingRow;
    private String selectedPieceId;
    private String pendingPieceId;
    private int pendingAnchorRow = -1;
    private int pendingAnchorCol = -1;

    private Timeline turnCountdown;
    private long remainingTurnSeconds = TURN_SECONDS;

    /**
     * Initializes the Junior game screen, sets up the board, palette, chat and turn timer.
     *
     * @author lohuber
     */
    @FXML
    public void initialize() {
        bindBackground();
        initPlayers();
        loadPlayerNames();
        applyPlayerNamesToLeaderboard();
        initBoard();
        initPiecePalette();
        setupChat();
        installKeyboardControls();
        updateLeaderboard();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
        startTurnCountdown();
        startGameStatePolling();
        UiAnimations.setupButtonHoverAnimation(backToLobbyButton);
        UiAnimations.setupButtonHoverAnimation(rotateButton);
        UiAnimations.setupButtonHoverAnimation(confirmButton);
        UiAnimations.setupButtonHoverAnimation(passButton);
        UiAnimations.setupButtonHoverAnimation(chatSendButton);
    }

    /**
     * Loads the player names from the session store and identifies the local player.
     *
     * @author lohuber
     */
    private void loadPlayerNames() {
        String[] sessionNames = null;
        try {
            sessionNames = SessionStore.getPlayerNames();
        } catch (Exception ignored) {
            // Session may not be ready yet; fall back to default names below.
        }

        String me = de.blokus.gui.service.SessionStore.getCurrentUsername();
        for (int i = 0; i < PLAYER_COUNT; i++) {
            String name = (sessionNames != null && i < sessionNames.length) ? sessionNames[i] : null;
            playerNames[i] = (name != null && !name.isBlank()) ? name : DEFAULT_PLAYER_NAMES[i];
            playerScores[i] = JUNIOR_STARTING_SCORE;

            if (me != null && me.equalsIgnoreCase(playerNames[i])) {
                localPlayerIndex = i;
            }
        }
    }

    /**
     * Applies the player names to the leaderboard and marks the local player with "(You)".
     *
     * @author lohuber
     */
    private void applyPlayerNamesToLeaderboard() {
        String me = de.blokus.gui.service.SessionStore.getCurrentUsername();
        if (player1NameLabel != null) {
            String name = playerNames[0];
            if (me != null && me.equalsIgnoreCase(name)) name += " (You)";
            player1NameLabel.setText(name);
        }
        if (player2NameLabel != null) {
            String name = playerNames[1];
            if (me != null && me.equalsIgnoreCase(name)) name += " (You)";
            player2NameLabel.setText(name);
        }
    }

    /**
     * Starts the per-turn countdown timer and triggers a pass when time expires.
     *
     * @author lohuber
     */
    private void startTurnCountdown() {
        stopTurnCountdown();
        remainingTurnSeconds = TURN_SECONDS;
        updateTimerLabel(remainingTurnSeconds);
        turnCountdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (remainingTurnSeconds <= 0) {
                return;
            }
            remainingTurnSeconds--;
            updateTimerLabel(remainingTurnSeconds);
            if (remainingTurnSeconds <= 0) {
                onTurnTimeExpired();
            }
        }));
        turnCountdown.setCycleCount(Animation.INDEFINITE);
        turnCountdown.play();
    }

    /**
     * Stops the turn countdown timer if it is currently running.
     *
     * @author lohuber
     */
    private void stopTurnCountdown() {
        if (turnCountdown != null) {
            turnCountdown.stop();
            turnCountdown = null;
        }
    }

    /**
     * Resets the turn countdown to the configured default duration.
     *
     * @author lohuber
     */
    private void resetTurnCountdown() {
        remainingTurnSeconds = TURN_SECONDS;
        updateTimerLabel(remainingTurnSeconds);
    }

    /**
     * Handles the timeout case when the active player runs out of time on their turn.
     *
     * @author lohuber
     */
    private void onTurnTimeExpired() {
        clearPendingPlacement();
        clearGhostPreview();
        lastTurnPassed[currentPlayerIndex] = true;
        turnLabel.setText(playerNames[currentPlayerIndex] + " ran out of time");

        if (allPlayersPassed()) {
            finishGame();
            return;
        }
        advanceTurn();
    }

    /**
     * Updates the timer label with the remaining seconds and adjusts its color based on urgency.
     *
     * @author lohuber
     */
    private void updateTimerLabel(long remainingSeconds) {
        if (timerLabel == null) {
            return;
        }
        if (remainingSeconds <= 0) {
            timerLabel.setText("0s");
            timerLabel.setStyle(
                "-fx-text-fill: #f87171;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: 700;"
            );
            return;
        }
        timerLabel.setText("⏱ " + remainingSeconds + "s");
        String color;
        if (remainingSeconds >= 30) {
            color = "#4ade80"; 
        } else if (remainingSeconds >= 10) {
            color = "#facc15"; 
        } else {
            color = "#f87171"; 
        }
        timerLabel.setStyle(
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: 700;"
        );
    }

    /**
     * Binds the background image and vignette layer sizes to the root pane.
     *
     * @author lohuber
     */
    private void bindBackground() {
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
     * Initializes the per-player template, rotation and palette node maps.
     *
     * @author lohuber
     */
    private void initPlayers() {
        for (int i = 0; i < PLAYER_COUNT; i++) {
            playerTemplates.add(new LinkedHashMap<>());
            playerRotations.add(new HashMap<>());
            playerPaletteNodes.add(new HashMap<>());
        }
    }

    /**
     * Initializes the game board grid and hooks up listeners for responsive scaling.
     *
     * @author lohuber
     */
    private void initBoard() {
        boardGrid.setHgap(GRID_GAP);
        boardGrid.setVgap(GRID_GAP);
        placedPiecesLayer.setMouseTransparent(true);
        ghostLayer.setMouseTransparent(true);

        rebuildBoardCells();
        updateBoardLayersSize();

        boardHost.widthProperty().addListener((obs, oldVal, newVal) -> updateBoardScale());
        boardHost.heightProperty().addListener((obs, oldVal, newVal) -> updateBoardScale());
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> updateBoardScale());
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> updateBoardScale());

        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            newScene.widthProperty().addListener((o, oldW, newW) -> updateBoardScale());
            newScene.heightProperty().addListener((o, oldH, newH) -> updateBoardScale());
            newScene.windowProperty().addListener((o, oldWindow, newWindow) -> {
                if (newWindow instanceof Stage stage) {
                    stage.fullScreenProperty().addListener((sObs, oldValue, newValue) -> Platform.runLater(this::updateBoardScale));
                    stage.maximizedProperty().addListener((sObs, oldValue, newValue) -> Platform.runLater(this::updateBoardScale));
                    Platform.runLater(this::updateBoardScale);
                }
            });
            Platform.runLater(this::updateBoardScale);
        });
    }

    /**
     * Rebuilds all board cells and wires their drag, drop and click handlers.
     *
     * @author lohuber
     */
    private void rebuildBoardCells() {
        boardGrid.getChildren().clear();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane cell = new StackPane();
                cell.getStyleClass().add("game-board-cell");
                cell.setPrefSize(currentCellSize, currentCellSize);
                final int targetRow = row;
                final int targetCol = col;

                int startPlayerIndex = startPointOwner(row, col);
                if (startPlayerIndex >= 0) {
                    Rectangle marker = new Rectangle();
                    marker.widthProperty().bind(cell.widthProperty());
                    marker.heightProperty().bind(cell.heightProperty());
                    marker.setFill(PLAYER_COLORS[startPlayerIndex].deriveColor(0, 1, 1, 0.45));
                    marker.setStroke(PLAYER_COLORS[startPlayerIndex].deriveColor(0, 1, 1.2, 0.95));
                    marker.setStrokeWidth(2);
                    marker.setStrokeType(javafx.scene.shape.StrokeType.INSIDE);
                    marker.setMouseTransparent(true);
                    cell.getChildren().add(marker);
                }

                cell.setOnDragOver(event -> {
                    Dragboard dragboard = event.getDragboard();
                    if (dragboard.hasString()) {
                        boolean valid = canPlace(dragboard.getString(), targetRow, targetCol);
                        showGhostPreview(dragboard.getString(), targetRow, targetCol, valid);
                        hoverRow = targetRow;
                        hoverCol = targetCol;
                        if (valid) {
                            event.acceptTransferModes(TransferMode.COPY);
                        }
                    }
                    event.consume();
                });

                cell.setOnDragDropped(event -> {
                    Dragboard dragboard = event.getDragboard();
                    boolean success = false;
                    if (dragboard.hasString()) {
                        success = stagePendingPlacement(dragboard.getString(), targetRow, targetCol);
                    }
                    if (!success) {
                        playInvalidMoveAnimation();
                        clearGhostPreview();
                    }
                    event.setDropCompleted(success);
                    event.consume();
                });

                cell.setOnDragExited(event -> {
                    if (!event.getDragboard().hasString()) {
                        clearGhostPreview();
                    }
                    event.consume();
                });

                cell.setOnMouseClicked(event -> {
                    if (!hasPendingPlacement()) {
                        return;
                    }

                    boolean moved = stagePendingPlacement(pendingPieceId, targetRow, targetCol);
                    if (!moved) {
                        showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                        turnLabel.setText("Cannot move piece there");
                    }
                    event.consume();
                });

                boardGrid.add(cell, col, row);
            }
        }
    }

    /**
     * Returns the player index whose starting point is at the given cell, or -1 if none.
     *
     * @author lohuber
     */
    int startPointOwner(int row, int col) {
        for (int i = 0; i < PLAYER_COUNT; i++) {
            if (START_POINTS[i][0] == row && START_POINTS[i][1] == col) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Recalculates the cell size for the board so it fits the available host space.
     *
     * @author lohuber
     */
    private void updateBoardScale() {
        if (boardHost.getWidth() <= 0 || boardHost.getHeight() <= 0) {
            return;
        }
        int available = (int) Math.floor(Math.min(boardHost.getWidth(), boardHost.getHeight()) - (GRID_PADDING * 2) - (GRID_GAP * (BOARD_SIZE - 1)));
        int targetCell = Math.max(MIN_CELL_SIZE, Math.min(MAX_CELL_SIZE, available / BOARD_SIZE));
        if (targetCell == currentCellSize) {
            return;
        }
        currentCellSize = targetCell;
        rebuildBoardCells();
        updateBoardLayersSize();
        renderPlacedPieces();
        if (activeDragPieceId != null && hoverRow >= 0 && hoverCol >= 0) {
            boolean valid = canPlace(activeDragPieceId, hoverRow, hoverCol);
            showGhostPreview(activeDragPieceId, hoverRow, hoverCol, valid);
        }
    }

    /**
     * Updates the preferred sizes of the board grid, placed-pieces layer and ghost layer.
     *
     * @author lohuber
     */
    private void updateBoardLayersSize() {
        double boardSizePx = boardPixelSize();
        boardGrid.setMinSize(0, 0);
        boardGrid.setPrefSize(boardSizePx, boardSizePx);
        boardGrid.setMaxSize(boardSizePx, boardSizePx);

        placedPiecesLayer.setMinSize(0, 0);
        placedPiecesLayer.setPrefSize(boardSizePx, boardSizePx);
        placedPiecesLayer.setMaxSize(boardSizePx, boardSizePx);

        ghostLayer.setMinSize(0, 0);
        ghostLayer.setPrefSize(boardSizePx, boardSizePx);
        ghostLayer.setMaxSize(boardSizePx, boardSizePx);
    }

    /**
     * Computes the full pixel size of the board including padding and grid gaps.
     *
     * @author lohuber
     */
    private double boardPixelSize() {
        return (GRID_PADDING * 2.0) + (BOARD_SIZE * currentCellSize) + ((BOARD_SIZE - 1.0) * GRID_GAP);
    }

    /**
     * Initializes each player's piece palette with templates and palette cards.
     *
     * @author lohuber
     */
    private void initPiecePalette() {
        for (int i = 0; i < PLAYER_COUNT; i++) {
            registerTemplatesFor(i);
            for (PieceTemplate template : playerTemplates.get(i).values()) {
                StackPane card = buildPalettePieceCard(template, i);
                playerPaletteNodes.get(i).put(template.id, card);
                playerRotations.get(i).put(template.id, 0);
            }
        }

        if (piecePalette != null && piecePaletteScrollPane != null) {
            piecePalette.prefWrapLengthProperty().bind(piecePaletteScrollPane.widthProperty().subtract(24));
        }

        showPaletteForCurrentPlayer();
    }

    /**
     * Displays the piece palette belonging to the currently active player.
     *
     * @author lohuber
     */
    private void showPaletteForCurrentPlayer() {
        piecePalette.getChildren().clear();
        Map<String, StackPane> nodes = playerPaletteNodes.get(currentPlayerIndex);
        for (StackPane card : nodes.values()) {
            piecePalette.getChildren().add(card);
        }
    }

    /**
     * Builds a draggable palette card representing a single piece for the given player.
     *
     * @author lohuber
     */
    private StackPane buildPalettePieceCard(PieceTemplate template, int ownerIndex) {
        StackPane card = new StackPane();
        card.getStyleClass().add("game-piece-card");
        card.setPadding(new Insets(10));
        card.setUserData(template.id);

        Pane preview = createPiecePreview(template, 0, PLAYER_COLORS[ownerIndex], "game-piece-block");
        card.getChildren().add(preview);

        Border normal = new Border(new BorderStroke(
                Color.web("#ffffff", 0.25),
                BorderStrokeStyle.SOLID,
                new CornerRadii(6),
                new BorderWidths(1)));
        Border hovered = new Border(new BorderStroke(
                Color.web("#ffffff", 0.60),
                BorderStrokeStyle.SOLID,
                new CornerRadii(6),
                new BorderWidths(1)));
        DropShadow glow = new DropShadow(BlurType.GAUSSIAN,
                PLAYER_COLORS[ownerIndex].deriveColor(0, 1, 1, 0.55), 12, 0.25, 0, 0);
        card.setBorder(normal);
        card.setOnMouseEntered(e -> {
            card.setBorder(hovered);
            card.setEffect(glow);
        });
        card.setOnMouseExited(e -> {
            card.setBorder(normal);
            card.setEffect(null);
        });

        card.setOnMouseClicked(event -> {
            if (ownerIndex != currentPlayerIndex) {
                return;
            }
            selectedPieceId = template.id;
            event.consume();
        });

        card.setOnDragDetected(event -> {
            if (ownerIndex != currentPlayerIndex) {
                event.consume();
                return;
            }
            Dragboard dragboard = card.startDragAndDrop(TransferMode.COPY);
            ClipboardContent content = new ClipboardContent();
            content.putString(template.id);
            dragboard.setContent(content);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            dragboard.setDragView(card.snapshot(params, null), event.getX(), event.getY());
            activeDragPieceId = template.id;
            selectedPieceId = template.id;
            rootPane.requestFocus();
            turnLabel.setText("Dragging " + template.id + " (R to rotate)");
            event.consume();
        });

        card.setOnDragDone(event -> {
            activeDragPieceId = null;
            hoverRow = -1;
            hoverCol = -1;
            if (hasPendingPlacement()) {
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                event.consume();
                return;
            }
            clearGhostPreview();
            if ("Move placed".equals(turnLabel.getText())) {
                return;
            }
            updateTurnLabel();
            event.consume();
        });

        return card;
    }

    /**
     * Creates a small preview pane rendering the piece shape with the given color and style.
     *
     * @author lohuber
     */
    private Pane createPiecePreview(PieceTemplate template, int rotationStep, Color color, String blockClass) {
        int quarterTurns = toQuarterTurns(rotationStep);
        boolean[][] shape = rotate(template.shape, quarterTurns);
        Pane pane = new Pane();

        int rows = shape.length;
        int cols = shape[0].length;
        pane.setPrefWidth(cols * (PALETTE_CELL_SIZE - 8));
        pane.setPrefHeight(rows * (PALETTE_CELL_SIZE - 8));

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!shape[row][col]) {
                    continue;
                }
                Rectangle block = new Rectangle(PALETTE_CELL_SIZE - 10, PALETTE_CELL_SIZE - 10);
                block.setArcWidth(6);
                block.setArcHeight(6);
                block.setFill(color);
                block.getStyleClass().add(blockClass);
                block.setTranslateX(col * (PALETTE_CELL_SIZE - 8));
                block.setTranslateY(row * (PALETTE_CELL_SIZE - 8));
                pane.getChildren().add(block);
            }
        }
        return pane;
    }

    /**
     * Checks whether the given piece can be placed at the specified anchor cell.
     *
     * @author lohuber
     */
    private boolean canPlace(String pieceId, int anchorRow, int anchorCol) {
        Map<String, PieceTemplate> templates = playerTemplates.get(currentPlayerIndex);
        Map<String, StackPane> nodes = playerPaletteNodes.get(currentPlayerIndex);
        PieceTemplate template = templates.get(pieceId);
        if (template == null || !nodes.containsKey(pieceId)) {
            return false;
        }

        boolean[][] shape = rotate(template.shape, toQuarterTurns(playerRotations.get(currentPlayerIndex).getOrDefault(pieceId, 0)));
        boolean coversStart = false;
        int startRow = START_POINTS[currentPlayerIndex][0];
        int startCol = START_POINTS[currentPlayerIndex][1];

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (!shape[row][col]) {
                    continue;
                }
                int boardRow = anchorRow + row;
                int boardCol = anchorCol + col;
                if (boardRow < 0 || boardRow >= BOARD_SIZE || boardCol < 0 || boardCol >= BOARD_SIZE) {
                    return false;
                }
                if (occupied[boardRow][boardCol]) {
                    return false;
                }
                if (boardRow == startRow && boardCol == startCol) {
                    coversStart = true;
                }
            }
        }

        if (!firstMoveDone[currentPlayerIndex] && !coversStart) {
            return false;
        }
        return true;
    }

    /**
     * Permanently places the given piece on the board and advances to the next turn.
     *
     * @author lohuber
     */
    private boolean placePiece(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) {
            return false;
        }

        Map<String, PieceTemplate> templates = playerTemplates.get(currentPlayerIndex);
        Map<String, Integer> rotations = playerRotations.get(currentPlayerIndex);
        Map<String, StackPane> nodes = playerPaletteNodes.get(currentPlayerIndex);

        PieceTemplate template = templates.get(pieceId);
        boolean[][] shape = rotate(template.shape, toQuarterTurns(rotations.getOrDefault(pieceId, 0)));

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (!shape[row][col]) {
                    continue;
                }
                int boardRow = anchorRow + row;
                int boardCol = anchorCol + col;
                occupied[boardRow][boardCol] = true;
                placedCells.add(new int[]{boardRow, boardCol, currentPlayerIndex});
                playerScores[currentPlayerIndex]--;
            }
        }

        renderPlacedPieces();

        StackPane usedCard = nodes.remove(pieceId);
        if (usedCard != null) {
            piecePalette.getChildren().remove(usedCard);
        }
        templates.remove(pieceId);
        rotations.remove(pieceId);
        if (pieceId.equals(selectedPieceId)) {
            selectedPieceId = null;
        }

        firstMoveDone[currentPlayerIndex] = true;
        lastTurnPassed[currentPlayerIndex] = false;
        updateLeaderboard();
        advanceTurn();
        return true;
    }

    /**
     * Stages a piece placement as pending so the player can confirm or adjust it.
     *
     * @author lohuber
     */
    private boolean stagePendingPlacement(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) {
            return false;
        }

        pendingPieceId = pieceId;
        pendingAnchorRow = anchorRow;
        pendingAnchorCol = anchorCol;
        selectedPieceId = pieceId;
        showGhostPreview(pieceId, anchorRow, anchorCol, true);
        turnLabel.setText("Placement ready - press Confirm");
        return true;
    }

    /**
     * Handles the Confirm button click by finalizing the pending piece placement.
     *
     * @author lohuber
     */
    @FXML
    private void onConfirmButtonClicked() {
        if (localPlayerIndex != -1 && currentPlayerIndex != localPlayerIndex) {
            turnLabel.setText("It's not your turn!");
            return;
        }

        if (!hasPendingPlacement()) {
            turnLabel.setText("Select and place a piece first");
            return;
        }

        boolean placed = placePiece(pendingPieceId, pendingAnchorRow, pendingAnchorCol);
        clearPendingPlacement();
        clearGhostPreview();
        if (placed) {
            turnLabel.setText("Move placed");
        }
    }

    /**
     * Handles the Pass button click by skipping the current player's turn.
     *
     * @author lohuber
     */
    @FXML
    private void onPassButtonClicked() {
        clearPendingPlacement();
        clearGhostPreview();
        lastTurnPassed[currentPlayerIndex] = true;
        turnLabel.setText(playerNames[currentPlayerIndex] + " passed");

        if (allPlayersPassed()) {
            finishGame();
            return;
        }
        advanceTurn();
    }

    /**
     * Returns true if every player has passed on their last turn.
     *
     * @author lohuber
     */
    private boolean allPlayersPassed() {
        for (boolean passed : lastTurnPassed) {
            if (!passed) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns true if a piece placement is currently staged as pending.
     *
     * @author lohuber
     */
    private boolean hasPendingPlacement() {
        return pendingPieceId != null && pendingAnchorRow >= 0 && pendingAnchorCol >= 0;
    }

    /**
     * Clears the pending piece placement state.
     *
     * @author lohuber
     */
    private void clearPendingPlacement() {
        pendingPieceId = null;
        pendingAnchorRow = -1;
        pendingAnchorCol = -1;
    }

    /**
     * Installs the keyboard event filter that drives rotation and confirm shortcuts.
     *
     * @author lohuber
     */
    private void installKeyboardControls() {
        rootPane.setFocusTraversable(true);
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
            }
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
            }
        });
    }

    /**
     * Handles keyboard input for rotating and confirming a pending piece.
     *
     * @author lohuber
     */
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.R && hasPendingPlacement()) {
            rotateActiveDragPiece();
            event.consume();
        } else if ((event.getCode() == KeyCode.C || event.getCode() == KeyCode.ENTER) && hasPendingPlacement()) {
            onConfirmButtonClicked();
            event.consume();
        }
    }

    /**
     * Rotates the currently pending piece by 90 degrees counter-clockwise.
     *
     * @author lohuber
     */
    private void rotateActiveDragPiece() {
        rotatePendingPieceLeft90();
    }

    /**
     * Handles the Rotate button click for the local player.
     *
     * @author lohuber
     */
    @FXML
    private void onRotateButtonClicked() {
        if (localPlayerIndex != -1 && currentPlayerIndex != localPlayerIndex) {
            return;
        }
        rotatePendingPieceLeft90();
    }

    /**
     * Rotates the pending piece 90 degrees to the left and refreshes the ghost preview.
     *
     * @author lohuber
     */
    private void rotatePendingPieceLeft90() {
        if (!hasPendingPlacement()) {
            turnLabel.setText("Place a piece first");
            return;
        }

        Map<String, Integer> rotations = playerRotations.get(currentPlayerIndex);
        int nextRotation = Math.floorMod(rotations.getOrDefault(pendingPieceId, 0) - 1, ROTATION_STEPS);
        rotations.put(pendingPieceId, nextRotation);
        refreshPendingPreviewAfterRotation(pendingPieceId);
    }

    /**
     * Refreshes the ghost preview after a rotation and cancels the placement if it became invalid.
     *
     * @author lohuber
     */
    private void refreshPendingPreviewAfterRotation(String pieceId) {
        if (!hasPendingPlacement() || !pendingPieceId.equals(pieceId)) {
            return;
        }

        if (!canPlace(pendingPieceId, pendingAnchorRow, pendingAnchorCol)) {
            clearPendingPlacement();
            clearGhostPreview();
            turnLabel.setText("Pending placement invalid after rotation");
            return;
        }

        showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
    }

    /**
     * Renders a translucent ghost preview of the piece at the given anchor cell.
     *
     * @author lohuber
     */
    private void showGhostPreview(String pieceId, int anchorRow, int anchorCol, boolean valid) {
        ghostLayer.getChildren().clear();

        Map<String, PieceTemplate> templates = playerTemplates.get(currentPlayerIndex);
        PieceTemplate template = templates.get(pieceId);
        if (template == null) {
            return;
        }

        boolean[][] shape = rotate(template.shape, toQuarterTurns(playerRotations.get(currentPlayerIndex).getOrDefault(pieceId, 0)));
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (!shape[row][col]) {
                    continue;
                }

                int boardRow = anchorRow + row;
                int boardCol = anchorCol + col;
                if (boardRow < 0 || boardRow >= BOARD_SIZE || boardCol < 0 || boardCol >= BOARD_SIZE) {
                    continue;
                }

                Rectangle ghost = new Rectangle(currentCellSize, currentCellSize);
                Color pieceColor = PLAYER_COLORS[currentPlayerIndex];
                ghost.setArcWidth(6);
                ghost.setArcHeight(6);
                ghost.setStrokeWidth(1);
                if (valid) {
                    ghost.setFill(pieceColor.deriveColor(0, 1, 1, 0.42));
                    ghost.setStroke(pieceColor.deriveColor(0, 1, 1.2, 0.92));
                } else {
                    ghost.setFill(Color.web("#e74c3c", 0.42));
                    ghost.setStroke(Color.web("#ff8176", 0.95));
                }
                ghost.setTranslateX(toBoardPixel(boardCol));
                ghost.setTranslateY(toBoardPixel(boardRow));
                ghostLayer.getChildren().add(ghost);
            }
        }
    }

    /**
     * Renders all permanently placed piece blocks on the placed-pieces layer.
     *
     * @author lohuber
     */
    private void renderPlacedPieces() {
        placedPiecesLayer.getChildren().clear();
        for (int[] pos : placedCells) {
            Rectangle block = new Rectangle(currentCellSize, currentCellSize);
            block.getStyleClass().add("game-board-piece-block");
            int colorIndex = pos.length > 2 ? pos[2] : 0;
            block.setFill(PLAYER_COLORS[colorIndex]);
            block.setTranslateX(toBoardPixel(pos[1]));
            block.setTranslateY(toBoardPixel(pos[0]));
            placedPiecesLayer.getChildren().add(block);
        }
    }

    /**
     * Converts a board grid index to its pixel offset on the board layers.
     *
     * @author lohuber
     */
    private double toBoardPixel(int index) {
        return GRID_PADDING + index * (currentCellSize + GRID_GAP);
    }

    /**
     * Clears the ghost preview layer.
     *
     * @author lohuber
     */
    private void clearGhostPreview() {
        ghostLayer.getChildren().clear();
    }

    /**
     * Plays a short shake animation on the board to signal an invalid move.
     *
     * @author lohuber
     */
    private void playInvalidMoveAnimation() {
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), boardHost);
        shake.setFromX(0);
        shake.setByX(8);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.setOnFinished(e -> boardHost.setTranslateX(0));
        shake.play();
        turnLabel.setText("Invalid move");
    }

    /**
     * Advances the turn to the next player and updates all related UI state.
     *
     * @author lohuber
     */
    private void advanceTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % PLAYER_COUNT;
        showPaletteForCurrentPlayer();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
        resetTurnCountdown();
    }

    /**
     * Normalizes a rotation step to the range [0, ROTATION_STEPS).
     *
     * @author lohuber
     */
    int toQuarterTurns(int rotationStep) {
        return Math.floorMod(rotationStep, ROTATION_STEPS);
    }

    /**
     * Updates the turn label with the active player's name and color.
     *
     * @author lohuber
     */
    private void updateTurnLabel() {
        if (turnLabel != null) {
            turnLabel.setText(playerNames[currentPlayerIndex] + "'s Turn");
            turnLabel.setTextFill(PLAYER_COLORS[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));
        }
    }

    /**
     * Highlights the scoreboard row for the active player and starts the pulse animation.
     *
     * @author lohuber
     */
    private void updateScoreboardTurnHighlight() {
        HBox[] rows = {player1ScoreRow, player2ScoreRow};
        for (HBox row : rows) {
            if (row != null) {
                row.getStyleClass().remove("game-score-row-active");
            }
        }
        if (currentPlayerIndex >= 0 && currentPlayerIndex < rows.length && rows[currentPlayerIndex] != null) {
            HBox activeRow = rows[currentPlayerIndex];
            activeRow.getStyleClass().add("game-score-row-active");
            startPulseOnRow(activeRow);
        } else {
            stopPulse();
        }
    }

    /**
     * Starts a continuous scale pulse animation on the given scoreboard row.
     *
     * @author lohuber
     */
    private void startPulseOnRow(HBox row) {
        if (row == null) {
            return;
        }
        if (pulsingRow == row && activeRowPulse != null && activeRowPulse.getStatus() == Animation.Status.RUNNING) {
            return;
        }
        stopPulse();
        pulsingRow = row;
        activeRowPulse = new ScaleTransition(Duration.millis(850), row);
        activeRowPulse.setFromX(1.0);
        activeRowPulse.setFromY(1.0);
        activeRowPulse.setToX(1.02);
        activeRowPulse.setToY(1.02);
        activeRowPulse.setAutoReverse(true);
        activeRowPulse.setCycleCount(Animation.INDEFINITE);
        activeRowPulse.play();
    }

    /**
     * Stops the active scoreboard pulse animation and resets the row's scale.
     *
     * @author lohuber
     */
    private void stopPulse() {
        if (activeRowPulse != null) {
            activeRowPulse.stop();
            activeRowPulse = null;
        }
        if (pulsingRow != null) {
            pulsingRow.setScaleX(1.0);
            pulsingRow.setScaleY(1.0);
            pulsingRow = null;
        }
    }

    /**
     * Initializes the chat panel with a welcome system message.
     *
     * @author lohuber
     */
    private void setupChat() {
        if (chatMessagesBox != null && chatMessagesBox.getChildren().isEmpty()) {
            Label sysMsg = new Label("System: Welcome to Junior Mode");
            sysMsg.getStyleClass().add("chat-message");
            chatMessagesBox.getChildren().add(sysMsg);
        }
    }

    /**
     * Handles the chat Send button click by appending the typed message to the chat view.
     *
     * @author lohuber
     */
    @FXML
    private void onChatSendClicked() {
        if (chatInputField == null || chatMessagesBox == null) {
            return;
        }

        String text = chatInputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        Label msg = new Label(playerNames[currentPlayerIndex] + ": " + text);
        msg.getStyleClass().add("chat-message");
        chatMessagesBox.getChildren().add(msg);
        chatInputField.clear();

        try {
            if (chatScrollPane != null) {
                chatScrollPane.layout();
                chatScrollPane.setVvalue(1.0);
            }
            chatMessagesBox.layout();
        } catch (Exception ignored) {
            // Chat layout refresh is best-effort and safe to ignore.
        }
    }

    /**
     * Refreshes the leaderboard score labels with the current player scores.
     *
     * @author lohuber
     */
    private void updateLeaderboard() {
        player1ScoreLabel.setText(String.valueOf(playerScores[0]));
        player2ScoreLabel.setText(String.valueOf(playerScores[1]));
    }

    /**
     * Finishes the game and navigates to the appropriate end or round transition view.
     *
     * @author lohuber
     */
    private void finishGame() {
        stopTurnCountdown();
        stopGameStatePolling();
        Stage stage = SceneManager.getStage(rootPane);
        try {
            if (RoundSession.isActive()) {
                RoundSession.recordRoundResultByPlacement(playerScores, true);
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
                EndGameController.setFinalScores(playerNames, playerScores);
                SceneManager.switchTo(stage, "EndGameView.fxml");
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to navigate to end-game view", e);
        }
    }

    /**
     * Handles the Back to Lobby button click by stopping timers and returning to the lobby view.
     *
     * @author lohuber
     */
    @FXML
    private void onBackToLobbyClicked() {
        stopTurnCountdown();
        Stage stage = SceneManager.getStage(rootPane);
        try {
            SceneManager.switchTo(stage, "LobbyView.fxml");
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to navigate to LobbyView", e);
        }
    }

    /**
     * Registers the full set of Junior-mode piece templates for the given player.
     *
     * @author lohuber
     */
    private void registerTemplatesFor(int playerIndex) {
        Map<String, PieceTemplate> templates = playerTemplates.get(playerIndex);
        addTemplate(templates, "I1", new String[]{"1"});
        addTemplate(templates, "I2", new String[]{"11"});
        addTemplate(templates, "I3", new String[]{"111"});
        addTemplate(templates, "L3", new String[]{"10", "11"});

        addTemplate(templates, "I4", new String[]{"1111"});
        addTemplate(templates, "O4", new String[]{"11", "11"});
        addTemplate(templates, "L4", new String[]{"100", "111"});
        addTemplate(templates, "T4", new String[]{"111", "010"});
        addTemplate(templates, "Z4", new String[]{"110", "011"});

        addTemplate(templates, "F5", new String[]{"011", "110", "010"});
        addTemplate(templates, "I5", new String[]{"11111"});
        addTemplate(templates, "L5", new String[]{"1000", "1111"});
        addTemplate(templates, "N5", new String[]{"0011", "1110"});
        addTemplate(templates, "P5", new String[]{"11", "11", "10"});
        addTemplate(templates, "T5", new String[]{"111", "010", "010"});
        addTemplate(templates, "U5", new String[]{"101", "111"});
        addTemplate(templates, "V5", new String[]{"100", "100", "111"});
        addTemplate(templates, "W5", new String[]{"100", "110", "011"});
        addTemplate(templates, "X5", new String[]{"010", "111", "010"});
        addTemplate(templates, "Y5", new String[]{"1111", "0010"});
        addTemplate(templates, "Z5", new String[]{"1100", "0110", "0011"});
    }

    /**
     * Adds a piece template defined by a string row pattern to the given template map.
     *
     * @author lohuber
     */
    private void addTemplate(Map<String, PieceTemplate> templates, String id, String[] rows) {
        int maxCols = 0;
        for (String row : rows) {
            maxCols = Math.max(maxCols, row.length());
        }

        boolean[][] shape = new boolean[rows.length][maxCols];
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                shape[row][col] = rows[row].charAt(col) == '1';
            }
        }
        templates.put(id, new PieceTemplate(id, shape));
    }

    /**
     * Rotates a piece shape by the given number of 90-degree turns.
     *
     * @author lohuber
     */
    boolean[][] rotate(boolean[][] shape, int turns) {
        boolean[][] current = shape;
        int normalized = ((turns % 4) + 4) % 4;
        for (int i = 0; i < normalized; i++) {
            int rows = current.length;
            int cols = current[0].length;
            boolean[][] next = new boolean[cols][rows];
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    next[col][rows - 1 - row] = current[row][col];
                }
            }
            current = next;
        }
        return current;
    }

    private static final class PieceTemplate {
        private final String id;
        private final boolean[][] shape;

        private PieceTemplate(String id, boolean[][] shape) {
            this.id = id;
            this.shape = shape;
        }
    }

    /**
     * Starts polling the server for game state changes and finishes when the game is over.
     *
     * @author lohuber
     */
    private void startGameStatePolling() {
        String gameId = de.blokus.gui.service.SessionStore.getCurrentGameId();
        if (gameId == null || gameId.isBlank() || gameStatePolling != null) return;

        gameStatePolling = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            try {
                de.blokus.shared.GameStateResponse resp = new de.blokus.gui.service.AuthService().getGameState(gameId);
                if (resp != null && resp.isGameOver()) {
                    finishGame();
                }
            } catch (Exception ex) {
                LOG.log(Level.FINE, "Game state poll failed; will retry on next tick", ex);
            }
        }));
        gameStatePolling.setCycleCount(Animation.INDEFINITE);
        gameStatePolling.play();
    }

    /**
     * Stops the game state polling timer if it is currently running.
     *
     * @author lohuber
     */
    private void stopGameStatePolling() {
        if (gameStatePolling != null) {
            gameStatePolling.stop();
            gameStatePolling = null;
        }
    }
}
