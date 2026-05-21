package de.blokus.gui.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import de.blokus.game.Point;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.PlacedCell;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;


/**
 * Controller for the Trigon (triangular-grid) game variant.
 * Manages the hexagonal board, piece palette, drag-and-drop placement,
 * ghost previews, leaderboard, chat, and server state polling.
 *
 * @author juliappl
 */
public class TrigonGameScreenController extends BaseGameController {

    private static final int BOARD_ROWS = 18;
    private static final int BOARD_COLS = 35;
    private static final int PALETTE_CELL_SIZE = 26;
    private static final int MIN_CELL_SIZE = 16;
    private static final int MAX_CELL_SIZE = 44;
    private static final int ROTATION_STEPS = 6;
    private static final double TRI_HEIGHT_FACTOR = Math.sqrt(3) / 2.0;
    private Timeline gameStatePolling;
    private Timeline timerCountdown;
    private long lastKnownRemainingSeconds = 0;
    private long lastResponseTimestampMs = 0;


    private static final int[] FIELDS_IN_ROWS = {
            19, 21, 23, 25, 27, 29, 31, 33, 35, 35, 33, 31, 29, 27, 25, 23, 21, 19
    };

    private static final int[][] START_POINTS = {
            { 3, 17 }, { 6, 9 }, { 6, 25 }, { 11, 9 }, { 11, 25 }, { 14, 17 }
    };

    private static final Color CELL_COLOR_UP = Color.web("#1e2d4a", 0.88);
    private static final Color CELL_COLOR_DOWN = Color.web("#16233b", 0.92);
    private static final Color CELL_STROKE = Color.web("#4a6080", 0.70);
    private static final double CELL_STROKE_W = 0.9;

    @FXML
    private FlowPane piecePalette;
    @FXML
    private ScrollPane piecePaletteScrollPane;
    @FXML
    private Pane boardGrid;
    @FXML
    private Pane boardBase;

    private final boolean[][] occupied = new boolean[BOARD_ROWS][BOARD_COLS];
    private final boolean[][] validCell = new boolean[BOARD_ROWS][BOARD_COLS];
    private final Map<String, TrigonPieceShape> pieces = new LinkedHashMap<>();

    @SuppressWarnings("unchecked")
    private final Map<String, Integer>[] rotations = new HashMap[4];
    @SuppressWarnings("unchecked")
    private final Map<String, Boolean>[] mirrors = new HashMap[4];
    @SuppressWarnings("unchecked")
    private final Map<String, StackPane>[] paletteNodes = new HashMap[4];

    private final List<PlacedPiece> placedPieces = new ArrayList<>();
    private List<PlacedCell> serverCells = null;
    private final List<TriangleCell> boardCells = new ArrayList<>();

    private Polygon boardHex;
    private Polygon boardGridClip;
    private Polygon ghostClip;
    private Polygon placedClip;

    private TriangleCell hoverCell;
    private int currentCellSize = PALETTE_CELL_SIZE;
    private double lastDragSceneX = -1;
    private double lastDragSceneY = -1;

    /**
     * Called by JavaFX after all FXML fields have been injected.
     * Sets up all UI components, registers event handlers, and starts the first
     * turn.
     *
     * @author juliappl
     */
    @FXML
    public void initialize() {
        loadLobbyConfig();
        bindBackground();
        initBoard();
        findLocalPlayerIndex();
        initPiecePalette();
        initLeaderboard();
        setupChat("System: Welcome to the game", "chat-message-game");
        installKeyboardControls();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
        setupButtonAnimations();

        Platform.runLater(() -> {
            loadInitialGameStateFromBackend();
            startGameStatePolling();
        });
    }

    /**
     * Builds the board grid, sets up valid-cell data, and registers size-change
     * listeners so the board rescales when the window resizes or goes fullscreen.
     *
     * @author juliappl
     */
    private void initBoard() {
        placedPiecesLayer.setMouseTransparent(true);
        ghostLayer.setMouseTransparent(true);
        buildValidCells();
        rebuildBoardCells();
        updateBoardLayersSize();

        boardHost.widthProperty().addListener((obs, o, n) -> updateBoardScale());
        boardHost.heightProperty().addListener((obs, o, n) -> updateBoardScale());
        rootPane.widthProperty().addListener((obs, o, n) -> updateBoardScale());
        rootPane.heightProperty().addListener((obs, o, n) -> updateBoardScale());

        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null)
                return;
            newScene.widthProperty().addListener((o, oldW, newW) -> updateBoardScale());
            newScene.heightProperty().addListener((o, oldH, newH) -> updateBoardScale());
            newScene.windowProperty().addListener((o, oldWindow, newWindow) -> {
                if (newWindow instanceof Stage stage) {
                    stage.fullScreenProperty().addListener((s, ov, nv) -> Platform.runLater(this::updateBoardScale));
                    stage.maximizedProperty().addListener((s, ov, nv) -> Platform.runLater(this::updateBoardScale));
                    Platform.runLater(this::updateBoardScale);
                }
            });
            Platform.runLater(this::updateBoardScale);
        });
    }

    /**
     * Marks each (row, col) inside the hexagonal board outline as valid.
     * Uses {@link #FIELDS_IN_ROWS} to determine which columns are active per row.
     *
     * @author juliappl
     */
    private void buildValidCells() {
        for (int row = 0; row < BOARD_ROWS; row++) {
            int rowWidth = FIELDS_IN_ROWS[row];
            int offset = (BOARD_COLS - rowWidth) / 2;
            for (int col = offset; col < offset + rowWidth; col++) {
                validCell[row][col] = true;
            }
        }
    }

    /**
     * Clears and rebuilds all board triangle polygons using the current cell size.
     * Also attaches mouse handlers and adds start-point markers.
     *
     * @author juliappl
     */
    private void rebuildBoardCells() {
        boardGrid.getChildren().clear();
        boardCells.clear();
        for (int row = 0; row < BOARD_ROWS; row++) {
            for (int col = 0; col < BOARD_COLS; col++) {
                if (!validCell[row][col])
                    continue;
                boolean tipUp = tipUpAt(true, row, col);
                Polygon tri = createTriangle(row, col, currentCellSize, tipUp);
                tri.getStyleClass().add("trigon-board-cell");
                tri.getStyleClass().add(tipUp ? "trigon-board-cell-up" : "trigon-board-cell-down");
                tri.setFill(tipUp ? CELL_COLOR_UP : CELL_COLOR_DOWN);
                tri.setStroke(CELL_STROKE);
                tri.setStrokeWidth(CELL_STROKE_W);
                tri.setStrokeLineJoin(StrokeLineJoin.MITER);
                TriangleCell cell = new TriangleCell(row, col, tri);
                boardCells.add(cell);
                attachCellHandlers(tri, cell);
                boardGrid.getChildren().add(tri);

                if (isStartPoint(row, col)) {
                    Polygon marker = createStartMarker(row, col, currentCellSize, tipUp);
                    marker.getStyleClass().add("trigon-start-marker");
                    marker.setMouseTransparent(true);
                    boardGrid.getChildren().add(marker);
                }
            }
        }
    }

    /**
     * Returns {@code true} if (row, col) is one of the six starting-point
     * positions.
     *
     * @author juliappl
     */
    private boolean isStartPoint(int row, int col) {
        for (int[] p : START_POINTS) {
            if (p[0] == row && p[1] == col)
                return true;
        }
        return false;
    }

    /**
     * Attaches mouse click and press handlers to a board triangle so the player
     * can move a staged piece or start dragging a placed-pending piece.
     *
     * @author juliappl
     */
    private void attachCellHandlers(Polygon triangle, TriangleCell cell) {
        triangle.setOnMouseClicked(event -> {
            if (activeDragPieceId == null && hasPendingPlacement()) {
                boolean moved = stagePendingPlacement(pendingPieceId, cell.row, cell.col);
                if (!moved) {
                    showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                    turnLabel.setText("Cannot move piece there");
                }
            }
        });

        triangle.setOnMousePressed(event -> {
            if (pendingContainsCell(cell.row, cell.col)) {
                activeDragPieceId = pendingPieceId;
                selectedPieceId = pendingPieceId;
                clearPendingPlacement();
                clearGhostPreview();
                turnLabel.setText("Dragging " + activeDragPieceId + " (R rot, M mir)");
                updateDragLayer(event.getSceneX(), event.getSceneY());
            }
        });
    }

    // Drag & hover

    /**
     * Returns {@code true} if the pending placement covers the given board cell.
     *
     * @author juliappl
     */
    private boolean pendingContainsCell(int row, int col) {
        if (!hasPendingPlacement())
            return false;
        TrigonPieceShape piece = pieces.get(pendingPieceId);
        if (piece == null)
            return false;
        TrigonPieceShape state = piece.resolve(
                rotations[localPlayerIndex].getOrDefault(pendingPieceId, 0),
                mirrors[localPlayerIndex].getOrDefault(pendingPieceId, false));
        for (Point p : state.points) {
            if (pendingAnchorRow + p.getX() == row && pendingAnchorCol + p.getY() == col)
                return true;
        }
        return false;
    }

    /**
     * Redraws the drag-layer preview at the given scene coordinates.
     *
     * @author juliappl
     */
    private void updateDragLayer(double sceneX, double sceneY) {
        if (activeDragPieceId == null || dragLayer == null)
            return;
        dragLayer.getChildren().clear();
        TrigonPieceShape piece = pieces.get(activeDragPieceId);
        if (piece != null) {
            Pane preview = createPiecePreview(piece,
                    rotations[localPlayerIndex].getOrDefault(activeDragPieceId, 0),
                    PLAYER_COLORS()[localPlayerIndex],
                    mirrors[localPlayerIndex].getOrDefault(activeDragPieceId, false));
            Point2D local = dragLayer.sceneToLocal(sceneX, sceneY);
            if (local != null) {
                preview.setTranslateX(local.getX() - preview.getPrefWidth() / 2);
                preview.setTranslateY(local.getY() - preview.getPrefHeight() / 2);
            }
            dragLayer.getChildren().add(preview);
        }
    }

    // Board scaling

    /**
     * Recalculates the optimal cell size to fill the available board host area,
     * then rebuilds the board if the size changed.
     *
     * @author juliappl
     */
    private void updateBoardScale() {
        if (boardHost.getWidth() <= 0 || boardHost.getHeight() <= 0)
            return;
        double hostWidth = boardHost.getWidth();
        double hostHeight = boardHost.getHeight();
        Insets insets = boardHost.getInsets();
        if (insets != null) {
            hostWidth -= insets.getLeft() + insets.getRight();
            hostHeight -= insets.getTop() + insets.getBottom();
        }
        double availW = hostWidth - (getBoardInsetLeft(boardGrid) + getBoardInsetRight(boardGrid));
        double availH = hostHeight - (getBoardInsetTop(boardGrid) + getBoardInsetBottom(boardGrid));
        int targetCell = Math.max(MIN_CELL_SIZE, Math.min(MAX_CELL_SIZE,
                (int) Math.floor(Math.min(availW / boardUnitWidthFactor(), availH / boardUnitHeightFactor()))));
        if (targetCell == currentCellSize)
            return;
        currentCellSize = targetCell;
        rebuildBoardCells();
        updateBoardLayersSize();
        renderPlacedPieces();
        if (activeDragPieceId != null && hoverCell != null) {
            showGhostPreview(activeDragPieceId, hoverCell.row, hoverCell.col,
                    canPlace(activeDragPieceId, hoverCell.row, hoverCell.col));
        }
    }

    /**
     * Returns the number of half-cell-widths that span the full board horizontally,
     * used to compute the largest cell size that fits within available width.
     *
     * @author juliappl
     */
    private double boardUnitWidthFactor() {
        return (BOARD_COLS + 1) / 2.0;
    }

    /**
     * Returns the number of triangle-height units that span the full board
     * vertically, used to compute the largest cell size that fits within available
     * height.
     *
     * @author juliappl
     */
    private double boardUnitHeightFactor() {
        return BOARD_ROWS * TRI_HEIGHT_FACTOR;
    }

    /**
     * Synchronises the preferred/min/max sizes of all board layers and the
     * background hex.
     *
     * @author juliappl
     */
    private void updateBoardLayersSize() {
        double w = boardPixelWidth();
        double h = boardPixelHeight();
        for (Pane layer : new Pane[] { boardGrid, placedPiecesLayer, ghostLayer, boardBase }) {
            if (layer == null)
                continue;
            layer.setMinSize(0, 0);
            layer.setPrefSize(w, h);
            layer.setMaxSize(w, h);
        }
        updateBoardHex(w, h);
    }

    /**
     * Returns the total pixel width of the board at the current cell size.
     *
     * @author juliappl
     */
    private double boardPixelWidth() {
        return getBoardInsetLeft(boardGrid) + getBoardInsetRight(boardGrid)
                + (currentCellSize * (BOARD_COLS + 1) / 2.0);
    }

    /**
     * Returns the total pixel height of the board at the current cell size.
     *
     * @author juliappl
     */
    private double boardPixelHeight() {
        return getBoardInsetTop(boardGrid) + getBoardInsetBottom(boardGrid)
                + (currentCellSize * TRI_HEIGHT_FACTOR * BOARD_ROWS);
    }


    /**
     * Initialises the piece palette for all four players: registers all pieces,
     * creates palette cards, and displays the current player's pieces.
     *
     * @author juliappl
     */
    private void initPiecePalette() {
        for (int i = 0; i < 4; i++) {
            rotations[i] = new HashMap<>();
            mirrors[i] = new HashMap<>();
            paletteNodes[i] = new HashMap<>();
        }
        registerPieces();
        for (int p = 0; p < 4; p++) {
            for (TrigonPieceShape piece : pieces.values()) {
                StackPane card = buildPalettePieceCard(piece, p);
                paletteNodes[p].put(piece.id, card);
                rotations[p].put(piece.id, 0);
                mirrors[p].put(piece.id, false);
            }
        }
        refreshPaletteForLocalPlayer();
        if (piecePalette != null && piecePaletteScrollPane != null) {
            piecePalette.prefWrapLengthProperty().bind(piecePaletteScrollPane.widthProperty().subtract(24));
        }
    }

    /**
     * Redraws the palette card preview for one piece to reflect its current
     * rotation/mirror.
     *
     * @author juliappl
     */
    private void refreshPaletteCard(String pieceId) {
        StackPane card = paletteNodes[localPlayerIndex].get(pieceId);
        TrigonPieceShape piece = pieces.get(pieceId);
        if (card == null || piece == null)
            return;
        int rot = rotations[localPlayerIndex].getOrDefault(pieceId, 0);
        boolean mir = mirrors[localPlayerIndex].getOrDefault(pieceId, false);
        card.getChildren().set(0, createPiecePreview(piece, rot, PLAYER_COLORS()[localPlayerIndex], mir));
    }

    /**
     * Replaces the palette contents with the local player's remaining pieces,
     * sorted by piece ID.
     *
     * @author juliappl
     */
    private void refreshPaletteForLocalPlayer() {
        piecePalette.getChildren().clear();
        List<String> ids = new ArrayList<>(paletteNodes[localPlayerIndex].keySet());
        ids.sort((a, b) -> {
            try {
                return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
            } catch (NumberFormatException e) {
                return a.compareTo(b);
            }
        });
        for (String id : ids) {
            piecePalette.getChildren().add(paletteNodes[localPlayerIndex].get(id));
        }
    }

    /**
     * Creates a styled palette card for a piece, including a preview image
     * and a drag handler that starts the drag interaction.
     *
     * @author juliappl
     */
    private StackPane buildPalettePieceCard(TrigonPieceShape piece, int playerIndex) {
        StackPane card = new StackPane();
        card.getStyleClass().add("game-piece-card");
        card.setPadding(new Insets(10));
        card.setUserData(piece.id);
        card.getChildren().add(createPiecePreview(piece, 0, PLAYER_COLORS()[playerIndex], false));

        card.setOnMousePressed(event -> {
            if (currentPlayerIndex != localPlayerIndex) {
                turnLabel.setText("Wait for your turn");
                event.consume();
                return;
            }
            if (!paletteNodes[localPlayerIndex].containsKey(piece.id)) {
                event.consume();
                return;
            }
            selectedPieceId = piece.id;
            activeDragPieceId = piece.id;
            updateDragLayer(event.getSceneX(), event.getSceneY());
            turnLabel.setText("Dragging " + piece.id + " (R rot, M mir)");
            event.consume();
        });

        Border normal = new Border(new BorderStroke(Color.web("#ffffff", 0.25),
                BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)));
        Border hovered = new Border(new BorderStroke(Color.web("#ffffff", 0.60),
                BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)));
        card.setBorder(normal);
        card.setOnMouseEntered(e -> card.setBorder(hovered));
        card.setOnMouseExited(e -> card.setBorder(normal));
        return card;
    }

    /**
     * Renders a piece shape into a {@link Pane} scaled to
     * {@link #PALETTE_CELL_SIZE}.
     * Applies rotation and mirror before drawing.
     *
     * @author juliappl
     */
    private Pane createPiecePreview(TrigonPieceShape piece, int rotationStep, Color color, boolean mirror) {
        TrigonPieceShape state = piece.resolve(rotationStep, mirror);
        Pane pane = new Pane();
        int maxRow = 0, maxCol = 0;
        for (Point p : state.points) {
            maxRow = Math.max(maxRow, p.getX());
            maxCol = Math.max(maxCol, p.getY());
        }
        double half = PALETTE_CELL_SIZE / 2.0;
        double height = PALETTE_CELL_SIZE * TRI_HEIGHT_FACTOR;
        pane.setPrefWidth((maxCol * half) + PALETTE_CELL_SIZE);
        pane.setPrefHeight((maxRow + 1) * height);

        for (Point p : state.points) {
            boolean tipUp = tipUpAt(state.tipUpAtOrigin, p.getX(), p.getY());
            Polygon tri = createTriangle(p.getX(), p.getY(), PALETTE_CELL_SIZE, tipUp);
            tri.setFill(color);
            tri.setStroke(color.deriveColor(0, 1, 0.50, 1.0));
            tri.setStrokeWidth(1.0);
            tri.setStrokeLineJoin(StrokeLineJoin.ROUND);
            tri.setStrokeLineCap(StrokeLineCap.ROUND);
            tri.getStyleClass().add("game-piece-block");
            pane.getChildren().add(tri);
        }
        return pane;
    }


    /**
     * Returns {@code true} if the current orientation of {@code pieceId} can be
     * placed with its top-left corner at (anchorRow, anchorCol) without overlapping
     * occupied or out-of-bounds cells.
     *
     * @author juliappl
     */
    private boolean canPlace(String pieceId, int anchorRow, int anchorCol) {
        if (pieceId == null || anchorRow < 0 || anchorCol < 0)
            return false;
        TrigonPieceShape piece = pieces.get(pieceId);
        if (piece == null)
            return false;
        if (!paletteNodes[currentPlayerIndex].containsKey(pieceId) && !pieceId.equals(pendingPieceId))
            return false;

        TrigonPieceShape state = piece.resolve(
                rotations[localPlayerIndex].getOrDefault(pieceId, 0),
                mirrors[localPlayerIndex].getOrDefault(pieceId, false));

        if (state.tipUpAtOrigin != ((anchorRow + anchorCol) % 2 == 0))
            return false;

        for (Point p : state.points) {
            int r = anchorRow + p.getX();
            int c = anchorCol + p.getY();
            if (!isInsideBoard(r, c) || occupied[r][c])
                return false;
        }

        if (!isPieceConnected(state, anchorRow, anchorCol))
            return false;
        return true;
    }

    /**
     * Returns {@code true} if all triangles in {@code state} placed at
     * (anchorRow, anchorCol) form a single connected component.
     *
     * @author sestreit
     */
    private boolean isPieceConnected(TrigonPieceShape state, int anchorRow, int anchorCol) {
        int n = state.points.size();
        if (n <= 1) return true;
        int[][] cells = new int[n][2];
        for (int i = 0; i < n; i++) {
            cells[i][0] = anchorRow + state.points.get(i).getX();
            cells[i][1] = anchorCol + state.points.get(i).getY();
        }
        boolean[] visited = new boolean[n];
        java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<>();
        q.add(0);
        visited[0] = true;
        int count = 1;
        while (!q.isEmpty()) {
            int i = q.poll();
            int ri = cells[i][0], ci = cells[i][1];
            boolean tipUp = ((ri + ci) % 2 == 0);
            int[][] dirs = tipUp
                    ? new int[][] { { 0, -1 }, { 0, 1 }, { 1, 0 } }
                    : new int[][] { { 0, -1 }, { 0, 1 }, { -1, 0 } };
            for (int j = 0; j < n; j++) {
                if (visited[j]) continue;
                int rj = cells[j][0], cj = cells[j][1];
                for (int[] d : dirs) {
                    if (rj == ri + d[0] && cj == ci + d[1]) {
                        visited[j] = true;
                        count++;
                        q.add(j);
                        break;
                    }
                }
            }
        }
        return count == n;
    }

    /**
     * Confirms a placement locally: marks cells occupied, updates scores, removes
     * the piece from the palette, and advances the turn.
     * Returns {@code false} if the placement is invalid.
     *
     * @author juliappl
     */
    private boolean placePiece(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol))
            return false;
        if (!paletteNodes[currentPlayerIndex].containsKey(pieceId))
            return false;
        TrigonPieceShape piece = pieces.get(pieceId);
        if (piece == null)
            return false;

        int rotation = rotations[localPlayerIndex].getOrDefault(pieceId, 0);
        boolean mirror = mirrors[localPlayerIndex].getOrDefault(pieceId, false);
        PlacedPiece placement = new PlacedPiece(pieceId, anchorRow, anchorCol, rotation, currentPlayerIndex, mirror,
                piece.size());
        placedPieces.add(placement);
        applyPlacementToOccupied(placement);
        scores[currentPlayerIndex] += placement.points;
        renderPlacedPieces();

        StackPane usedCard = paletteNodes[currentPlayerIndex].remove(pieceId);
        if (usedCard != null)
            piecePalette.getChildren().remove(usedCard);
        if (pieceId.equals(selectedPieceId))
            selectedPieceId = null;
        rotations[localPlayerIndex].remove(pieceId);
        mirrors[localPlayerIndex].remove(pieceId);
        updateLeaderboard();
        advanceTurn();
        return true;
    }

    /**
     * Stages a piece for placement at the given anchor cell and shows a ghost
     * preview.
     * The move is not committed until {@link #onConfirmButtonClicked()} is called.
     * Returns {@code false} if the position is invalid.
     *
     * @author juliappl
     */
    private boolean stagePendingPlacement(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol))
            return false;
        pendingPieceId = pieceId;
        pendingAnchorRow = anchorRow;
        pendingAnchorCol = anchorCol;
        selectedPieceId = pieceId;
        showGhostPreview(pieceId, anchorRow, anchorCol, true);
        turnLabel.setText("Placement ready - press Confirm");
        return true;
    }

    /**
     * Handles the Confirm button: sends the staged move to the server (if online)
     * or applies it locally.
     *
     * @author juliappl
     */
    @Override
    @FXML
    protected void onConfirmButtonClicked() {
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
            String prevPendingId = pendingPieceId;
            GameStateResponse response = authService.sendMove(
                    gameId,
                    pendingPieceId,
                    pendingAnchorRow,
                    pendingAnchorCol,
                    rotations[localPlayerIndex].getOrDefault(pendingPieceId, 0),
                    mirrors[localPlayerIndex].getOrDefault(pendingPieceId, false),
                    buildPendingMoveCells()
            );
            clearPendingPlacement();
            clearGhostPreview();
            if (response.isMoveAccepted()) {
                StackPane usedCard = paletteNodes[currentPlayerIndex].remove(prevPendingId);
                if (usedCard != null) {
                    piecePalette.getChildren().remove(usedCard);
                }
                renderGameState(response);
                turnLabel.setText("Move sent");
            } else {
                renderGameState(response);
                turnLabel.setText(response.getMessage());
                de.blokus.gui.Toast.showError(rootPane, "Invalid move - " + response.getMessage());
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not send move", e);
            turnLabel.setText("Could not send move");
        }
    }

    // Input handling

    /**
     * Tracks the drag position and updates the ghost preview while the mouse is
     * held.
     *
     * @author juliappl
     */
    @Override
    protected void handleMouseDragged(javafx.scene.input.MouseEvent event) {
        if (activeDragPieceId != null) {
            lastDragSceneX = event.getSceneX();
            lastDragSceneY = event.getSceneY();
            updateDragLayer(lastDragSceneX, lastDragSceneY);
            updateHoverPosition(lastDragSceneX, lastDragSceneY);
        }
    }

    /**
     * Updates the highlighted board cell under the current drag position.
     *
     * @author juliappl
     */
    private void updateHoverPosition(double sceneX, double sceneY) {
        if (boardGrid == null || activeDragPieceId == null)
            return;
        Point2D local = boardGrid.sceneToLocal(sceneX, sceneY);
        if (local == null)
            return;
        TriangleCell cell = findCellAt(local);
        if (cell != null) {
            if (hoverCell == null || hoverCell.row != cell.row || hoverCell.col != cell.col) {
                hoverCell = cell;
                showGhostPreview(activeDragPieceId, cell.row, cell.col,
                        canPlace(activeDragPieceId, cell.row, cell.col));
            }
        } else {
            clearHover();
        }
    }

    /**
     * Returns the {@link TriangleCell} whose polygon contains the given point,
     * or {@code null} if none.
     *
     * @author juliappl
     */
    private TriangleCell findCellAt(Point2D point) {
        for (TriangleCell cell : boardCells) {
            if (cell.shape.contains(point))
                return cell;
        }
        return null;
    }

    /**
     * Clears the hover cell and resets the ghost preview to the pending placement
     * (if any) when the cursor leaves the board.
     *
     * @author juliappl
     */
    private void clearHover() {
        if (hoverCell != null) {
            hoverCell = null;
            if (!hasPendingPlacement()) {
                clearGhostPreview();
            } else if (activeDragPieceId == null) {
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
            } else {
                clearGhostPreview();
            }
        }
    }

    /**
     * Handles mouse release: tries to stage the piece at the hover cell,
     * plays an invalid-move animation on failure.
     *
     * @author juliappl
     */
    @Override
    protected void handleMouseReleased(javafx.scene.input.MouseEvent event) {
        if (activeDragPieceId != null) {
            if (hoverCell != null) {
                boolean success = stagePendingPlacement(activeDragPieceId, hoverCell.row, hoverCell.col);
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
            hoverCell = null;
            dragLayer.getChildren().clear();
            if (hasPendingPlacement()) {
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
            } else {
                clearGhostPreview();
                updateTurnLabel();
            }
        }
    }

    // Rotate / Mirror

    /**
     * Toggles the mirror state of the active or pending piece.
     * Rolls back if the mirrored orientation doesn't fit at the current position.
     *
     * @author juliappl
     */
    @Override
    protected void mirrorActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null)
            return;

        boolean prevMirror = mirrors[localPlayerIndex].getOrDefault(pieceId, false);
        mirrors[localPlayerIndex].put(pieceId, !prevMirror);
        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            int[] anchor = findNearestValidAnchor(
                    pendingPieceId,
                    pendingAnchorRow,
                    pendingAnchorCol
            );

            if (anchor == null) {
                mirrors[localPlayerIndex].put(pieceId, prevMirror);
                showToast("Can't mirror here - try a different position");
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                return;
            }

            pendingAnchorRow = anchor[0];
            pendingAnchorCol = anchor[1];
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (pieceId.equals(activeDragPieceId)) {
            if (hoverCell != null) {
                showGhostPreview(pieceId, hoverCell.row, hoverCell.col,
                        canPlace(pieceId, hoverCell.row, hoverCell.col));
            }
        }
        refreshPaletteCard(pieceId);
        if (activeDragPieceId != null && lastDragSceneX >= 0) {
            updateDragLayer(lastDragSceneX, lastDragSceneY);
        }
    }

    /**
     * Advances the rotation of the active or pending piece by one step (60° CCW).
     * Rolls back if the new orientation doesn't fit at the current position.
     *
     * @author juliappl
     */
    @Override
    protected void rotateActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null)
            return;

        int prevRotation = rotations[localPlayerIndex].getOrDefault(pieceId, 0);
        int nextRotation = Math.floorMod(prevRotation + 1, ROTATION_STEPS);
        rotations[localPlayerIndex].put(pieceId, nextRotation);

        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            int[] anchor = findNearestValidAnchor(
                    pendingPieceId,
                    pendingAnchorRow,
                    pendingAnchorCol
            );

            if (anchor == null) {
                rotations[localPlayerIndex].put(pieceId, prevRotation);
                showToast("Can't rotate here - try a different position");
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                return;
            }
            pendingAnchorRow = anchor[0];
            pendingAnchorCol = anchor[1];
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (pieceId.equals(activeDragPieceId)) {
            if (hoverCell != null) {
                showGhostPreview(pieceId, hoverCell.row, hoverCell.col,
                        canPlace(pieceId, hoverCell.row, hoverCell.col));
            }
        }
        refreshPaletteCard(pieceId);
        if (activeDragPieceId != null && lastDragSceneX >= 0) {
            updateDragLayer(lastDragSceneX, lastDragSceneY);
        }
    }


    /**
     * Searches a small neighbourhood around (row, col) for the nearest cell
     * where {@code pieceId} can be placed, returning {@code null} if none found.
     *
     * @author juliappl
     */
    private int[] findNearestValidAnchor(String pieceId, int row, int col) {
        int[][] candidates = {
                {0, 0},
                {0, -1}, {0, 1},
                {-1, 0}, {1, 0},
                {-1, -1}, {-1, 1},
                {1, -1}, {1, 1},
                {0, -2}, {0, 2},
                {-2, 0}, {2, 0}
        };

        for (int[] d : candidates) {
            int nr = row + d[0];
            int nc = col + d[1];
            if (canPlace(pieceId, nr, nc)) {
                return new int[] { nr, nc };
            }
        }

        return null;
    }


    /**
     * Draws a translucent ghost of the active piece at (anchorRow, anchorCol).
     * Uses green tint when the placement is valid, red when invalid.
     *
     * @author juliappl
     */
    private void showGhostPreview(String pieceId, int anchorRow, int anchorCol, boolean valid) {
        ghostLayer.getChildren().clear();
        TrigonPieceShape piece = pieces.get(pieceId);
        if (piece == null)
            return;
        TrigonPieceShape state = piece.resolve(
                rotations[localPlayerIndex].getOrDefault(pieceId, 0),
                mirrors[localPlayerIndex].getOrDefault(pieceId, false));

        for (Point p : state.points) {
            if (!isInsideBoard(anchorRow + p.getX(), anchorCol + p.getY()))
                return;
        }

        Color pieceColor = PLAYER_COLORS()[localPlayerIndex];
        Color invalidColor = Color.web("#e74c3c");
        for (Point p : state.points) {
            int r = anchorRow + p.getX();
            int c = anchorCol + p.getY();
            if (!isInsideBoard(r, c))
                continue;
            boolean tipUp = tipUpAt(true, r, c);
            Polygon ghost = createTriangle(r, c, currentCellSize, tipUp);
            ghost.setStrokeLineJoin(StrokeLineJoin.ROUND);
            ghost.setStrokeLineCap(StrokeLineCap.ROUND);
            if (valid) {
                ghost.setFill(pieceColor.deriveColor(0, 1, 1, 0.50));
                ghost.setStroke(pieceColor.deriveColor(0, 1, 1.3, 1.0));
                ghost.setStrokeWidth(1.8);
                ghost.setEffect(new DropShadow(BlurType.GAUSSIAN,
                        pieceColor.deriveColor(0, 1, 1.2, 0.70), 7, 0.30, 0, 0));
            } else {
                ghost.setFill(invalidColor.deriveColor(0, 1, 1, 0.38));
                ghost.setStroke(invalidColor.deriveColor(0, 1, 1.1, 0.90));
                ghost.setStrokeWidth(1.5);
            }
            ghost.getStyleClass().add("game-piece-block");
            ghostLayer.getChildren().add(ghost);
        }
    }

    /**
     * Removes all ghost triangles from the ghost layer.
     *
     * @author juliappl
     */
    private void clearGhostPreview() {
        if (ghostLayer != null)
            ghostLayer.getChildren().clear();
    }

    // Rendering

    /**
     * Redraws all confirmed pieces on the placed-pieces layer using current cell
     * size.
     *
     * @author juliappl
     */
    private void renderPlacedPieces() {
        placedPiecesLayer.getChildren().clear();

        if (!placedPieces.isEmpty()) {
            for (PlacedPiece pp : placedPieces) {
                TrigonPieceShape piece = pieces.get(pp.pieceId);
                if (piece == null)
                    continue;
                TrigonPieceShape state = piece.resolve(pp.rotation, pp.mirrored);
                Color pColor = PLAYER_COLORS()[pp.playerIndex];
                for (Point p : state.points) {
                    int r = pp.anchorRow + p.getX();
                    int c = pp.anchorCol + p.getY();
                    if (!isInsideBoard(r, c))
                        continue;
                    boolean tipUp = tipUpAt(true, r, c);
                    Polygon block = createTriangle(r, c, currentCellSize, tipUp);
                    block.getStyleClass().add("trigon-piece-block");
                    block.setFill(pColor);
                    block.setStroke(pColor.deriveColor(0, 1, 0.45, 1.0));
                    block.setStrokeWidth(1.2);
                    block.setStrokeLineJoin(StrokeLineJoin.ROUND);
                    block.setStrokeLineCap(StrokeLineCap.ROUND);
                    placedPiecesLayer.getChildren().add(block);
                }
            }
        } else if (serverCells != null) {
            for (PlacedCell cell : serverCells) {
                int r = cell.getRow(), c = cell.getCol(), pi = cell.getPlayerIndex();
                if (!isInsideBoard(r, c))
                    continue;
                boolean tipUp = tipUpAt(true, r, c);
                Polygon block = createTriangle(r, c, currentCellSize, tipUp);
                block.getStyleClass().add("trigon-piece-block");
                Color pColor = PLAYER_COLORS()[Math.min(pi, 3)];
                block.setFill(pColor);
                block.setStroke(pColor.deriveColor(0, 1, 0.45, 1.0));
                block.setStrokeWidth(1.2);
                block.setStrokeLineJoin(StrokeLineJoin.ROUND);
                block.setStrokeLineCap(StrokeLineCap.ROUND);
                placedPiecesLayer.getChildren().add(block);
            }
        }
    }

    /**
     * Marks all cells of a placed piece as occupied.
     *
     * @author juliappl
     */
    private void applyPlacementToOccupied(PlacedPiece pp) {
        TrigonPieceShape piece = pieces.get(pp.pieceId);
        if (piece == null)
            return;
        TrigonPieceShape state = piece.resolve(pp.rotation, pp.mirrored);
        for (Point p : state.points) {
            int r = pp.anchorRow + p.getX();
            int c = pp.anchorCol + p.getY();
            if (isInsideBoard(r, c))
                occupied[r][c] = true;
        }
    }

    /**
     * Advances {@link #currentPlayerIndex} to the next active player slot,
     * then refreshes the palette and turn indicator.
     *
     * @author juliappl
     */
    private void advanceTurn() {
        int next = currentPlayerIndex;
        int guard = 0;
        do {
            next = (next + 1) % PLAYER_COLORS().length;
            if (++guard > PLAYER_COLORS().length) {
                next = currentPlayerIndex;
                break;
            }
        } while (!activeSlots[next]);
        currentPlayerIndex = next;
        refreshPaletteForLocalPlayer();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
    }


    /**
     * Initialises the leaderboard UI: sets player names, adds colour dots, and
     * hides rows for inactive slots.
     *
     * @author juliappl
     */
    private void initLeaderboard() {
        String[] names = SessionStore.getPlayerNames();
        boolean[] active = SessionStore.getActiveSlots();
        if (names != null)
            playerNames = names;
        if (active != null)
            activeSlots = active;

        Label[] nameLabels = { youNameLabel, bot1NameLabel, bot2NameLabel, bot3NameLabel };
        HBox[] scoreRows = { youScoreRow, bot1ScoreRow, bot2ScoreRow, bot3ScoreRow };
        String[] defaults = { "You", "Bot 1", "Bot 2", "Bot 3" };
        for (int i = 0; i < 4; i++) {
            if (nameLabels[i] != null) {
                nameLabels[i].setText(playerNames[i] != null ? playerNames[i] : defaults[i]);
                if (scoreRows[i] != null) {
                    scoreRows[i].getChildren().add(0, createColorDot(i));
                    HBox.setMargin(scoreRows[i].getChildren().get(0), new Insets(0, 10, 0, 0));
                }
            }
        }

        updateLeaderboard();

        for (int i = 0; i < scoreRows.length; i++)
            if (scoreRows[i] != null) {
                scoreRows[i].setManaged(activeSlots[i]);
                scoreRows[i].setVisible(activeSlots[i]);
            }
    }

    /**
     * Handles the chat send button: publishes the input field text as an
     * in-game chat message.
     *
     * @author juliappl
     */
    @FXML
    private void onChatSendClicked() {
        sendChatMessage("chat-message-game");
    }


    /**
     * Returns {@code true} if (row, col) is within the board array bounds and
     * is a valid Trigon cell.
     *
     * @author juliappl
     */
    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < BOARD_ROWS && col >= 0 && col < BOARD_COLS && validCell[row][col];
    }

    /**
     * Builds a triangle {@link Polygon} at the given grid position using pixel
     * coordinates derived from (col * cellSize/2, row * cellHeight).
     * Tip-up triangles point upward; tip-down triangles point downward.
     *
     * @author juliappl
     */
    private Polygon createTriangle(int row, int col, int cellSize, boolean tipUp) {
        double half = cellSize / 2.0;
        double height = cellSize * TRI_HEIGHT_FACTOR;
        double x = col * half;
        double y = row * height;
        if (tipUp) {
            return new Polygon(x, y + height, x + half, y, x + cellSize, y + height);
        }
        return new Polygon(x, y, x + cellSize, y, x + half, y + height);
    }

    /**
     * Returns {@code true} if the cell at (row, col) is tip-up given the
     * orientation
     * flag of the piece or board.
     * A cell is tip-up when {@code (row+col) % 2 == 0} and {@code tipUpAtOrigin} is
     * true.
     *
     * @author juliappl
     */
    private boolean tipUpAt(boolean tipUpAtOrigin, int row, int col) {
        return ((row + col) % 2 == 0) == tipUpAtOrigin;
    }

    /**
     * Creates a smaller triangular start-point marker centred inside the given
     * cell.
     *
     * @author juliappl
     */
    private Polygon createStartMarker(int row, int col, int cellSize, boolean tipUp) {
        double markerSize = cellSize * 0.58;
        double markerHalf = markerSize / 2.0;
        double markerHeight = markerSize * TRI_HEIGHT_FACTOR;
        double baseHalf = cellSize / 2.0;
        double baseHeight = cellSize * TRI_HEIGHT_FACTOR;
        double x = (col * baseHalf) + ((cellSize - markerSize) / 2.0);
        double y = (row * baseHeight) + ((baseHeight - markerHeight) / 2.0);
        if (tipUp) {
            return new Polygon(x, y + markerHeight, x + markerHalf, y, x + markerSize, y + markerHeight);
        }
        return new Polygon(x, y, x + markerSize, y, x + markerHalf, y + markerHeight);
    }

    /**
     * Redraws or updates the decorative hexagonal background polygon and the
     * hex-shaped
     * clip regions for the board, ghost, and placed-pieces layers.
     * The clip is computed from the actual cell geometry (FIELDS_IN_ROWS) so that
     * edge cells are never clipped and remain fully interactive.
     *
     * @author juliappl
     */
    private void updateBoardHex(double boardWidth, double boardHeight) {
        if (boardBase == null || boardWidth <= 0 || boardHeight <= 0)
            return;
        double inset = boardWidth / 4.0;
        double midY = boardHeight / 2.0;

        if (boardHex == null) {
            boardHex = new Polygon();
            boardHex.getStyleClass().add("trigon-board-hex");
            boardHex.setMouseTransparent(true);
            boardBase.getChildren().setAll(boardHex);
        }
        setHexPoints(boardHex, boardWidth, boardHeight, inset, midY);

        Double[] cellClipPoints = buildCellBoundaryClip();

        boardGridClip = ensureClip(boardGridClip);
        ghostClip = ensureClip(ghostClip);
        placedClip = ensureClip(placedClip);
        boardGridClip.getPoints().setAll(cellClipPoints);
        ghostClip.getPoints().setAll(cellClipPoints);
        placedClip.getPoints().setAll(cellClipPoints);
        boardGrid.setClip(boardGridClip);
        ghostLayer.setClip(ghostClip);
        placedPiecesLayer.setClip(placedClip);
    }

    /**
     * Builds a clip polygon that traces the outer boundary of all valid cells
     * using the current cell size. A small padding is added so that the outermost
     * triangles are never partially clipped.
     *
     * @author juliappl
     */
    private Double[] buildCellBoundaryClip() {
        double half = currentCellSize / 2.0;
        double h = currentCellSize * TRI_HEIGHT_FACTOR;
        double pad = 2.0;

        List<Double> pts = new ArrayList<>();

        for (int row = 0; row < BOARD_ROWS; row++) {
            int rowWidth = FIELDS_IN_ROWS[row];
            int offset = (BOARD_COLS - rowWidth) / 2;
            double x = offset * half - pad;
            double y = row * h - pad;
            pts.add(x);
            pts.add(y);
        }
        {
            int lastRow = BOARD_ROWS - 1;
            int rowWidth = FIELDS_IN_ROWS[lastRow];
            int offset = (BOARD_COLS - rowWidth) / 2;
            double x = offset * half - pad;
            double y = (lastRow + 1) * h + pad;
            pts.add(x);
            pts.add(y);
        }

        for (int row = BOARD_ROWS - 1; row >= 0; row--) {
            int rowWidth = FIELDS_IN_ROWS[row];
            int offset = (BOARD_COLS - rowWidth) / 2;
            double x = (offset + rowWidth) * half + currentCellSize / 2.0 + pad;
            double y = (row + 1) * h + pad;
            pts.add(x);
            pts.add(y);
        }
        {
            int rowWidth = FIELDS_IN_ROWS[0];
            int offset = (BOARD_COLS - rowWidth) / 2;
            double x = (offset + rowWidth) * half + currentCellSize / 2.0 + pad;
            double y = -pad;
            pts.add(x);
            pts.add(y);
        }

        return pts.toArray(new Double[0]);
    }

    /**
     * Returns the given clip polygon, or creates a new smooth one if {@code null}.
     *
     * @author juliappl
     */
    private Polygon ensureClip(Polygon clip) {
        if (clip != null)
            return clip;
        Polygon p = new Polygon();
        p.setSmooth(true);
        return p;
    }

    /**
     * Sets the six vertices of a regular hexagon on the given polygon.
     *
     * @author juliappl
     */
    private void setHexPoints(Polygon polygon, double width, double height, double inset, double midY) {
        polygon.getPoints().setAll(
                inset, 0.0,
                width - inset, 0.0,
                width, midY,
                width - inset, height,
                inset, height,
                0.0, midY);
    }

    /**
     * Resets all drag-related state fields and clears the drag and ghost layers.
     *
     * @author juliappl
     */
    @Override
    protected void clearDragState() {
        activeDragPieceId = null;
        selectedPieceId = null;
        hoverCell = null;
        pendingPieceId = null;
        pendingAnchorRow = -1;
        pendingAnchorCol = -1;
        lastDragSceneX = -1;
        lastDragSceneY = -1;
        if (dragLayer != null)
            dragLayer.getChildren().clear();
        clearGhostPreview();
    }

    // Server state sync

    /**
     * Applies a full game state received from the server: resets occupied cells,
     * redraws all placed pieces, and updates scores and the current player.
     *
     * @author juliappl
     */
    private void renderGameState(GameStateResponse response) {
        if (response == null || response.getOccupiedCells() == null)
            return;

        List<String> serverPlayers = response.getPlayers();
        if (serverPlayers != null && !serverPlayers.isEmpty()) {
            for (int i = 0; i < 4; i++) {
                if (i < serverPlayers.size()) {
                    playerNames[i] = serverPlayers.get(i);
                    activeSlots[i] = playerNames[i] != null && !playerNames[i].isBlank();
                }
            }
            SessionStore.setPlayerNames(playerNames);
            SessionStore.setActiveSlots(activeSlots);
        }

        for (int row = 0; row < BOARD_ROWS; row++)
            for (int col = 0; col < BOARD_COLS; col++)
                occupied[row][col] = false;

        placedPieces.clear();
        serverCells = new ArrayList<>(response.getOccupiedCells());
        for (int i = 0; i < scores.length; i++)
            scores[i] = 0;

        for (PlacedCell cell : serverCells) {
            int r = cell.getRow(), c = cell.getCol(), pi = cell.getPlayerIndex();
            if (!isInsideBoard(r, c))
                continue;
            occupied[r][c] = true;
            if (pi >= 0 && pi < 4)
                scores[pi]++;
        }

        renderPlacedPieces();

        clearDragState();
        int newIdx = response.getCurrentPlayerIndex();
        currentPlayerIndex = (newIdx >= 0 && newIdx < 4) ? newIdx : 0;
        syncPalettesFromServer(response.getRemainingPieceIds());
        updateLeaderboard();
        updateTurnLabelFromGameState(response);
        updateScoreboardTurnHighlight();
        updateTimerLabel(response.getRemainingTurnSeconds());
        refreshPaletteForLocalPlayer();

        if (response.isGameOver()) {
            triggerGameEndTransition();
        }
    }

    /**
     * Removes palette cards for pieces the server no longer considers remaining.
     * Covers timeout/random-move flows where the local player did not actively place.
     *
     * @author lohuber
     */
    private void syncPalettesFromServer(List<List<Integer>> remainingPieceIds) {
        if (remainingPieceIds == null || remainingPieceIds.isEmpty()) return;
        for (int p = 0; p < paletteNodes.length && p < remainingPieceIds.size(); p++) {
            if (paletteNodes[p] == null) continue;
            List<Integer> serverIds = remainingPieceIds.get(p);
            if (serverIds == null) continue;
            java.util.Set<String> remainingKeys = new java.util.HashSet<>();
            for (Integer id : serverIds) {
                if (id != null) remainingKeys.add(String.valueOf(id));
            }
            List<String> localIds = new ArrayList<>(paletteNodes[p].keySet());
            for (String localId : localIds) {
                if (!remainingKeys.contains(localId)) {
                    paletteNodes[p].remove(localId);
                    rotations[p].remove(localId);
                    mirrors[p].remove(localId);
                    if (localId.equals(selectedPieceId)) selectedPieceId = null;
                    if (localId.equals(activeDragPieceId)) activeDragPieceId = null;
                }
            }
        }
    }

    /**
     * Builds the list of {@link PlacedCell} objects for the pending move to send to
     * the server.
     *
     * @author juliappl
     */
    private List<PlacedCell> buildPendingMoveCells() {
        List<PlacedCell> cells = new ArrayList<>();
        if (!hasPendingPlacement())
            return cells;
        TrigonPieceShape piece = pieces.get(pendingPieceId);
        if (piece == null)
            return cells;
        TrigonPieceShape state = piece.resolve(
                rotations[localPlayerIndex].getOrDefault(pendingPieceId, 0),
                mirrors[localPlayerIndex].getOrDefault(pendingPieceId, false));
        for (Point p : state.points) {
            cells.add(new PlacedCell(pendingAnchorRow + p.getX(), pendingAnchorCol + p.getY(), currentPlayerIndex));
        }
        return cells;
    }

    /**
     * Immutable representation of a Trigon piece shape in local (row, col)
     * coordinates.
     *
     * <p>
     * Rotation and mirroring map the piece into an absolute triangular grid, apply
     * a 60° rotation or reflection across the vertical axis, and then normalize:
     * <ul>
     * <li>Absolute Coordinates: absC = col + (tipUpAtOrigin ? 0 : 1), absR =
     * row</li>
     * <li>Rotate 60° CCW: transforms depending on the parity of (absR + absC)</li>
     * <li>Mirror (vertical axis): absC' = -absC - 2, absR' = absR</li>
     * </ul>
     * tipUpAtOrigin is evaluated absolutely during normalization.
     * parity shift introduced by normalization.
     *
     * @author juliappl
     */
    private static final class TrigonPieceShape {

        /** Unique piece identifier (e.g. "101"). */
        final String id;
        /** Cell positions in local piece coordinates; (x=row, y=col). */
        final List<Point> points;
        /**
         * True when the cell at (0,0) in piece-local space is tip-up.
         * Used by {@link TrigonGameScreenController#tipUpAt} to orient every cell.
         */
        final boolean tipUpAtOrigin;

        TrigonPieceShape(String id, List<Point> points, boolean tipUpAtOrigin) {
            this.id = id;
            this.points = Collections.unmodifiableList(points);
            this.tipUpAtOrigin = tipUpAtOrigin;
        }

        /**
         * Returns the number of triangles in this piece.
         *
         * @author juliappl
         */
        int size() {
            return points.size();
        }

        
        /**
         * Returns a new {@link TrigonPieceShape} rotated 60° counter-clockwise.
         *
         * @author sestreit
         * @author sagarip
         */
        TrigonPieceShape rotate() {
            List<RotatedCell> rotatedCells = new ArrayList<>(points.size());

            for (Point p : points) {
                int row = p.getX();
                int col = p.getY() + (tipUpAtOrigin ? 0 : 1);

                boolean tipUp = ((row + col) & 1) == 0;
                int[][] vertices = triangleVertices(row, col, tipUp);

                for (int[] vertex : vertices) {
                    rotateVertexCounterClockwise(vertex);
                }

                rotatedCells.add(cellFromVertices(vertices));
            }

            return normalizeCells(id, rotatedCells);
    }


        /**
         * Returns a new {@link TrigonPieceShape} mirrored across the vertical axis.
         *
         * @author sestreit
         */
        TrigonPieceShape mirror() {
            final double H = Math.sqrt(3) / 2.0;
            List<Point> mirrored = new ArrayList<>(points.size());

            boolean newTipUp = tipUpAtOrigin;
            for (Point p : points) {
                int r = p.getX();
                int c = p.getY();
                boolean tipUpAbs = (((r + c) & 1) == 0) == tipUpAtOrigin;
                double x = c * 0.5;
                double y = r * H + (tipUpAbs ? H / 3.0 : 2.0 * H / 3.0);
                // Mirror across x = 0.
                double xm = -x;
                double ym = y;
                int[] rc = cartesianToCell(xm, ym, newTipUp);
                mirrored.add(new Point(rc[0], rc[1]));
            }
            return normalize(id, mirrored, newTipUp);
        }

        /**
         * Maps a Cartesian (x, y) position back to the nearest (row, col) cell
         * in the piece's local grid.
         *
         * @author sestreit
         */
        private static int[] cartesianToCell(double x, double y, boolean tipUpOrigin) {
            final double H = Math.sqrt(3) / 2.0;

            int bestRow = 0, bestCol = 0;
            double bestDist = Double.POSITIVE_INFINITY;
            int rGuess = (int) Math.round(y / H);
            int cGuess = (int) Math.round(x / 0.5);
            for (int dr = -2; dr <= 2; dr++) {
                for (int dc = -3; dc <= 3; dc++) {
                    int r = rGuess + dr;
                    int c = cGuess + dc;
                    boolean tipUpAbs = (((r + c) & 1) == 0) == tipUpOrigin;
                    double cx = c * 0.5;
                    double cy = r * H + (tipUpAbs ? H / 3.0 : 2.0 * H / 3.0);
                    double d = (cx - x) * (cx - x) + (cy - y) * (cy - y);
                    if (d < bestDist) {
                        bestDist = d;
                        bestRow = r;
                        bestCol = c;
                    }
                }
            }
            return new int[] { bestRow, bestCol };
        }

        /**
         * Returns the three integer lattice vertices of the triangle at (row, col).
         *
         * @author sagarip
         */
        private static int[][] triangleVertices(int row, int col, boolean tipUp) {
            if (tipUp) {
                return new int[][] {
                        { col, row + 1 },
                        { col + 1, row },
                        { col + 2, row + 1 }
                };
            }
            return new int[][] {
                    { col, row },
                    { col + 2, row },      
                    { col + 1, row + 1 }
                };
            }

        /**
         * Rotates a single lattice vertex 60° counter-clockwise in place.
         *
         * @author sagarip
         */
        private static void rotateVertexCounterClockwise(int[] vertex) {
            int i = (vertex[0] + vertex[1] - 1) / 2;
            int j = vertex[1];

            int rotatedI = i - j;
            int rotatedJ = i;

            vertex[0] = 1 + (2 * rotatedI) - rotatedJ;
            vertex[1] = rotatedJ;
        }

        /**
         * Derives a {@link RotatedCell} (col, row, tipUp) from the three rotated
         * lattice vertices of a triangle.
         *
         * @author sagarip
         */
        private static RotatedCell cellFromVertices(int[][] vertices) {
            int minX = Integer.MAX_VALUE;
            int minY = Integer.MAX_VALUE;
            int minYCount = 0;

            for (int[] vertex : vertices) {
                minX = Math.min(minX, vertex[0]);

                if (vertex[1] < minY) {
                    minY = vertex[1];
                    minYCount = 1;
                } else if (vertex[1] == minY) {
                    minYCount++;
                }
            }

            return new RotatedCell(minY, minX, minYCount == 1);
        }

        /**
         * Normalises a list of {@link RotatedCell} objects so the minimum row and
         * column are zero and returns the resulting {@link TrigonPieceShape}.
         *
         * @author sagarip
         */
        private static TrigonPieceShape normalizeCells(String id, List<RotatedCell> cells) {
            int minRow = Integer.MAX_VALUE;
            int minCol = Integer.MAX_VALUE;

            for (RotatedCell cell : cells) {
                minRow = Math.min(minRow, cell.row);
                minCol = Math.min(minCol, cell.col);
            }

            List<Point> normalized = new ArrayList<>(cells.size());

            for (RotatedCell cell : cells) {
                normalized.add(new Point(cell.row - minRow, cell.col - minCol));
            }

            RotatedCell first = cells.get(0);
            int normalizedRow = first.row - minRow;
            int normalizedCol = first.col - minCol;

            boolean newTipUpAtOrigin = (((normalizedRow + normalizedCol) & 1) == 0)
                    ? first.tipUp
                    : !first.tipUp;

            return new TrigonPieceShape(id, normalized, newTipUpAtOrigin);
        }

        /**
         * Intermediate cell representation used during rotation normalization,
         * carrying absolute (col, row) lattice position and triangle orientation.
         *
         * @author sagarip
         */
        private static final class RotatedCell {
            final int row;
            final int col;
            final boolean tipUp;

            RotatedCell(int row, int col, boolean tipUp) {
                this.row = row;
                this.col = col;
                this.tipUp = tipUp;
            }
        }


        /**
         * Returns this shape with the given rotation step and optional mirror applied.
         * Mirror is applied first, then rotation (matching backend convention).
         *
         * @author juliappl
         */
        TrigonPieceShape resolve(int rotationStep, boolean doMirror) {
            TrigonPieceShape s = this;
            if (doMirror)
                s = s.mirror();
            int steps = Math.floorMod(rotationStep, ROTATION_STEPS);
            for (int i = 0; i < steps; i++)
                s = s.rotate();
            return s;
        }

        /**
         * Translates the point cloud so the minimum row and column become zero.
         * The triangle parity of the new origin cell (0,0) depends on whether
         * the shift (minRow, minCol) changes the absolute tip parity: it does
         * iff (minRow + minCol) is odd. tipUpAtOrigin is flipped accordingly so
         * every cell's absolute orientation is preserved.
         *
         * @author juliappl
         */
        private static TrigonPieceShape normalize(String id, List<Point> pts, boolean tipUp) {
            int minRow = Integer.MAX_VALUE;
            int minCol = Integer.MAX_VALUE;

            for (Point p : pts) {
                minRow = Math.min(minRow, p.getX());
                minCol = Math.min(minCol, p.getY());
            }

            List<Point> norm = new ArrayList<>(pts.size());
            for (Point p : pts) {
                norm.add(new Point(p.getX() - minRow, p.getY() - minCol));
            }

            boolean newTipUp = (((minRow + minCol) & 1) == 0) ? tipUp : !tipUp;
            return new TrigonPieceShape(id, norm, newTipUp);
        }

    }

    // Piece registration

    /**
     * Registers all 22 Trigon piece shapes.
     * Coordinates are (row, col) in the piece's local 2D grid.
     * tipUpAtOrigin defines whether the cell at (0,0) is tip-up.
     *
     * @author juliappl and @author sestreit
     */
    private void registerPieces() {
        // 1 triangle
        addPiece("101", false, 0, 0);
        // 2 triangles
        addPiece("102", false, 0, 0,  0, 1);
        // 3 triangles
        addPiece("103", false, 0, 0,  0, 1,  0, 2);
        // 4 triangles
        addPiece("104", false, 0, 0,  0, 1,  0, 2,  0, 3);
        addPiece("105", false, 0, 0,  0, 1,  1, 1,  0, 2);
        addPiece("106", true,  0, 0,  0, 1,  0, 2,  1, 2);
        // 5 triangles
        addPiece("107", false, 0, 0,  0, 1,  0, 2,  0, 3,  0, 4);
        addPiece("108", false, 0, 0,  0, 1,  1, 1,  0, 2,  0, 3);
        addPiece("109", true,  0, 0,  1, 0,  0, 1,  0, 2,  1, 2);
        addPiece("110", false, 0, 0,  0, 1,  0, 2,  0, 3,  1, 3);
        // 6 triangles
        addPiece("111", false, 0, 0,  0, 1,  0, 2,  0, 3,  0, 4,  0, 5);
        addPiece("112", false, 0, 0,  0, 1,  1, 1,  0, 2,  0, 3,  0, 4);
        addPiece("113", true,  0, 0,  1, 0,  0, 1,  1, 1,  0, 2,  1, 2);
        addPiece("114", true,  0, 0,  0, 1,  0, 2,  0, 3,  0, 4,  1, 4);
        addPiece("115", true,  0, 0,  0, 1,  0, 2,  1, 2,  0, 3,  0, 4);
        addPiece("116", false, 0, 0,  1, 0,  0, 1,  1, 1,  0, 2,  0, 3);
        addPiece("117", false, 0, 0,  0, 1,  0, 2,  1, 2,  0, 3,  1, 3);
        addPiece("118", true,  0, 0,  0, 1,  1, 1,  0, 2,  1, 2,  0, 3);
        addPiece("119", false, 0, 0,  1, 0,  0, 1,  1, 1,  0, 2,  1, 2);
        addPiece("120", true,  1, 0,  1, 1,  0, 2,  1, 2,  0, 3,  0, 4);
        addPiece("121", false, 0, 0,  0, 1,  0, 2,  0, 3,  1, 3,  1, 4);
        addPiece("122", true,  1, 0,  0, 1,  1, 1,  0, 2,  1, 2,  0, 3);
    }

    /**
     * Parses a flat (row, col, row, col, …) array into {@link Point} objects
     * and stores the resulting piece in {@link #pieces}.
     *
     * @author juliappl
     */
    private void addPiece(String id, boolean tipUpAtOrigin, int... pairs) {
        List<Point> list = new ArrayList<>(pairs.length / 2);
        for (int i = 0; i < pairs.length; i += 2)
            list.add(new Point(pairs[i], pairs[i + 1]));
        pieces.put(id, new TrigonPieceShape(id, list, tipUpAtOrigin));
    }


    /**
     * Associates a board grid position (row, col) with its rendered triangle
     * polygon.
     *
     * @author juliappl
     */
    private static final class TriangleCell {
        final int row;
        final int col;
        final Polygon shape;

        /**
         * @param row   board row index
         * @param col   board column index
         * @param shape rendered triangle polygon
         * @author juliappl
         */
        TriangleCell(int row, int col, Polygon shape) {
            this.row = row;
            this.col = col;
            this.shape = shape;
        }
    }

    /**
     * Immutable record of a piece that has been confirmed and placed on the board.
     *
     * @author juliappl
     */
    private static final class PlacedPiece {
        final String pieceId;
        final int anchorRow;
        final int anchorCol;
        final int rotation;
        final int playerIndex;
        final boolean mirrored;
        final int points;

        PlacedPiece(String pieceId, int anchorRow, int anchorCol,
                int rotation, int playerIndex, boolean mirrored, int points) {
            this.pieceId = pieceId;
            this.anchorRow = anchorRow;
            this.anchorCol = anchorCol;
            this.rotation = rotation;
            this.playerIndex = playerIndex;
            this.mirrored = mirrored;
            this.points = points;
        }
    }

    /**
     * Reads active slots and player names from {@link SessionStore} and applies
     * sensible defaults for any null entries.
     *
     * @author sestreit
     */
    private void loadLobbyConfig() {
        activeSlots = SessionStore.getActiveSlots();
        if (activeSlots == null){
            activeSlots = new boolean[]{true, true, true, true};
        }

        playerNames = SessionStore.getPlayerNames();
        if (playerNames == null){
            playerNames = new String[]{"You", "Bot 1", "Bot 2", "Bot 3"};
        }
        
        for (int i = 0; i < 4; i++) {
            if (activeSlots[i] && playerNames[i] == null) {
                playerNames[i] = (i == 0) ? "You" : "Bot " + i;
            }
            if (!activeSlots[i]){
                playerNames[i] = null;
            }
        }
    }
    /**
     * Fetches the current game state from the backend on first load and renders it.
     * No-ops if no game ID is stored in {@link SessionStore}.
     *
     * @author sestreit
     */
    private void loadInitialGameStateFromBackend() {
        String gameId = SessionStore.getCurrentGameId();
        if (gameId == null || gameId.isBlank()){
            return;
        }

        try {
            renderGameState(new AuthService().getGameState(gameId));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not load game state", e);
            turnLabel.setText("Could not load game state");
        }
    }

    /**
     * Updates the turn label and button enabled states based on whether it is the
     * local player's turn according to the server response.
     *
     * @author sestreit
     */
    private void updateTurnLabelFromGameState(GameStateResponse response) {
        String me = SessionStore.getCurrentUsername();
        String current = response.getCurrentPlayer();
        boolean myTurn = current != null && current.equals(me);

        if (myTurn) {
            turnLabel.setText("Your turn");
            confirmButton.setDisable(false);
            rotateButton.setDisable(false);
            mirrorButton.setDisable(false);
        } else {
            turnLabel.setText("Waiting for " + current);
            confirmButton.setDisable(true);
            rotateButton.setDisable(true);
            mirrorButton.setDisable(true);
        }

        turnLabel.setTextFill(PLAYER_COLORS()[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));
        lastKnownRemainingSeconds = response.getRemainingTurnSeconds();
        lastResponseTimestampMs = System.currentTimeMillis();
        updateTimerLabel(lastKnownRemainingSeconds);
    }

    /**
     * Starts a 1-second polling timeline that refreshes the game state from the
     * server and a client-side countdown timer for the remaining turn time.
     *
     * @author sestreit
     */
    private void startGameStatePolling() {
        String gameId = SessionStore.getCurrentGameId();
        if (gameId == null || gameId.isBlank() || gameStatePolling != null){
            return;
        } 
        int[] lastSeenChatCount = {0};
        gameStatePolling = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if ((hasPendingPlacement() || activeDragPieceId != null) && !isLocalTurnTimerExpired()) return;
            try {
                renderGameState(new AuthService().getGameState(gameId));
            } catch (Exception ex) {
                LOGGER.log(Level.FINE, "Could not refresh trigon state", ex);
            }
            pollChatMessages(lastSeenChatCount);
        }));
        gameStatePolling.setCycleCount(Animation.INDEFINITE);
        gameStatePolling.play();

        timerCountdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (lastKnownRemainingSeconds <= 0){
                return;
            }
            long elapsed = (System.currentTimeMillis() - lastResponseTimestampMs) / 1000;
            updateTimerLabel(Math.max(0, lastKnownRemainingSeconds - elapsed));
        }));
        timerCountdown.setCycleCount(Animation.INDEFINITE);
        timerCountdown.play();
    }

    /**
     * Stops and releases both the game-state polling timeline and the
     * client-side timer countdown.
     *
     * @author sestreit
     */
    @Override
    protected void stopGameStatePolling() {
        if (gameStatePolling != null) {
            gameStatePolling.stop();
            gameStatePolling = null;
        }
        if (timerCountdown != null) {
            timerCountdown.stop();
            timerCountdown = null;
        }
    }

    /**
     * Returns true once the client-side countdown has reached zero. This lets the
     * next server poll clear any stale pending placement after the backend timeout
     * move has been applied.
     *
     * @author sestreit
     */
    private boolean isLocalTurnTimerExpired() {
        if (lastKnownRemainingSeconds <= 0 || lastResponseTimestampMs <= 0) {
            return false;
        }
        long elapsed = (System.currentTimeMillis() - lastResponseTimestampMs) / 1000;
        return elapsed >= lastKnownRemainingSeconds;
    }
}