package de.blokus.gui.controller;

// @author juliappl

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import javafx.application.Platform;
import javafx.animation.Animation;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.TransferMode;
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

public class GameScreenController {

    private static final int BOARD_SIZE = 20;
    private static final int PALETTE_CELL_SIZE = 28;
    private static final int GRID_GAP = 1;
    private static final int GRID_PADDING = 4;
    private static final int MIN_CELL_SIZE = 20;
    private static final int MAX_CELL_SIZE = 72;
    private static final int ROTATION_STEPS = 4;
    private static final Color[] PLAYER_COLORS = {
            Color.web("#339dff"), // Blue
            Color.web("#f0d000"), // Yellow
            Color.web("#e8304a"), // Red
            Color.web("#2ae88a")  // Green
    };
    private static final String[] PLAYER_NAMES = {"Blue", "Yellow", "Red", "Green"};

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
    @FXML private Label youScoreLabel;
    @FXML private Label bot1ScoreLabel;
    @FXML private Label bot2ScoreLabel;
    @FXML private Label bot3ScoreLabel;
    @FXML private HBox youScoreRow;
    @FXML private HBox bot1ScoreRow;
    @FXML private HBox bot2ScoreRow;
    @FXML private HBox bot3ScoreRow;
    @FXML private Button backToLobbyButton;
    @FXML private Button endGameButton;
    @FXML private Button rotateButton;
    @FXML private Button confirmButton;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    @FXML private Button chatSendButton;

    

    private final boolean[][] occupied = new boolean[BOARD_SIZE][BOARD_SIZE];
    private final Map<String, PieceTemplate> templates = new LinkedHashMap<>();
    private final Map<String, Integer> rotations = new HashMap<>();
    private final Map<String, StackPane> paletteNodes = new HashMap<>();
    private final List<int[]> placedCells = new ArrayList<>();

    private String activeDragPieceId;
    private int hoverRow = -1;
    private int hoverCol = -1;
    private int currentCellSize = PALETTE_CELL_SIZE;
    private int currentPlayerIndex;

    private final Random random = new Random();
    private ScaleTransition activeRowPulse;
    private HBox pulsingRow;
    private String selectedPieceId;
    private String pendingPieceId;
    private int pendingAnchorRow = -1;
    private int pendingAnchorCol = -1;
    private int playerScore;
    private int bot1Score;
    private int bot2Score;
    private int bot3Score;

    @FXML
    public void initialize() {
        bindBackground();
        initBoard();
        initPiecePalette();
        initLeaderboard();
        setupChat();
        installKeyboardControls();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
        UiAnimations.setupButtonHoverAnimation(backToLobbyButton);
        UiAnimations.setupButtonHoverAnimation(endGameButton);
        UiAnimations.setupButtonHoverAnimation(rotateButton);
        UiAnimations.setupButtonHoverAnimation(confirmButton);
        UiAnimations.setupButtonHoverAnimation(chatSendButton);
    }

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


    private void rebuildBoardCells() {
        boardGrid.getChildren().clear();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane cell = new StackPane();
                cell.getStyleClass().add("game-board-cell");
                if (row == 0 && col == 0) {
                    cell.getStyleClass().add("game-board-corner-blue");
                } else if (row == 0 && col == BOARD_SIZE - 1) {
                    cell.getStyleClass().add("game-board-corner-green");
                } else if (row == BOARD_SIZE - 1 && col == 0) {
                    cell.getStyleClass().add("game-board-corner-red");
                } else if (row == BOARD_SIZE - 1 && col == BOARD_SIZE - 1) {
                    cell.getStyleClass().add("game-board-corner-yellow");
                }
                cell.setPrefSize(currentCellSize, currentCellSize);
                final int targetRow = row;
                final int targetCol = col;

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

    private double boardPixelSize() {
        return (GRID_PADDING * 2.0) + (BOARD_SIZE * currentCellSize) + ((BOARD_SIZE - 1.0) * GRID_GAP);
    }

    private void initPiecePalette() {
        registerTemplates();

        for (PieceTemplate template : templates.values()) {
            StackPane card = buildPalettePieceCard(template);
            piecePalette.getChildren().add(card);
            paletteNodes.put(template.id, card);
            rotations.put(template.id, 0);
        }

        if (piecePalette != null && piecePaletteScrollPane != null) {
            // Keep palette wrapping responsive to available panel width.
            piecePalette.prefWrapLengthProperty().bind(piecePaletteScrollPane.widthProperty().subtract(24));
        }
    }

    private StackPane buildPalettePieceCard(PieceTemplate template) {
        StackPane card = new StackPane();
        card.getStyleClass().add("game-piece-card");
        card.setPadding(new Insets(10));
        card.setUserData(template.id);

        Pane preview = createPiecePreview(template, 0, PLAYER_COLORS[currentPlayerIndex], "game-piece-block");
        card.getChildren().add(preview);

        card.setOnMouseClicked(event -> {
            selectedPieceId = template.id;
            event.consume();
        });

        card.setOnDragDetected(event -> {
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

    private boolean canPlace(String pieceId, int anchorRow, int anchorCol) {
        PieceTemplate template = templates.get(pieceId);
        if (template == null || !paletteNodes.containsKey(pieceId)) {
            return false;
        }

        boolean[][] shape = rotate(template.shape, toQuarterTurns(rotations.getOrDefault(pieceId, 0)));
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
            }
        }
        return true;
    }

    private boolean placePiece(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) {
            return false;
        }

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
                playerScore++;
            }
        }

        renderPlacedPieces();

        StackPane usedCard = paletteNodes.remove(pieceId);
        if (usedCard != null) {
            piecePalette.getChildren().remove(usedCard);
        }
        if (pieceId.equals(selectedPieceId)) {
            selectedPieceId = null;
        }
        rotations.remove(pieceId);
        updateLeaderboard();
        advanceTurn();
        return true;
    }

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

    @FXML
    private void onConfirmButtonClicked() {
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

    private boolean hasPendingPlacement() {
        return pendingPieceId != null && pendingAnchorRow >= 0 && pendingAnchorCol >= 0;
    }

    private void clearPendingPlacement() {
        pendingPieceId = null;
        pendingAnchorRow = -1;
        pendingAnchorCol = -1;
    }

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

    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.R && hasPendingPlacement()) {
            rotateActiveDragPiece();
            event.consume();
        }
    }

    private void rotateActiveDragPiece() {
        rotatePendingPieceLeft90();
    }

    @FXML
    private void onRotateButtonClicked() {
        rotatePendingPieceLeft90();
    }

    private void rotatePendingPieceLeft90() {
        if (!hasPendingPlacement()) {
            turnLabel.setText("Place a piece first");
            return;
        }

        int nextRotation = Math.floorMod(rotations.getOrDefault(pendingPieceId, 0) - 1, ROTATION_STEPS);
        rotations.put(pendingPieceId, nextRotation);
        refreshPendingPreviewAfterRotation(pendingPieceId);
    }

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

    private void showGhostPreview(String pieceId, int anchorRow, int anchorCol, boolean valid) {
        ghostLayer.getChildren().clear();

        PieceTemplate template = templates.get(pieceId);
        if (template == null) {
            return;
        }

        boolean[][] shape = rotate(template.shape, toQuarterTurns(rotations.getOrDefault(pieceId, 0)));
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

    private double toBoardPixel(int index) {
        return GRID_PADDING + index * (currentCellSize + GRID_GAP);
    }

    private void clearGhostPreview() {
        ghostLayer.getChildren().clear();
    }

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

    private void advanceTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % PLAYER_COLORS.length;
        refreshPaletteColor();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
    }

    private void refreshPaletteColor() {
        for (Map.Entry<String, StackPane> entry : paletteNodes.entrySet()) {
            String pieceId = entry.getKey();
            PieceTemplate template = templates.get(pieceId);
            if (template == null) {
                continue;
            }
            int rotation = rotations.getOrDefault(pieceId, 0);
            entry.getValue().getChildren().setAll(createPiecePreview(template, rotation, PLAYER_COLORS[currentPlayerIndex], "game-piece-block"));
        }
    }

    private int toQuarterTurns(int rotationStep) {
        return Math.floorMod(rotationStep, ROTATION_STEPS);
    }

    private void updateTurnLabel() {
        if (turnLabel != null) {
            turnLabel.setText(PLAYER_NAMES[currentPlayerIndex] + " turn");
            turnLabel.setTextFill(PLAYER_COLORS[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));
        }
    }

    private void updateScoreboardTurnHighlight() {
        HBox[] rows = {youScoreRow, bot1ScoreRow, bot2ScoreRow, bot3ScoreRow};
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

    private void initLeaderboard() {
        bot1Score = 6 + random.nextInt(6);
        bot2Score = 4 + random.nextInt(6);
        bot3Score = 3 + random.nextInt(6);
        updateLeaderboard();
    }

    private void setupChat() {
        if (chatMessagesBox != null && chatMessagesBox.getChildren().isEmpty()) {
            Label sysMsg = new Label("System: Welcome to the lobby");
            sysMsg.getStyleClass().add("chat-message");
            chatMessagesBox.getChildren().add(sysMsg);
        }
    }

    @FXML
    private void onChatSendClicked() {
        if (chatInputField == null || chatMessagesBox == null) {
            return;
        }

        String text = chatInputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        Label msg = new Label("You: " + text);
        msg.getStyleClass().add("chat-message");
        chatMessagesBox.getChildren().add(msg);
        chatInputField.clear();

        try {
            if (chatScrollPane != null) {
                chatScrollPane.layout();
                chatScrollPane.setVvalue(1.0);
            }
            chatMessagesBox.layout();
        } catch (Exception ignored) {}
    }

    private void updateLeaderboard() {
        youScoreLabel.setText(String.valueOf(playerScore));

        bot1Score += random.nextInt(2);
        bot2Score += random.nextInt(2);
        bot3Score += random.nextInt(2);

        bot1ScoreLabel.setText(String.valueOf(bot1Score));
        bot2ScoreLabel.setText(String.valueOf(bot2Score));
        bot3ScoreLabel.setText(String.valueOf(bot3Score));
    }

    @FXML
    private void onEndGameClicked() {
        Stage stage = SceneManager.getStage(rootPane);
        try {
            EndGameController.setFinalScores(playerScore, bot1Score, bot2Score, bot3Score);
            SceneManager.switchTo(stage, "EndGameView.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onBackToLobbyClicked() {
        Stage stage = SceneManager.getStage(rootPane);
        try {
            SceneManager.switchTo(stage, "CreateGame.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void registerTemplates() {
        addTemplate("I1", new String[]{"1"});
        addTemplate("I2", new String[]{"11"});
        addTemplate("I3", new String[]{"111"});
        addTemplate("L3", new String[]{"10", "11"});

        addTemplate("I4", new String[]{"1111"});
        addTemplate("O4", new String[]{"11", "11"});
        addTemplate("L4", new String[]{"100", "111"});
        addTemplate("T4", new String[]{"111", "010"});
        addTemplate("Z4", new String[]{"110", "011"});

        addTemplate("F5", new String[]{"011", "110", "010"});
        addTemplate("I5", new String[]{"11111"});
        addTemplate("L5", new String[]{"1000", "1111"});
        addTemplate("N5", new String[]{"0011", "1110"});
        addTemplate("P5", new String[]{"11", "11", "10"});
        addTemplate("T5", new String[]{"111", "010", "010"});
        addTemplate("U5", new String[]{"101", "111"});
        addTemplate("V5", new String[]{"100", "100", "111"});
        addTemplate("W5", new String[]{"100", "110", "011"});
        addTemplate("X5", new String[]{"010", "111", "010"});
        addTemplate("Y5", new String[]{"1111", "0010"});
        addTemplate("Z5", new String[]{"1100", "0110", "0011"});
    }

    private void addTemplate(String id, String[] rows) {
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

    private boolean[][] rotate(boolean[][] shape, int turns) {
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
}

