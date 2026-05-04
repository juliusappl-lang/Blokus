package de.blokus.gui.controller;

// @author juliappl

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.PlacedCell;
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
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;

public class GameScreenController {

    private static final Logger LOGGER = Logger.getLogger(GameScreenController.class.getName());

    private static final int BOARD_SIZE = 20;
    private static final int PALETTE_CELL_SIZE = 28;
    private static final int GRID_GAP = 1;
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
    @FXML private Pane dragLayer;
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
    @FXML private Button mirrorButton;
    @FXML private Button confirmButton;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    @FXML private Button chatSendButton;

    

    private final boolean[][] occupied = new boolean[BOARD_SIZE][BOARD_SIZE];
    private final Map<String, PieceTemplate> templates = new LinkedHashMap<>();
    private final Map<String, Integer>[] rotations = new HashMap[4];
    private final Map<String, Boolean>[] mirrors = new HashMap[4];
    private final Map<String, StackPane>[] paletteNodes = new HashMap[4];
    private final List<PlacedPiece> placedPieces = new ArrayList<>();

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
        UiAnimations.setupButtonHoverAnimation(mirrorButton);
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
        if (row == 0 && col == 0) {
            cell.getStyleClass().add("game-board-corner-blue");
        } else if (row == 0 && col == BOARD_SIZE - 1) {
            cell.getStyleClass().add("game-board-corner-green");
        } else if (row == BOARD_SIZE - 1 && col == 0) {
            cell.getStyleClass().add("game-board-corner-red");
        } else if (row == BOARD_SIZE - 1 && col == BOARD_SIZE - 1) {
            cell.getStyleClass().add("game-board-corner-yellow");
        }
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
                updateDragLayer(event.getSceneX(), event.getSceneY());
            }
        });
    }

    private boolean pendingContainsCell(int row, int col) {
        if (!hasPendingPlacement()) return false;
        boolean[][] shape = applyMirror(rotate(templates.get(pendingPieceId).shape, toQuarterTurns(rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0))), mirrors[currentPlayerIndex].getOrDefault(pendingPieceId, false));
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] && pendingAnchorRow + r == row && pendingAnchorCol + c == col) {
                    return true;
                }
            }
        }
        return false;
    }

    private void updateDragLayer(double sceneX, double sceneY) {
        if (activeDragPieceId == null || dragLayer == null) return;
        dragLayer.getChildren().clear();
        PieceTemplate template = templates.get(activeDragPieceId);
        if (template != null) {
            Pane preview = createPiecePreview(template, rotations[currentPlayerIndex].getOrDefault(activeDragPieceId, 0), PLAYER_COLORS[currentPlayerIndex], mirrors[currentPlayerIndex].getOrDefault(activeDragPieceId, false));
            javafx.geometry.Point2D local = dragLayer.sceneToLocal(sceneX, sceneY);
            if (local != null) {
                preview.setTranslateX(local.getX() - preview.getPrefWidth() / 2);
                preview.setTranslateY(local.getY() - preview.getPrefHeight() / 2);
            }
            dragLayer.getChildren().add(preview);
        }
    }

    private void updateBoardScale() {
        if (boardHost.getWidth() <= 0 || boardHost.getHeight() <= 0) {
            return;
        }
        double hostWidth = boardHost.getWidth();
        double hostHeight = boardHost.getHeight();
        Insets hostInsets = boardHost.getInsets();
        if (hostInsets != null) {
            hostWidth -= hostInsets.getLeft() + hostInsets.getRight();
            hostHeight -= hostInsets.getTop() + hostInsets.getBottom();
        }
        double gap = getBoardGapX();
        double availableWidth = hostWidth - (getBoardInsetLeft() + getBoardInsetRight()) - (gap * (BOARD_SIZE - 1));
        double availableHeight = hostHeight - (getBoardInsetTop() + getBoardInsetBottom()) - (gap * (BOARD_SIZE - 1));
        int available = (int) Math.floor(Math.min(availableWidth, availableHeight));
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
        double boardWidth = boardPixelWidth();
        double boardHeight = boardPixelHeight();
        boardGrid.setMinSize(0, 0);
        boardGrid.setPrefSize(boardWidth, boardHeight);
        boardGrid.setMaxSize(boardWidth, boardHeight);

        placedPiecesLayer.setMinSize(0, 0);
        placedPiecesLayer.setPrefSize(boardWidth, boardHeight);
        placedPiecesLayer.setMaxSize(boardWidth, boardHeight);

        ghostLayer.setMinSize(0, 0);
        ghostLayer.setPrefSize(boardWidth, boardHeight);
        ghostLayer.setMaxSize(boardWidth, boardHeight);
    }

    private double boardPixelWidth() {
        return getBoardInsetLeft() + getBoardInsetRight()
                + (BOARD_SIZE * currentCellSize)
                + ((BOARD_SIZE - 1.0) * getBoardGapX());
    }

    private double boardPixelHeight() {
        return getBoardInsetTop() + getBoardInsetBottom()
                + (BOARD_SIZE * currentCellSize)
                + ((BOARD_SIZE - 1.0) * getBoardGapY());
    }

    private void initPiecePalette() {
        registerTemplates();

        for (int p = 0; p < 4; p++) {
            paletteNodes[p] = new HashMap<>();
            rotations[p]    = new HashMap<>();
            mirrors[p]      = new HashMap<>();

            for (PieceTemplate template : templates.values()) {
                StackPane card = buildPalettePieceCard(template, p); // playerIndex mitgeben
                paletteNodes[p].put(template.id, card);
                rotations[p].put(template.id, 0);
            }
        }

        // Aktuelle Spieler-Palette anzeigen
        refreshPaletteForCurrentPlayer();

        if (piecePalette != null && piecePaletteScrollPane != null) {
            piecePalette.prefWrapLengthProperty()
                    .bind(piecePaletteScrollPane.widthProperty().subtract(24));
        }
    }

    private void refreshPaletteForCurrentPlayer() {
        piecePalette.getChildren().clear();
        piecePalette.getChildren().addAll(paletteNodes[currentPlayerIndex].values());
    }

    private StackPane buildPalettePieceCard(PieceTemplate template, int playerIndex) {
        StackPane card = new StackPane();
        card.getStyleClass().add("game-piece-card");
        card.setPadding(new Insets(10));
        card.setUserData(template.id);

        Pane preview = createPiecePreview(template, 0, PLAYER_COLORS[playerIndex], false);
        card.getChildren().add(preview);

        card.setOnMousePressed(event -> {
            selectedPieceId = template.id;
            activeDragPieceId = template.id;
            updateDragLayer(event.getSceneX(), event.getSceneY());
            turnLabel.setText("Dragging " + template.id + " (R rot, M mir)");
            event.consume();
        });

        card.setBorder(new Border(new BorderStroke(
                Color.web("#ffffff", 0.25),       // Farbe + Transparenz
                BorderStrokeStyle.SOLID,
                new CornerRadii(6),               // abgerundete Ecken
                new BorderWidths(1)               // Rahmenbreite
        )));

        card.setOnMouseEntered(e -> card.setBorder(new Border(new BorderStroke(
                Color.web("#ffffff", 0.6), BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)
        ))));
        card.setOnMouseExited(e -> card.setBorder(new Border(new BorderStroke(
                Color.web("#ffffff", 0.25), BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)
        ))));

        return card;
    }

    private Pane createPiecePreview(PieceTemplate template, int rotationStep, Color color) {
        return createPiecePreview(template, rotationStep, color, false);
    }

    private Pane createPiecePreview(PieceTemplate template, int rotationStep, Color color, boolean mirror) {
        int quarterTurns = toQuarterTurns(rotationStep);
        boolean[][] shape = applyMirror(rotate(template.shape, quarterTurns), mirror);
        Pane pane = new Pane();

        int rows = shape.length;
        int cols = rows == 0 ? 0 : shape[0].length;
        double cellStep = PALETTE_CELL_SIZE - 8.0;
        double cellSize = PALETTE_CELL_SIZE - 10.0;
        pane.setPrefWidth(cols * cellStep);
        pane.setPrefHeight(rows * cellStep);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (!shape[row][col]) {
                    continue;
                }
                Rectangle block = new Rectangle(cellSize, cellSize);
                block.setArcWidth(6);
                block.setArcHeight(6);
                block.setFill(color);
                block.setStroke(Color.web("#ffffff", 0.65));
                block.setStrokeWidth(1);
                block.getStyleClass().add("game-piece-block");
                block.setTranslateX(col * cellStep);
                block.setTranslateY(row * cellStep);
                pane.getChildren().add(block);
            }
        }
        return pane;
    }


    private boolean canPlace(String pieceId, int anchorRow, int anchorCol) {
        PieceTemplate template = templates.get(pieceId);
        if (template == null) return false;
        if (!paletteNodes[currentPlayerIndex].containsKey(pieceId) && !pieceId.equals(pendingPieceId) && !pieceId.equals(activeDragPieceId)) {
            return false;
        }

        boolean[][] shape = applyMirror(rotate(template.shape, toQuarterTurns(rotations[currentPlayerIndex].getOrDefault(pieceId, 0))), mirrors[currentPlayerIndex].getOrDefault(pieceId, false));
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col]) {
                    int boardRow = anchorRow + row;
                    int boardCol = anchorCol + col;
                    if (!isInsideBoard(boardRow, boardCol) || occupied[boardRow][boardCol]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean placePiece(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) return false;

        int rotation = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
        boolean mirror = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        PlacedPiece placement = new PlacedPiece(pieceId, anchorRow, anchorCol, rotation, currentPlayerIndex, mirror);
        placedPieces.add(placement);
        applyPlacementToOccupied(placement, true);
        playerScore += countPlacementCells(placement);

        renderPlacedPieces();

        StackPane usedCard = paletteNodes[currentPlayerIndex].remove(pieceId);
        if (usedCard != null) {
            piecePalette.getChildren().remove(usedCard);
        }
        if (pieceId.equals(selectedPieceId)) {
            selectedPieceId = null;
        }
        rotations[currentPlayerIndex].remove(pieceId);
        mirrors[currentPlayerIndex].remove(pieceId);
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
    //@author sagarip
    private void renderGameState(GameStateResponse response) {
        if (response == null || response.getOccupiedCells() == null) {
            return;
        }

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                occupied[row][col] = false;
            }
        }

        placedPieces.clear();
        placedPiecesLayer.getChildren().clear();

        playerScore = 0;
        bot1Score = 0;
        bot2Score = 0;
        bot3Score = 0;

        for (PlacedCell cell : response.getOccupiedCells()) {
            int row = cell.getRow();
            int col = cell.getCol();
            int playerIndex = cell.getPlayerIndex();

            if (!isInsideBoard(row, col)) {
                continue;
            }

            occupied[row][col] = true;

            Rectangle block = new Rectangle(currentCellSize, currentCellSize);
            block.getStyleClass().add("game-board-piece-block");
            block.setFill(PLAYER_COLORS[playerIndex]);
            block.setTranslateX(toBoardPixelX(col));
            block.setTranslateY(toBoardPixelY(row));

            placedPiecesLayer.getChildren().add(block);

            if (playerIndex == 0) {
                playerScore++;
            } else if (playerIndex == 1) {
                bot1Score++;
            } else if (playerIndex == 2) {
                bot2Score++;
            } else if (playerIndex == 3) {
                bot3Score++;
            }
    }

    currentPlayerIndex = response.getCurrentPlayerIndex();

    youScoreLabel.setText(String.valueOf(playerScore));
    bot1ScoreLabel.setText(String.valueOf(bot1Score));
    bot2ScoreLabel.setText(String.valueOf(bot2Score));
    bot3ScoreLabel.setText(String.valueOf(bot3Score));

    updateTurnLabel();
    updateScoreboardTurnHighlight();
    refreshPaletteForCurrentPlayer();
}

    //author @sagarip
    //@author juliappl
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

            if (placed) {
                turnLabel.setText("Move placed locally");
            }

            return;
        }

        try {
            AuthService authService = new AuthService();

            GameStateResponse response = authService.sendMove(
                    gameId,
                    pendingPieceId,
                    pendingAnchorRow,
                    pendingAnchorCol,
                    rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0),
                    buildPendingMoveCells()
            );

            clearPendingPlacement();
            clearGhostPreview();

            if (response.isMoveAccepted()) {
                renderGameState(response);
                turnLabel.setText("Move sent");
            } else {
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
        pendingPieceId = null;
        pendingAnchorRow = -1;
        pendingAnchorCol = -1;
    }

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

        if (x < 0 || y < 0) {
            clearHover();
            return;
        }

        int col = (int) (x / (currentCellSize + getBoardGapX()));
        int row = (int) (y / (currentCellSize + getBoardGapY()));

        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            if (row != hoverRow || col != hoverCol) {
                hoverRow = row;
                hoverCol = col;
                boolean valid = canPlace(activeDragPieceId, row, col);
                showGhostPreview(activeDragPieceId, row, col, valid);
            }
        } else {
            clearHover();
        }
    }

    private void clearHover() {
        if (hoverRow != -1 || hoverCol != -1) {
            hoverRow = -1;
            hoverCol = -1;
            if (!hasPendingPlacement()) {
                clearGhostPreview();
            } else if (activeDragPieceId == null) {
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
            } else {
                clearGhostPreview();
            }
        }
    }

    private void handleMouseReleased(javafx.scene.input.MouseEvent event) {
        if (activeDragPieceId != null) {
            if (hoverRow >= 0 && hoverCol >= 0) {
                boolean success = stagePendingPlacement(activeDragPieceId, hoverRow, hoverCol);
                if (!success) {
                    playInvalidMoveAnimation();
                    clearGhostPreview();
                } else {
                    activeDragPieceId = null;
                    dragLayer.getChildren().clear();
                    return;
                }
            }
            activeDragPieceId = null;
            hoverRow = -1;
            hoverCol = -1;
            dragLayer.getChildren().clear();
            if (hasPendingPlacement()) {
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
            } else {
                clearGhostPreview();
                updateTurnLabel();
            }
        }
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.R && (hasPendingPlacement() || activeDragPieceId != null)) {
            rotateActiveDragPiece();
            event.consume();
        } else if (event.getCode() == KeyCode.M && (hasPendingPlacement() || activeDragPieceId != null)) {
            mirrorActiveDragPiece();
            event.consume();
        }
    }

    @FXML
    private void onMirrorButtonClicked() {
        mirrorActiveDragPiece();
    }

    private void mirrorActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null) return;
        boolean isMirrored = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        mirrors[currentPlayerIndex].put(pieceId, !isMirrored);
        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            refreshPendingPreviewAfterRotation(pieceId);
        } else if (pieceId.equals(activeDragPieceId) && hoverRow >= 0 && hoverCol >= 0) {
            boolean valid = canPlace(pieceId, hoverRow, hoverCol);
            showGhostPreview(pieceId, hoverRow, hoverCol, valid);
        }
        if (activeDragPieceId != null && dragLayer != null && !dragLayer.getChildren().isEmpty()) {
            updateDragLayer(dragLayer.getScene().getWindow().getX(), dragLayer.getScene().getWindow().getY()); // Rough approximation without tracking global mouse pos outside event, but good enough.
        }
    }

    private void rotateActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null) {
            return;
        }
        rotatePieceLeft90(pieceId);
    }

    @FXML
    private void onRotateButtonClicked() {
        rotateActiveDragPiece();
    }

    private void rotatePieceLeft90(String pieceId) {
        int nextRotation = Math.floorMod(rotations[currentPlayerIndex].getOrDefault(pieceId, 0) - 1, ROTATION_STEPS);
        rotations[currentPlayerIndex].put(pieceId, nextRotation);
        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            refreshPendingPreviewAfterRotation(pieceId);
        } else if (pieceId.equals(activeDragPieceId) && hoverRow >= 0 && hoverCol >= 0) {
            boolean valid = canPlace(pieceId, hoverRow, hoverCol);
            showGhostPreview(pieceId, hoverRow, hoverCol, valid);
        }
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
        if (template == null) return;

        boolean[][] shape = applyMirror(rotate(template.shape, toQuarterTurns(rotations[currentPlayerIndex].getOrDefault(pieceId, 0))), mirrors[currentPlayerIndex].getOrDefault(pieceId, false));
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col]) {
                    int boardRow = anchorRow + row;
                    int boardCol = anchorCol + col;
                    if (isInsideBoard(boardRow, boardCol)) {
                        Rectangle ghost = buildGhostBlock(valid);
                        ghost.setTranslateX(toBoardPixelX(boardCol));
                        ghost.setTranslateY(toBoardPixelY(boardRow));
                        ghostLayer.getChildren().add(ghost);
                    }
                }
            }
        }
    }

    private Rectangle buildGhostBlock(boolean valid) {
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
        return ghost;
    }

    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    private void clearGhostPreview() {
        if (ghostLayer != null) {
            ghostLayer.getChildren().clear();
        }
    }

    private void renderPlacedPieces() {
        placedPiecesLayer.getChildren().clear();
        for (PlacedPiece placedPiece : placedPieces) {
            boolean[][] shape = applyMirror(rotate(templates.get(placedPiece.pieceId).shape, toQuarterTurns(placedPiece.rotation)), placedPiece.mirrored);
            for (int row = 0; row < shape.length; row++) {
                for (int col = 0; col < shape[row].length; col++) {
                    if (!shape[row][col]) {
                        continue;
                    }
                    int boardRow = placedPiece.anchorRow + row;
                    int boardCol = placedPiece.anchorCol + col;
                    if (isInsideBoard(boardRow, boardCol)) {
                        Rectangle block = new Rectangle(currentCellSize, currentCellSize);
                        block.getStyleClass().add("game-board-piece-block");
                        block.setFill(PLAYER_COLORS[placedPiece.playerIndex]);
                        block.setTranslateX(toBoardPixelX(boardCol));
                        block.setTranslateY(toBoardPixelY(boardRow));
                        placedPiecesLayer.getChildren().add(block);
                    }
                }
            }
        }
    }

    private PlacedPiece findPlacedPieceAt(int row, int col) {
        for (PlacedPiece placedPiece : placedPieces) {
            if (placementContainsCell(placedPiece, row, col)) {
                return placedPiece;
            }
        }
        return null;
    }

    private boolean placementContainsCell(PlacedPiece placedPiece, int row, int col) {
        boolean[][] shape = applyMirror(rotate(templates.get(placedPiece.pieceId).shape, toQuarterTurns(placedPiece.rotation)), placedPiece.mirrored);
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] && placedPiece.anchorRow + r == row && placedPiece.anchorCol + c == col) {
                    return true;
                }
            }
        }
        return false;
    }

    private void liftPlacedPiece(PlacedPiece placedPiece) {
        placedPieces.remove(placedPiece);
        applyPlacementToOccupied(placedPiece, false);
        playerScore = Math.max(0, playerScore - countPlacementCells(placedPiece));
        rotations[currentPlayerIndex].put(placedPiece.pieceId, placedPiece.rotation);
        mirrors[currentPlayerIndex].put(placedPiece.pieceId, placedPiece.mirrored);
        pendingPieceId = placedPiece.pieceId;
        pendingAnchorRow = placedPiece.anchorRow;
        pendingAnchorCol = placedPiece.anchorCol;
        selectedPieceId = placedPiece.pieceId;
        showGhostPreview(placedPiece.pieceId, pendingAnchorRow, pendingAnchorCol, true);
        renderPlacedPieces();
        updateLeaderboard();
    }

    private void applyPlacementToOccupied(PlacedPiece placedPiece, boolean setOccupied) {
        boolean[][] shape = applyMirror(rotate(templates.get(placedPiece.pieceId).shape, toQuarterTurns(placedPiece.rotation)), placedPiece.mirrored);
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (!shape[row][col]) {
                    continue;
                }
                int boardRow = placedPiece.anchorRow + row;
                int boardCol = placedPiece.anchorCol + col;
                if (isInsideBoard(boardRow, boardCol)) {
                    occupied[boardRow][boardCol] = setOccupied;
                }
            }
        }
    }

    private int countPlacementCells(PlacedPiece placedPiece) {
        boolean[][] shape = applyMirror(rotate(templates.get(placedPiece.pieceId).shape, toQuarterTurns(placedPiece.rotation)), placedPiece.mirrored);
        int count = 0;
        for (boolean[] row : shape) {
            for (boolean cell : row) {
                if (cell) {
                    count++;
                }
            }
        }
        return count;
    }

    private double toBoardPixelX(int colIndex) {
        return getBoardInsetLeft() + colIndex * (currentCellSize + getBoardGapX());
    }

    private double toBoardPixelY(int rowIndex) {
        return getBoardInsetTop() + rowIndex * (currentCellSize + getBoardGapY());
    }

    private double getBoardGapX() {
        return boardGrid != null ? boardGrid.getHgap() : GRID_GAP;
    }

    private double getBoardGapY() {
        return boardGrid != null ? boardGrid.getVgap() : GRID_GAP;
    }

    private double getBoardInsetLeft() {
        if (boardGrid == null || boardGrid.getInsets() == null) {
            return 0;
        }
        return boardGrid.getInsets().getLeft();
    }

    private double getBoardInsetRight() {
        if (boardGrid == null || boardGrid.getInsets() == null) {
            return 0;
        }
        return boardGrid.getInsets().getRight();
    }

    private double getBoardInsetTop() {
        if (boardGrid == null || boardGrid.getInsets() == null) {
            return 0;
        }
        return boardGrid.getInsets().getTop();
    }

    private double getBoardInsetBottom() {
        if (boardGrid == null || boardGrid.getInsets() == null) {
            return 0;
        }
        return boardGrid.getInsets().getBottom();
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
        refreshPaletteForCurrentPlayer();  // ← Palette wechseln
        updateTurnLabel();
        updateScoreboardTurnHighlight();
    }

    private void refreshPaletteColor() {
        for (Map.Entry<String, StackPane> entry : paletteNodes[currentPlayerIndex].entrySet()) {
            String pieceId = entry.getKey();
            PieceTemplate template = templates.get(pieceId);
            if (template == null) continue;
            int rotation = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
            entry.getValue().getChildren().setAll(
                    createPiecePreview(template, rotation, PLAYER_COLORS[currentPlayerIndex])
            );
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
        } catch (Exception ignored) {
            // Layout can fail during scene changes; safe to ignore.
        }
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
            LOGGER.log(Level.WARNING, "Failed to switch to EndGameView.fxml", e);
        }
    }

    @FXML
    private void onBackToLobbyClicked() {
        Stage stage = SceneManager.getStage(rootPane);
        try {
            SceneManager.switchTo(stage, "LobbyView.fxml");
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to switch to LobbyView.fxml", e);
        }
    }

    private void registerTemplates() {
        addTemplate("1", new String[]{"1"});

        addTemplate("2", new String[]{"1", "1"});

        addTemplate("3", new String[]{"1","1", "1"});
        addTemplate("4", new String[]{"10", "11"});

        addTemplate("5", new String[]{"1","1","1","1"});
        addTemplate("8", new String[]{"11", "11"});
        addTemplate("6", new String[]{"10","10","11"});
        addTemplate("7", new String[]{"01","11","01"});
        addTemplate("9", new String[]{"110", "011"});

        addTemplate("10", new String[]{"1","1","1","1","1"});
        addTemplate("11", new String[]{"1","1","1","11"});
        addTemplate("21", new String[]{"010", "111","010"});
        addTemplate("20", new String[]{"011", "110", "010"});
        addTemplate("19", new String[]{"100", "111", "001"});
        addTemplate("18", new String[]{"100", "110", "011"});
        addTemplate("17", new String[]{"100", "100", "111"});
        addTemplate("16", new String[]{"010", "010", "111"});
        addTemplate("15", new String[]{"1", "1", "11", "1"});
        addTemplate("14", new String[]{"11","01","11"});
        addTemplate("12", new String[]{"10", "10","11","01"});
        addTemplate("13", new String[]{"01", "11","11"});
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
        templates.put(id, new PieceTemplate(id, normalizeShape(shape)));
    }

    private boolean[][] normalizeShape(boolean[][] shape) {
        int minRow = Integer.MAX_VALUE;
        int minCol = Integer.MAX_VALUE;
        int maxRow = -1;
        int maxCol = -1;
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (shape[row][col]) {
                    minRow = Math.min(minRow, row);
                    minCol = Math.min(minCol, col);
                    maxRow = Math.max(maxRow, row);
                    maxCol = Math.max(maxCol, col);
                }
            }
        }
        if (maxRow < 0 || maxCol < 0) {
            return shape;
        }
        int rows = maxRow - minRow + 1;
        int cols = maxCol - minCol + 1;
        boolean[][] trimmed = new boolean[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                trimmed[row][col] = shape[minRow + row][minCol + col];
            }
        }
        return trimmed;
    }

    private boolean[][] rotate(boolean[][] shape, int turns) {
        if (shape == null || shape.length == 0 || shape[0].length == 0) return new boolean[0][0];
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

    private boolean[][] applyMirror(boolean[][] shape, boolean mirror) {
        if (!mirror || shape == null || shape.length == 0 || shape[0].length == 0) return shape;
        int rows = shape.length;
        int cols = shape[0].length;
        boolean[][] mirrored = new boolean[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                mirrored[row][cols - 1 - col] = shape[row][col];
            }
        }
        return mirrored;
    }

    private static final class PieceTemplate {
        private final String id;
        private final boolean[][] shape;

        private PieceTemplate(String id, boolean[][] shape) {
            this.id = id;
            this.shape = shape;
        }
    }
    //@author sagarip 
    private List<PlacedCell> buildPendingMoveCells() {
        List<PlacedCell> cells = new ArrayList<>();

        if (!hasPendingPlacement()) {
            return cells;
        }

        PieceTemplate template = templates.get(pendingPieceId);
        if (template == null) {
            return cells;
        }

        int rotation = rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0);
        boolean mirrored = mirrors[currentPlayerIndex].getOrDefault(pendingPieceId, false);

        boolean[][] shape = applyMirror(
                rotate(template.shape, toQuarterTurns(rotation)),
                mirrored
        );

        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length; col++) {
                if (!shape[row][col]) {
                    continue;
                }

                cells.add(new PlacedCell(
                        pendingAnchorRow + row,
                        pendingAnchorCol + col,
                        currentPlayerIndex
                ));
            }
        }

        return cells;
    }


    private static final class PlacedPiece {
        private final String pieceId;
        private final int anchorRow;
        private final int anchorCol;
        private final int rotation;
        private final int playerIndex;
        private final boolean mirrored;

        private PlacedPiece(String pieceId, int anchorRow, int anchorCol, int rotation, int playerIndex) {
            this(pieceId, anchorRow, anchorCol, rotation, playerIndex, false);
        }

        private PlacedPiece(String pieceId, int anchorRow, int anchorCol, int rotation, int playerIndex, boolean mirrored) {
            this.pieceId = pieceId;
            this.anchorRow = anchorRow;
            this.anchorCol = anchorCol;
            this.rotation = rotation;
            this.playerIndex = playerIndex;
            this.mirrored = mirrored;
        }
    }
}
















