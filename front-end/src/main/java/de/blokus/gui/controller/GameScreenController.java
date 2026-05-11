package de.blokus.gui.controller;

// @author juliappl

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
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.PlacedCell;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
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

public class GameScreenController {

    private static final Logger LOGGER = Logger.getLogger(GameScreenController.class.getName());

    private static final int BOARD_SIZE = 20;
    private static final int PALETTE_CELL_SIZE = 28;
    private static final int GRID_GAP = 1;
    private static final int MIN_CELL_SIZE = 20;
    private static final int MAX_CELL_SIZE = 72;
    private static final int ROTATION_STEPS = 4;
    private static final Color[] PLAYER_COLORS = {
            Color.web("#339dff"), // Blue  – player 0
            Color.web("#f0d000"), // Yellow – player 1
            Color.web("#e8304a"), // Red    – player 2
            Color.web("#2ae88a")  // Green  – player 3
    };

    // ── FXML bindings ────────────────────────────────────────────────────────
    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private FlowPane piecePalette;
    @FXML private ScrollPane piecePaletteScrollPane;
    @FXML private GridPane boardGrid;
    @FXML private StackPane boardHost;
    @FXML private Pane ghostLayer;
    @FXML private Pane placedPiecesLayer;
    @FXML private Pane dragLayer;
    @FXML private Label turnLabel;

    // Scoreboard score values
    @FXML private Label youScoreLabel;
    @FXML private Label bot1ScoreLabel;
    @FXML private Label bot2ScoreLabel;
    @FXML private Label bot3ScoreLabel;

    // Scoreboard player name labels (set dynamically from lobby)
    @FXML private Label youNameLabel;
    @FXML private Label bot1NameLabel;
    @FXML private Label bot2NameLabel;
    @FXML private Label bot3NameLabel;

    // Scoreboard rows (shown/hidden based on active slots)
    @FXML private HBox youScoreRow;
    @FXML private HBox bot1ScoreRow;
    @FXML private HBox bot2ScoreRow;
    @FXML private HBox bot3ScoreRow;

    @FXML private Button backToLobbyButton;
    @FXML private Button endGameButton;
    @FXML private Button rotateButton;
    @FXML private Button mirrorButton;
    @FXML private Button confirmButton;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    @FXML private Button chatSendButton;

    // ── Board state ────────────────────────────────────────────────────────────
    private final boolean[][] occupied = new boolean[BOARD_SIZE][BOARD_SIZE];
    private final Map<String, PieceTemplate> templates = new LinkedHashMap<>();
    @SuppressWarnings("unchecked")
    private final Map<String, Integer>[] rotations = new HashMap[4];
    @SuppressWarnings("unchecked")
    private final Map<String, Boolean>[] mirrors = new HashMap[4];
    @SuppressWarnings("unchecked")
    private final Map<String, StackPane>[] paletteNodes = new HashMap[4];
    private final List<PlacedPiece> placedPieces = new ArrayList<>();

    private String activeDragPieceId;
    private int hoverRow = -1;
    private int hoverCol = -1;
    private double lastMouseSceneX = 0;
    private double lastMouseSceneY = 0;
    private int currentCellSize = PALETTE_CELL_SIZE;
    private int currentPlayerIndex = 0;

    private ScaleTransition activeRowPulse;
    private HBox pulsingRow;
    private String selectedPieceId;
    private String pendingPieceId;
    private int pendingAnchorRow = -1;
    private int pendingAnchorCol = -1;

    // ── Toast notification state ──────────────────────────────────────────────
    private Label toastLabel;
    private SequentialTransition activeToast;

    // ── Dynamic player data loaded from SessionStore ───────────────────────────
    private int[] scores = new int[4];
    private String[] playerNames;
    private boolean[] activeSlots;

    private boolean myTurn = true;
    private Timeline gameStatePolling;


    // ── Init ──────────────────────────────────────────────────────────────────
    @FXML
    public void initialize() {
        loadLobbyConfig();
        bindBackground();
        initBoard();
        initPiecePalette();
        initLeaderboard();
        setupChat();
        installKeyboardControls();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
        UiAnimations.setupButtonHoverAnimation(backToLobbyButton);
        UiAnimations.clickButtonSound(backToLobbyButton);
        UiAnimations.setupButtonHoverAnimation(endGameButton);
        UiAnimations.clickButtonSound(endGameButton);
        UiAnimations.setupButtonHoverAnimation(rotateButton);
        UiAnimations.clickButtonSound(rotateButton);
        UiAnimations.setupButtonHoverAnimation(mirrorButton);
        UiAnimations.clickButtonSound(mirrorButton);
        UiAnimations.setupButtonHoverAnimation(confirmButton);
        UiAnimations.clickButtonSound(confirmButton);
        UiAnimations.setupButtonHoverAnimation(chatSendButton);
        UiAnimations.clickButtonSound(chatSendButton);
        Platform.runLater(() -> {
            loadInitialGameStateFromBackend();
            startGameStatePolling();
        });

    }

    private void loadLobbyConfig() {
        activeSlots = SessionStore.getActiveSlots();
        if (activeSlots == null) activeSlots = new boolean[]{true, true, true, true};

        playerNames = SessionStore.getPlayerNames();
        if (playerNames == null) playerNames = new String[]{"You", "Bot 1", "Bot 2", "Bot 3"};
        for (int i = 0; i < 4; i++) {
            if (activeSlots[i] && playerNames[i] == null) playerNames[i] = (i == 0) ? "You" : "Bot " + i;
            if (!activeSlots[i]) playerNames[i] = null; // ensure inactive slots stay null for EndGame
        }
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

    // ── Board setup ───────────────────────────────────────────────────────────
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
            if (newScene == null) return;
            newScene.widthProperty().addListener((o, oldW, newW) -> updateBoardScale());
            newScene.heightProperty().addListener((o, oldH, newH) -> updateBoardScale());
            newScene.windowProperty().addListener((o, oldWindow, newWindow) -> {
                if (newWindow instanceof Stage stage) {
                    stage.fullScreenProperty().addListener((sObs, oldV, newV) -> Platform.runLater(this::updateBoardScale));
                    stage.maximizedProperty().addListener((sObs, oldV, newV) -> Platform.runLater(this::updateBoardScale));
                    Platform.runLater(this::updateBoardScale);
                }
            });
            Platform.runLater(() -> {
                boardGrid.applyCss();
                updateBoardScale();
            });
        });
    }

    private void rebuildBoardCells() {
        boardGrid.getChildren().clear();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                boardGrid.add(createBoardCell(row, col), col, row);
            }
        }
    }

    private StackPane createBoardCell(int row, int col) {
        StackPane cell = new StackPane();
        cell.getStyleClass().add("game-board-cell");
        applyCornerStyle(cell, row, col);
        cell.setMinSize(currentCellSize, currentCellSize);
        cell.setPrefSize(currentCellSize, currentCellSize);
        cell.setMaxSize(currentCellSize, currentCellSize);
        attachCellHandlers(cell, row, col);
        return cell;
    }

    private void applyCornerStyle(StackPane cell, int row, int col) {
        if (row == 0 && col == 0)                             cell.getStyleClass().add("game-board-corner-blue");
        else if (row == 0 && col == BOARD_SIZE - 1)           cell.getStyleClass().add("game-board-corner-green");
        else if (row == BOARD_SIZE - 1 && col == 0)           cell.getStyleClass().add("game-board-corner-red");
        else if (row == BOARD_SIZE - 1 && col == BOARD_SIZE - 1) cell.getStyleClass().add("game-board-corner-yellow");
    }

    private void attachCellHandlers(StackPane cell, int row, int col) {
        cell.setOnMouseClicked(event -> {
            if (activeDragPieceId == null && hasPendingPlacement()) {
                boolean moved = stagePendingPlacement(pendingPieceId, row, col);
                if (!moved) {
                    showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                    turnLabel.setText("Cannot move piece there");
                }
            }
        });

        cell.setOnMousePressed(event -> {
            if (pendingContainsCell(row, col)) {
                activeDragPieceId = pendingPieceId;
                selectedPieceId = pendingPieceId;
                clearPendingPlacement();
                clearGhostPreview();
                turnLabel.setText("Dragging " + activeDragPieceId + " (R rot, M mir)");
                lastMouseSceneX = event.getSceneX();
                lastMouseSceneY = event.getSceneY();
                updateDragLayer(event.getSceneX(), event.getSceneY());
            }
        });
    }

    private boolean pendingContainsCell(int row, int col) {
        if (!hasPendingPlacement()) return false;
        PieceTemplate tmpl = templates.get(pendingPieceId);
        if (tmpl == null) return false;
        boolean[][] shape = applyMirror(
                rotate(tmpl.shape,
                        toQuarterTurns(rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0))),
                mirrors[currentPlayerIndex].getOrDefault(pendingPieceId, false));
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] && pendingAnchorRow + r == row && pendingAnchorCol + c == col) return true;
            }
        }
        return false;
    }

    private void updateDragLayer(double sceneX, double sceneY) {
        if (activeDragPieceId == null || dragLayer == null) return;
        dragLayer.getChildren().clear();
        PieceTemplate template = templates.get(activeDragPieceId);
        if (template != null) {
            Pane preview = createPiecePreview(template,
                    rotations[currentPlayerIndex].getOrDefault(activeDragPieceId, 0),
                    PLAYER_COLORS[currentPlayerIndex],
                    mirrors[currentPlayerIndex].getOrDefault(activeDragPieceId, false));
            javafx.geometry.Point2D local = dragLayer.sceneToLocal(sceneX, sceneY);
            if (local != null) {
                preview.setTranslateX(local.getX() - preview.getPrefWidth() / 2);
                preview.setTranslateY(local.getY() - preview.getPrefHeight() / 2);
            }
            dragLayer.getChildren().add(preview);
        }
    }

    private void updateBoardScale() {
        if (boardHost.getWidth() <= 0 || boardHost.getHeight() <= 0) return;
        double hostWidth = boardHost.getWidth();
        double hostHeight = boardHost.getHeight();
        Insets hostInsets = boardHost.getInsets();
        if (hostInsets != null) {
            hostWidth -= hostInsets.getLeft() + hostInsets.getRight();
            hostHeight -= hostInsets.getTop() + hostInsets.getBottom();
        }
        double gap = getBoardGapX();
        double availableWidth  = hostWidth  - (getBoardInsetLeft() + getBoardInsetRight())  - (gap * (BOARD_SIZE - 1));
        double availableHeight = hostHeight - (getBoardInsetTop()  + getBoardInsetBottom()) - (gap * (BOARD_SIZE - 1));
        int available   = (int) Math.floor(Math.min(availableWidth, availableHeight));
        int targetCell  = Math.max(MIN_CELL_SIZE, Math.min(MAX_CELL_SIZE, available / BOARD_SIZE));
        if (targetCell == currentCellSize) return;
        currentCellSize = targetCell;
        rebuildBoardCells();
        updateBoardLayersSize();
        renderPlacedPieces();
        if (activeDragPieceId != null && hoverRow >= 0 && hoverCol >= 0) {
            showGhostPreview(activeDragPieceId, hoverRow, hoverCol, canPlace(activeDragPieceId, hoverRow, hoverCol));
        }
    }

    private void updateBoardLayersSize() {
        double bw = boardPixelWidth();
        double bh = boardPixelHeight();
        for (javafx.scene.layout.Region r : new javafx.scene.layout.Region[]{boardGrid, placedPiecesLayer, ghostLayer}) {
            r.setMinSize(0, 0);
            r.setPrefSize(bw, bh);
            r.setMaxSize(bw, bh);
        }
    }

    private double boardPixelWidth() {
        return getBoardInsetLeft() + getBoardInsetRight() + (BOARD_SIZE * currentCellSize) + ((BOARD_SIZE - 1.0) * getBoardGapX());
    }

    private double boardPixelHeight() {
        return getBoardInsetTop() + getBoardInsetBottom() + (BOARD_SIZE * currentCellSize) + ((BOARD_SIZE - 1.0) * getBoardGapY());
    }

    // ── Piece palette ─────────────────────────────────────────────────────────
    private void initPiecePalette() {
        registerTemplates();
        for (int p = 0; p < 4; p++) {
            paletteNodes[p] = new HashMap<>();
            rotations[p]    = new HashMap<>();
            mirrors[p]      = new HashMap<>();
            for (PieceTemplate template : templates.values()) {
                StackPane card = buildPalettePieceCard(template, p);
                paletteNodes[p].put(template.id, card);
                rotations[p].put(template.id, 0);
            }
        }
        refreshPaletteForCurrentPlayer();
        if (piecePalette != null && piecePaletteScrollPane != null) {
            piecePalette.prefWrapLengthProperty().bind(piecePaletteScrollPane.widthProperty().subtract(24));
        }
    }

    private void refreshPaletteForCurrentPlayer() {
        piecePalette.getChildren().clear();
        List<String> ids = new ArrayList<>(paletteNodes[currentPlayerIndex].keySet());
        ids.sort((a, b) -> Integer.compare(Integer.parseInt(a), Integer.parseInt(b)));
        for (String id : ids) {
            piecePalette.getChildren().add(paletteNodes[currentPlayerIndex].get(id));
        }
    }

    private StackPane buildPalettePieceCard(PieceTemplate template, int playerIndex) {
        StackPane card = new StackPane();
        card.getStyleClass().add("game-piece-card");
        card.setPadding(new Insets(10));
        card.setUserData(template.id);
        card.getChildren().add(createPiecePreview(template, 0, PLAYER_COLORS[playerIndex], false));

        card.setOnMousePressed(event -> {
            if (!myTurn) {
            turnLabel.setText("Waiting for your turn");
            event.consume();
            return;
            }
            // Only allow drag when this piece still belongs to the current player's available set
            if (!paletteNodes[currentPlayerIndex].containsKey(template.id)) {
                event.consume();
                return;
            }
            selectedPieceId   = template.id;
            activeDragPieceId = template.id;
            lastMouseSceneX = event.getSceneX();
            lastMouseSceneY = event.getSceneY();
            updateDragLayer(event.getSceneX(), event.getSceneY());
            turnLabel.setText("Dragging " + template.id + " (R rot, M mir)");
            event.consume();
        });

        Border normal  = new Border(new BorderStroke(Color.web("#ffffff", 0.25), BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)));
        Border hovered = new Border(new BorderStroke(Color.web("#ffffff", 0.60), BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)));
        DropShadow cardGlow = new DropShadow(BlurType.GAUSSIAN, PLAYER_COLORS[playerIndex].deriveColor(0, 1, 1, 0.55), 12, 0.25, 0, 0);
        card.setBorder(normal);
        card.setOnMouseEntered(e -> { card.setBorder(hovered); card.setEffect(cardGlow); });
        card.setOnMouseExited(e -> { card.setBorder(normal); card.setEffect(null); });
        return card;
    }

    private Pane createPiecePreview(PieceTemplate template, int rotationStep, Color color) {
        return createPiecePreview(template, rotationStep, color, false);
    }

    private Pane createPiecePreview(PieceTemplate template, int rotationStep, Color color, boolean mirror) {
        boolean[][] shape = applyMirror(rotate(template.shape, toQuarterTurns(rotationStep)), mirror);
        Pane pane = new Pane();
        int rows = shape.length;
        int cols = rows == 0 ? 0 : shape[0].length;
        double cellStep = PALETTE_CELL_SIZE - 8.0;
        double cellSize = PALETTE_CELL_SIZE - 10.0;
        pane.setPrefWidth(cols * cellStep);
        pane.setPrefHeight(rows * cellStep);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!shape[row][col]) continue;
                Rectangle block = new Rectangle(cellSize, cellSize);
                block.setArcWidth(6); block.setArcHeight(6);
                block.setFill(color);
                block.setStroke(color.deriveColor(0, 1, 0.50, 1.0));
                block.setStrokeWidth(1.2);
                block.setEffect(new DropShadow(BlurType.GAUSSIAN, color.deriveColor(0, 1, 1, 0.40), 5, 0.20, 0, 1));
                block.getStyleClass().add("game-piece-block");
                block.setTranslateX(col * cellStep);
                block.setTranslateY(row * cellStep);
                pane.getChildren().add(block);
            }
        }
        return pane;
    }

    // ── Placement logic ───────────────────────────────────────────────────────

    // A piece is eligible to place only if it is still in the current player's
    // unplaced set OR it is the piece currently being staged (pending).
    // The activeDragPieceId is intentionally excluded: relying on it would allow
    // stale drag references to bypass the once-per-player guarantee.
    private boolean canPlace(String pieceId, int anchorRow, int anchorCol) {
        if (pieceId == null) return false;
        PieceTemplate template = templates.get(pieceId);
        if (template == null) return false;
        if (!paletteNodes[currentPlayerIndex].containsKey(pieceId)
                && !pieceId.equals(pendingPieceId)) {
            return false;
        }
        boolean[][] shape = applyMirror(
                rotate(template.shape, toQuarterTurns(rotations[currentPlayerIndex].getOrDefault(pieceId, 0))),
                mirrors[currentPlayerIndex].getOrDefault(pieceId, false));
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col]) {
                    int br = anchorRow + row, bc = anchorCol + col;
                    if (!isInsideBoard(br, bc) || occupied[br][bc]) return false;
                }
            }
        }
        return true;
    }

    private boolean placePiece(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) return false;
        // Double-check the piece is still in the palette (once-per-player guard)
        if (!paletteNodes[currentPlayerIndex].containsKey(pieceId)) return false;

        int rotation   = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
        boolean mirror = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        PlacedPiece placement = new PlacedPiece(pieceId, anchorRow, anchorCol, rotation, currentPlayerIndex, mirror);
        placedPieces.add(placement);
        applyPlacementToOccupied(placement, true);
        scores[currentPlayerIndex] += countPlacementCells(placement);
        renderPlacedPieces();
        StackPane usedCard = paletteNodes[currentPlayerIndex].remove(pieceId);
        if (usedCard != null) piecePalette.getChildren().remove(usedCard);
        if (pieceId.equals(selectedPieceId)) selectedPieceId = null;
        rotations[currentPlayerIndex].remove(pieceId);
        mirrors[currentPlayerIndex].remove(pieceId);
        updateLeaderboard();
        advanceTurn();
        return true;
    }

    private boolean stagePendingPlacement(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) return false;
        pendingPieceId    = pieceId;
        pendingAnchorRow  = anchorRow;
        pendingAnchorCol  = anchorCol;
        selectedPieceId   = pieceId;
        showGhostPreview(pieceId, anchorRow, anchorCol, true);
        turnLabel.setText("Placement ready - press Confirm");
        return true;
    }

    // @author sagarip
    private void renderGameState(GameStateResponse response) {
        if (response == null || response.getOccupiedCells() == null) return;

        for (int row = 0; row < BOARD_SIZE; row++)
            for (int col = 0; col < BOARD_SIZE; col++)
                occupied[row][col] = false;

        placedPieces.clear();
        placedPiecesLayer.getChildren().clear();
        for (int i = 0; i < 4; i++) scores[i] = 0;

        for (PlacedCell cell : response.getOccupiedCells()) {
            int row = cell.getRow(), col = cell.getCol(), pi = cell.getPlayerIndex();
            if (!isInsideBoard(row, col)) continue;
            occupied[row][col] = true;
            Color pColor = PLAYER_COLORS[Math.min(pi, 3)];
            Rectangle block = new Rectangle(currentCellSize, currentCellSize);
            block.setArcWidth(4); block.setArcHeight(4);
            block.setFill(pColor);
            block.setStroke(pColor.deriveColor(0, 1, 0.45, 1.0));
            block.setStrokeWidth(1.2);
            block.setTranslateX(toBoardPixelX(col));
            block.setTranslateY(toBoardPixelY(row));
            placedPiecesLayer.getChildren().add(block);
            if (pi >= 0 && pi < 4) scores[pi]++;
        }

        clearDragState();
        int newIndex = response.getCurrentPlayerIndex();
        currentPlayerIndex = (newIndex >= 0 && newIndex < 4) ? newIndex : 0;
        updateLeaderboard();
        updateTurnLabelFromGameState(response);
        updateScoreboardTurnHighlight();
        refreshPaletteForCurrentPlayer();

    }

    // @author sagarip / @author juliappl
    @FXML
    private void onConfirmButtonClicked() {
        if (!hasPendingPlacement()) {
            turnLabel.setText("Select and place a piece first");
            return;
        }

        String gameId = SessionStore.getCurrentGameId();
        if (gameId == null || gameId.isBlank()) {
            boolean placed = placePiece(pendingPieceId, pendingAnchorRow, pendingAnchorCol);
            clearPendingPlacement();
            clearGhostPreview();
            if (placed) turnLabel.setText("Move placed locally");
            return;
        }

        try {
            AuthService authService = new AuthService();

            String placedPieceId = pendingPieceId;


            List<PlacedCell> cells = buildPendingMoveCells();
            int rotation = rotations[currentPlayerIndex].getOrDefault(placedPieceId, 0);


            GameStateResponse response = authService.sendMove(
                    gameId,
                    pendingPieceId,
                    pendingAnchorRow,
                    pendingAnchorCol,
                    rotation,
                    cells
            );

            clearPendingPlacement();
            clearGhostPreview();
            dragLayer.getChildren().clear();

            if (response.isMoveAccepted()) {
                StackPane usedCard = paletteNodes[currentPlayerIndex].remove(placedPieceId);
                if (usedCard != null) {
                    piecePalette.getChildren().remove(usedCard);
                }

                rotations[currentPlayerIndex].remove(placedPieceId);
                mirrors[currentPlayerIndex].remove(placedPieceId);

                renderGameState(response);
                turnLabel.setText("Move sent");
            } else {
                renderGameState(response);
                turnLabel.setText(response.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
            turnLabel.setText("Could not send move");
        }

    }

    private boolean hasPendingPlacement() {
        return pendingPieceId != null && pendingAnchorRow >= 0 && pendingAnchorCol >= 0;
    }

    private void clearPendingPlacement() {
        pendingPieceId   = null;
        pendingAnchorRow = -1;
        pendingAnchorCol = -1;
    }

    // ── Keyboard / mouse input ────────────────────────────────────────────────
    private void installKeyboardControls() {
        rootPane.setFocusTraversable(true);
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
                oldScene.removeEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
                oldScene.removeEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
            }
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
                newScene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
                newScene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
            }
        });
    }

    private void handleMouseDragged(javafx.scene.input.MouseEvent event) {
        lastMouseSceneX = event.getSceneX();
        lastMouseSceneY = event.getSceneY();
        if (activeDragPieceId != null) {
            updateDragLayer(event.getSceneX(), event.getSceneY());
            updateHoverPosition(event.getSceneX(), event.getSceneY());
        }
    }

    private void updateHoverPosition(double sceneX, double sceneY) {
        if (boardGrid == null) return;
        javafx.geometry.Point2D local = boardGrid.sceneToLocal(sceneX, sceneY);
        if (local == null) return;
        double x = local.getX() - getBoardInsetLeft();
        double y = local.getY() - getBoardInsetTop();
        if (x < 0 || y < 0) { clearHover(); return; }
        int col = (int) (x / (currentCellSize + getBoardGapX()));
        int row = (int) (y / (currentCellSize + getBoardGapY()));
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            if (row != hoverRow || col != hoverCol) {
                hoverRow = row; hoverCol = col;
                showGhostPreview(activeDragPieceId, row, col, canPlace(activeDragPieceId, row, col));
            }
        } else {
            clearHover();
        }
    }

    private void clearHover() {
        if (hoverRow != -1 || hoverCol != -1) {
            hoverRow = -1; hoverCol = -1;
            if (!hasPendingPlacement()) clearGhostPreview();
            else if (activeDragPieceId == null) showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
            else clearGhostPreview();
        }
    }

    private void handleMouseReleased(javafx.scene.input.MouseEvent event) {
        if (activeDragPieceId == null) return;

        // Stale drag: piece was removed from palette (e.g. already placed) — cancel silently
        if (!paletteNodes[currentPlayerIndex].containsKey(activeDragPieceId)
                && !activeDragPieceId.equals(pendingPieceId)) {
            activeDragPieceId = null;
            hoverRow = -1; hoverCol = -1;
            dragLayer.getChildren().clear();
            if (hasPendingPlacement()) showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
            else clearGhostPreview();
            return;
        }

        if (hoverRow >= 0 && hoverCol >= 0) {
            boolean success = stagePendingPlacement(activeDragPieceId, hoverRow, hoverCol);
            if (!success) { playInvalidMoveAnimation(); clearGhostPreview(); }
            else          { activeDragPieceId = null; dragLayer.getChildren().clear(); return; }
        }
        activeDragPieceId = null; hoverRow = -1; hoverCol = -1;
        dragLayer.getChildren().clear();
        if (hasPendingPlacement()) showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        else { clearGhostPreview(); updateTurnLabel(); }
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.R && (hasPendingPlacement() || activeDragPieceId != null)) {
            rotateActiveDragPiece(); event.consume();
        } else if (event.getCode() == KeyCode.M && (hasPendingPlacement() || activeDragPieceId != null)) {
            mirrorActiveDragPiece(); event.consume();
        } else if (event.getCode() == KeyCode.ENTER && hasPendingPlacement()) {
            onConfirmButtonClicked(); event.consume();
        }
    }

    @FXML private void onMirrorButtonClicked() { mirrorActiveDragPiece(); }
    @FXML private void onRotateButtonClicked() { rotateActiveDragPiece(); }

    private void mirrorActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null) return;
        boolean prevMirror = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        mirrors[currentPlayerIndex].put(pieceId, !prevMirror);
        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            if (!canPlace(pendingPieceId, pendingAnchorRow, pendingAnchorCol)) {
                mirrors[currentPlayerIndex].put(pieceId, prevMirror); // roll back
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                showToast("Can't mirror here — try a different position");
                return;
            }
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (pieceId.equals(activeDragPieceId) && hoverRow >= 0 && hoverCol >= 0) {
            showGhostPreview(pieceId, hoverRow, hoverCol, canPlace(pieceId, hoverRow, hoverCol));
        }
        if (activeDragPieceId != null && dragLayer != null) {
            updateDragLayer(lastMouseSceneX, lastMouseSceneY);
        }
    }

    private void rotateActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null) return;
        int prevRotation = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
        int nextRotation = Math.floorMod(prevRotation - 1, ROTATION_STEPS);
        rotations[currentPlayerIndex].put(pieceId, nextRotation);
        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            if (!canPlace(pendingPieceId, pendingAnchorRow, pendingAnchorCol)) {
                rotations[currentPlayerIndex].put(pieceId, prevRotation); // roll back
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                showToast("Can't rotate here — try a different position");
                return;
            }
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (pieceId.equals(activeDragPieceId) && hoverRow >= 0 && hoverCol >= 0) {
            showGhostPreview(pieceId, hoverRow, hoverCol, canPlace(pieceId, hoverRow, hoverCol));
        }
        refreshPaletteCard(pieceId);
        if (activeDragPieceId != null && dragLayer != null) {
            updateDragLayer(lastMouseSceneX, lastMouseSceneY);
        }
    }

    // Re-renders the palette preview for the given piece so it always shows
    // the current rotation/mirror state — keeps palette and ghost in sync.
    // @author juliappl
    private void refreshPaletteCard(String pieceId) {
        StackPane card = paletteNodes[currentPlayerIndex].get(pieceId);
        PieceTemplate template = templates.get(pieceId);
        if (card == null || template == null) return;
        int rotation = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
        boolean mirror = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        card.getChildren().clear();
        card.getChildren().add(createPiecePreview(template, rotation,
                PLAYER_COLORS[currentPlayerIndex], mirror));
    }

    // ── Ghost / render ────────────────────────────────────────────────────────
    private void showGhostPreview(String pieceId, int anchorRow, int anchorCol, boolean valid) {
        ghostLayer.getChildren().clear();
        PieceTemplate template = templates.get(pieceId);
        if (template == null) return;
        boolean[][] shape = applyMirror(
                rotate(template.shape, toQuarterTurns(rotations[currentPlayerIndex].getOrDefault(pieceId, 0))),
                mirrors[currentPlayerIndex].getOrDefault(pieceId, false));
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (!shape[row][col]) continue;
                int br = anchorRow + row, bc = anchorCol + col;
                if (isInsideBoard(br, bc)) {
                    Rectangle ghost = buildGhostBlock(valid);
                    ghost.setTranslateX(toBoardPixelX(bc));
                    ghost.setTranslateY(toBoardPixelY(br));
                    ghostLayer.getChildren().add(ghost);
                }
            }
        }
    }

    private Rectangle buildGhostBlock(boolean valid) {
        Rectangle ghost = new Rectangle(currentCellSize, currentCellSize);
        Color pieceColor = PLAYER_COLORS[currentPlayerIndex];
        ghost.setArcWidth(6); ghost.setArcHeight(6);
        if (valid) {
            ghost.setFill(pieceColor.deriveColor(0, 1, 1, 0.42));
            ghost.setStroke(pieceColor.deriveColor(0, 1, 1.3, 1.0));
            ghost.setStrokeWidth(1.8);
            ghost.setEffect(new DropShadow(BlurType.GAUSSIAN,
                    pieceColor.deriveColor(0, 1, 1.2, 0.70), 7, 0.30, 0, 0));
        } else {
            ghost.setFill(Color.web("#e74c3c", 0.38));
            ghost.setStroke(Color.web("#ff8176", 0.90));
            ghost.setStrokeWidth(1.5);
        }
        return ghost;
    }

    private void clearGhostPreview() { if (ghostLayer != null) ghostLayer.getChildren().clear(); }

    private void renderPlacedPieces() {
        placedPiecesLayer.getChildren().clear();
        for (PlacedPiece pp : placedPieces) {
            PieceTemplate tmpl = templates.get(pp.pieceId);
            if (tmpl == null) continue;
            boolean[][] shape = applyMirror(rotate(tmpl.shape, toQuarterTurns(pp.rotation)), pp.mirrored);
            for (int row = 0; row < shape.length; row++) {
                for (int col = 0; col < shape[row].length; col++) {
                    if (!shape[row][col]) continue;
                    int br = pp.anchorRow + row, bc = pp.anchorCol + col;
                    if (isInsideBoard(br, bc)) {
                        Color pColor = PLAYER_COLORS[pp.playerIndex];
                        Rectangle block = new Rectangle(currentCellSize, currentCellSize);
                        block.setArcWidth(4); block.setArcHeight(4);
                        block.setFill(pColor);
                        block.setStroke(pColor.deriveColor(0, 1, 0.45, 1.0));
                        block.setStrokeWidth(1.2);
                        block.setTranslateX(toBoardPixelX(bc));
                        block.setTranslateY(toBoardPixelY(br));
                        placedPiecesLayer.getChildren().add(block);
                    }
                }
            }
        }
    }

    private void applyPlacementToOccupied(PlacedPiece pp, boolean setOccupied) {
        PieceTemplate tmpl = templates.get(pp.pieceId);
        if (tmpl == null) return;
        boolean[][] shape = applyMirror(rotate(tmpl.shape, toQuarterTurns(pp.rotation)), pp.mirrored);
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (!shape[row][col]) continue;
                int br = pp.anchorRow + row, bc = pp.anchorCol + col;
                if (isInsideBoard(br, bc)) occupied[br][bc] = setOccupied;
            }
        }
    }

    private int countPlacementCells(PlacedPiece pp) {
        PieceTemplate tmpl = templates.get(pp.pieceId);
        if (tmpl == null) return 0;
        boolean[][] shape = applyMirror(rotate(tmpl.shape, toQuarterTurns(pp.rotation)), pp.mirrored);
        int count = 0;
        for (boolean[] row : shape) for (boolean cell : row) if (cell) count++;
        return count;
    }

    // ── Turn / scoreboard ─────────────────────────────────────────────────────

    // Wipes all transient per-turn drag state so stale references from the
    // previous player cannot bleed into the next player's turn.
    private void clearDragState() {
        activeDragPieceId = null;
        selectedPieceId   = null;
        hoverRow = -1;
        hoverCol = -1;
        if (dragLayer != null) dragLayer.getChildren().clear();
        clearGhostPreview();
        clearPendingPlacement();
    }

    private void advanceTurn() {
        clearDragState();
        int next = currentPlayerIndex;
        int guard = 0;
        do {
            next = (next + 1) % 4;
            if (++guard > 4) { next = currentPlayerIndex; break; } // no other active slot
        } while (!activeSlots[next]);
        currentPlayerIndex = next;
        refreshPaletteForCurrentPlayer();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
    }

    private void updateTurnLabel() {
        if (turnLabel != null) {
            turnLabel.setText(playerNames[currentPlayerIndex] + "'s turn");
            turnLabel.setTextFill(PLAYER_COLORS[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));
        }
    }

    private void updateScoreboardTurnHighlight() {
        HBox[] rows = {youScoreRow, bot1ScoreRow, bot2ScoreRow, bot3ScoreRow};
        for (HBox row : rows) { if (row != null) row.getStyleClass().remove("game-score-row-active"); }
        if (currentPlayerIndex >= 0 && currentPlayerIndex < rows.length && rows[currentPlayerIndex] != null) {
            rows[currentPlayerIndex].getStyleClass().add("game-score-row-active");
            startPulseOnRow(rows[currentPlayerIndex]);
        } else {
            stopPulse();
        }
    }

    private void startPulseOnRow(HBox row) {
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

    private void stopPulse() {
        if (activeRowPulse != null) { activeRowPulse.stop(); activeRowPulse = null; }
        if (pulsingRow != null) { pulsingRow.setScaleX(1.0); pulsingRow.setScaleY(1.0); pulsingRow = null; }
    }

    private void initLeaderboard() {
        Label[] nameLabels = {youNameLabel, bot1NameLabel, bot2NameLabel, bot3NameLabel};
        HBox[]  scoreRows  = {youScoreRow,  bot1ScoreRow,  bot2ScoreRow,  bot3ScoreRow};
        for (int i = 0; i < 4; i++) {
            if (nameLabels[i] != null) nameLabels[i].setText(playerNames[i]);
            if (scoreRows[i]  != null) {
                scoreRows[i].setVisible(activeSlots[i]);
                scoreRows[i].setManaged(activeSlots[i]);
            }
        }
        updateLeaderboard();
    }

    private void updateLeaderboard() {
        Label[] scoreLabels = {youScoreLabel, bot1ScoreLabel, bot2ScoreLabel, bot3ScoreLabel};
        for (int i = 0; i < 4; i++) {
            if (scoreLabels[i] != null) scoreLabels[i].setText(String.valueOf(scores[i]));
        }
    }

    // ── Chat ──────────────────────────────────────────────────────────────────
    private void setupChat() {
        if (chatMessagesBox != null && chatMessagesBox.getChildren().isEmpty()) {
            Label sysMsg = new Label("System: Welcome to the game");
            sysMsg.getStyleClass().add("chat-message-game");
            chatMessagesBox.getChildren().add(sysMsg);
        }
    }

    @FXML
    private void onChatSendClicked() {
        if (chatInputField == null || chatMessagesBox == null) return;
        String text = chatInputField.getText().trim();
        if (text.isEmpty()) return;
        Label msg = new Label("You: " + text);
        msg.getStyleClass().add("chat-message-game");
        msg.setWrapText(true);
        msg.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        chatMessagesBox.getChildren().add(msg);
        chatInputField.clear();
        try {
            if (chatScrollPane != null) { chatScrollPane.layout(); chatScrollPane.setVvalue(1.0); }
            chatMessagesBox.layout();
        } catch (Exception ignored) {}
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    @FXML
    private void onEndGameClicked() {
        clearDragState();
        stopPulse();
        stopGameStatePolling();
        Stage stage = SceneManager.getStage(rootPane);
        try {
            EndGameController.setFinalScores(playerNames, scores);
            SceneManager.switchTo(stage, "EndGameView.fxml");
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to switch to EndGameView.fxml", e);
        }
    }

    @FXML
    private void onBackToLobbyClicked() {
        de.blokus.gui.ConfirmDialog.show(
                rootPane,
                "Leave Game?",
                "Are you sure you want to leave the game and return to the lobby?",
                "Leave",
                "Stay",
                () -> {
                    clearDragState();
                    stopPulse();
                    stopGameStatePolling();
                    Stage stage = SceneManager.getStage(rootPane);
                    try {
                        SceneManager.switchTo(stage, "LobbyView.fxml");
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Failed to switch to LobbyView.fxml", e);
                    }
                });
    }

    // ── Animation ─────────────────────────────────────────────────────────────
    private void playInvalidMoveAnimation() {
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), boardHost);
        shake.setFromX(0); shake.setByX(8); shake.setCycleCount(4); shake.setAutoReverse(true);
        shake.setOnFinished(e -> boardHost.setTranslateX(0));
        shake.play();
        turnLabel.setText("Invalid move");
        showToast("Can't place there — try a different position");
    }

    // ── Toast notification ────────────────────────────────────────────────────
    private void showToast(String message) {
        if (rootPane == null) return;
        if (activeToast != null) {
            activeToast.stop();
            activeToast = null;
        }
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

    // ── Coordinate helpers ────────────────────────────────────────────────────
    private double toBoardPixelX(int col) { return getBoardInsetLeft() + col * (currentCellSize + getBoardGapX()); }
    private double toBoardPixelY(int row) { return getBoardInsetTop()  + row * (currentCellSize + getBoardGapY()); }
    private double getBoardGapX()        { return boardGrid != null ? boardGrid.getHgap() : GRID_GAP; }
    private double getBoardGapY()        { return boardGrid != null ? boardGrid.getVgap() : GRID_GAP; }
    private double getBoardInsetLeft()   { return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getLeft(); }
    private double getBoardInsetRight()  { return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getRight(); }
    private double getBoardInsetTop()    { return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getTop(); }
    private double getBoardInsetBottom() { return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getBottom(); }
    private boolean isInsideBoard(int row, int col) { return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE; }

    // ── Shape math ────────────────────────────────────────────────────────────
    private int toQuarterTurns(int rotationStep) { return Math.floorMod(rotationStep, ROTATION_STEPS); }

    // Rotates the boolean shape 90° counter-clockwise per turn — matches the
    // backend Shape#rotate convention ((x, y) -> (y, -x) which is CCW in
    // screen coords with y pointing down). Both sides must agree, otherwise
    // ghost preview and the actual placed piece end up mirrored.
    // @author juliappl
    private boolean[][] rotate(boolean[][] shape, int turns) {
        if (shape == null || shape.length == 0 || shape[0].length == 0) return new boolean[0][0];
        boolean[][] current = shape;
        int normalized = ((turns % 4) + 4) % 4;
        for (int i = 0; i < normalized; i++) {
            int rows = current.length, cols = current[0].length;
            boolean[][] next = new boolean[cols][rows];
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++)
                    next[c][rows - 1 - r] = current[r][c];
            current = next;
        }
        return current;
    }

    private boolean[][] applyMirror(boolean[][] shape, boolean mirror) {
        if (!mirror || shape == null || shape.length == 0 || shape[0].length == 0) return shape;
        int rows = shape.length, cols = shape[0].length;
        boolean[][] mirrored = new boolean[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                mirrored[r][cols - 1 - c] = shape[r][c];
        return mirrored;
    }

    // ── Piece templates ───────────────────────────────────────────────────────
    private void registerTemplates() {
        addTemplate("1",  new String[]{"1"});
        addTemplate("2",  new String[]{"1","1"});
        addTemplate("3",  new String[]{"1","1","1"});
        addTemplate("4",  new String[]{"10","11"});
        addTemplate("5",  new String[]{"1","1","1","1"});
        addTemplate("8",  new String[]{"11","11"});
        addTemplate("6",  new String[]{"10","10","11"});
        addTemplate("7",  new String[]{"01","11","01"});
        addTemplate("9",  new String[]{"110","011"});
        addTemplate("10", new String[]{"1","1","1","1","1"});
        addTemplate("11", new String[]{"1","1","1","11"});
        addTemplate("21", new String[]{"010","111","010"});
        addTemplate("20", new String[]{"011","110","010"});
        addTemplate("19", new String[]{"100","111","001"});
        addTemplate("18", new String[]{"100","110","011"});
        addTemplate("17", new String[]{"100","100","111"});
        addTemplate("16", new String[]{"010","010","111"});
        addTemplate("15", new String[]{"1","1","11","1"});
        addTemplate("14", new String[]{"11","01","11"});
        addTemplate("12", new String[]{"10","10","11","01"});
        addTemplate("13", new String[]{"01","11","11"});
    }

    private void addTemplate(String id, String[] rows) {
        int maxCols = 0;
        for (String row : rows) maxCols = Math.max(maxCols, row.length());
        boolean[][] shape = new boolean[rows.length][maxCols];
        for (int r = 0; r < rows.length; r++)
            for (int c = 0; c < rows[r].length(); c++)
                shape[r][c] = rows[r].charAt(c) == '1';
        templates.put(id, new PieceTemplate(id, normalizeShape(shape)));
    }

    private boolean[][] normalizeShape(boolean[][] shape) {
        int minRow = Integer.MAX_VALUE, minCol = Integer.MAX_VALUE, maxRow = -1, maxCol = -1;
        for (int r = 0; r < shape.length; r++)
            for (int c = 0; c < shape[r].length; c++)
                if (shape[r][c]) { minRow=Math.min(minRow,r); minCol=Math.min(minCol,c); maxRow=Math.max(maxRow,r); maxCol=Math.max(maxCol,c); }
        if (maxRow < 0) return shape;
        int rows = maxRow - minRow + 1, cols = maxCol - minCol + 1;
        boolean[][] trimmed = new boolean[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                trimmed[r][c] = shape[minRow + r][minCol + c];
        return trimmed;
    }
    // @author sagarip
    private void loadInitialGameStateFromBackend() {
        String gameId = SessionStore.getCurrentGameId();

        if (gameId == null || gameId.isBlank()) {
            return;
        }

        try {
            AuthService authService = new AuthService();
            GameStateResponse response = authService.getGameState(gameId);
            renderGameState(response);
        } catch (Exception e) {
            e.printStackTrace();
            turnLabel.setText("Could not load game state");
        }
    }

    // @author sagarip
    private void updateTurnLabelFromGameState(GameStateResponse response) {
        String currentUser = SessionStore.getCurrentUsername();
        String currentPlayer = response.getCurrentPlayer();

        myTurn = currentPlayer != null && currentPlayer.equals(currentUser);

        if (myTurn) {
            turnLabel.setText("Your turn");
            confirmButton.setDisable(false);
            rotateButton.setDisable(false);
            mirrorButton.setDisable(false);
        } else {
            turnLabel.setText("Waiting for " + currentPlayer);
            confirmButton.setDisable(true);
            rotateButton.setDisable(true);
            mirrorButton.setDisable(true);
        }

        if (currentPlayerIndex >= 0 && currentPlayerIndex < PLAYER_COLORS.length) {
            turnLabel.setTextFill(PLAYER_COLORS[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));
        }
    }

    // @author sagarip
    private void startGameStatePolling() {
        String gameId = SessionStore.getCurrentGameId();

        if (gameId == null || gameId.isBlank()) {
            return;
        }

        if (gameStatePolling != null) {
            return;
        }

        gameStatePolling = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> refreshGameStateFromBackend())
        );
        gameStatePolling.setCycleCount(Animation.INDEFINITE);
        gameStatePolling.play();
    }

    // @author sagarip
    private void refreshGameStateFromBackend() {
        if (hasPendingPlacement() || activeDragPieceId != null) {
            return;
        }

        String gameId = SessionStore.getCurrentGameId();

        if (gameId == null || gameId.isBlank()) {
            return;
        }

        try {
            AuthService authService = new AuthService();
            GameStateResponse response = authService.getGameState(gameId);
            renderGameState(response);
        } catch (Exception e) {
            System.out.println("Could not refresh game state: " + e.getMessage());
        }
    }

    // @author sagarip
    private void stopGameStatePolling() {
        if (gameStatePolling != null) {
            gameStatePolling.stop();
            gameStatePolling = null;
        }
    }

    // @author sagarip
    private List<PlacedCell> buildPendingMoveCells() {
        List<PlacedCell> cells = new ArrayList<>();
        if (!hasPendingPlacement()) return cells;
        PieceTemplate template = templates.get(pendingPieceId);
        if (template == null) return cells;
        int rotation  = rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0);
        boolean mirrored = mirrors[currentPlayerIndex].getOrDefault(pendingPieceId, false);
        boolean[][] shape = applyMirror(rotate(template.shape, toQuarterTurns(rotation)), mirrored);
        for (int row = 0; row < shape.length; row++)
            for (int col = 0; col < shape[row].length; col++)
                if (shape[row][col])
                    cells.add(new PlacedCell(pendingAnchorRow + row, pendingAnchorCol + col, currentPlayerIndex));
        return cells;
    }

    // ── Inner records ─────────────────────────────────────────────────────────
    private static final class PieceTemplate {
        final String id;
        final boolean[][] shape;
        PieceTemplate(String id, boolean[][] shape) { this.id = id; this.shape = shape; }
    }

    private static final class PlacedPiece {
        final String pieceId;
        final int anchorRow, anchorCol, rotation, playerIndex;
        final boolean mirrored;

        PlacedPiece(String pieceId, int anchorRow, int anchorCol, int rotation, int playerIndex) {
            this(pieceId, anchorRow, anchorCol, rotation, playerIndex, false);
        }

        PlacedPiece(String pieceId, int anchorRow, int anchorCol, int rotation, int playerIndex, boolean mirrored) {
            this.pieceId = pieceId; this.anchorRow = anchorRow; this.anchorCol = anchorCol;
            this.rotation = rotation; this.playerIndex = playerIndex; this.mirrored = mirrored;
        }
    }
}
