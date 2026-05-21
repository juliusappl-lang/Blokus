package de.blokus.gui.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import de.blokus.game.Piece;
import de.blokus.game.Shape;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.PlacedCell;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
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
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.layout.VBox;

/**
 * Controller for the standard (20×20 and 14×14) Blokus game screen.
 * Handles board rendering, piece dragging, placement validation, ghost previews,
 * server polling, and turn management.
 *
 * @author juliappl
 */
public class GameScreenController extends BaseGameController {

    private static final int MAX_BOARD_SIZE = 20;
    private int boardSize = 20;
    private static final int PALETTE_CELL_SIZE = 28;
    private static final int GRID_GAP = 1;
    private static final int MIN_CELL_SIZE = 20;
    private static final int MAX_CELL_SIZE = 72;
    private static final int ROTATION_STEPS = 4;

    @FXML private FlowPane piecePalette;
    @FXML private ScrollPane piecePaletteScrollPane;
    @FXML private GridPane boardGrid;
    @FXML private HBox gameLayout;
    @FXML private VBox leftPanel;
    @FXML private VBox rightPanel;


    private final boolean[][] occupied = new boolean[MAX_BOARD_SIZE][MAX_BOARD_SIZE];
    private final int[][] occupiedBy = new int[MAX_BOARD_SIZE][MAX_BOARD_SIZE];
    private final Map<String, Shape> shapes = new LinkedHashMap<>();
    @SuppressWarnings("unchecked")
    private final Map<String, Integer>[] rotations = new HashMap[4];
    @SuppressWarnings("unchecked")
    private final Map<String, Boolean>[] mirrors = new HashMap[4];
    @SuppressWarnings("unchecked")
    private final Map<String, StackPane>[] paletteNodes = new HashMap[4];
    private final List<PlacedPiece> placedPieces = new ArrayList<>();

    private int hoverRow = -1;
    private int hoverCol = -1;
    private double lastMouseSceneX = 0;
    private double lastMouseSceneY = 0;
    private int currentCellSize = PALETTE_CELL_SIZE;

    private boolean myTurn = true;
    private Timeline gameStatePolling;

    private long lastKnownRemainingSeconds = 0;
    private long lastResponseTimestampMs   = 0;
    private Timeline timerCountdown;

    /**
     * Initialises the game screen: resets board state, loads lobby config, configures
     * board size, sets up UI components, and starts server polling.
     *
     * @author juliappl
     */
    @FXML
    public void initialize() {
        resetOccupiedArrays();
        loadLobbyConfig();
        configureMode();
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
     * Clears the cached board occupancy arrays before loading or rebuilding the game state.
     *
     * @author sagarip
     */
    private void resetOccupiedArrays() {
        for (int row = 0; row < MAX_BOARD_SIZE; row++) {
            for (int col = 0; col < MAX_BOARD_SIZE; col++) {
                occupied[row][col] = false;
                occupiedBy[row][col] = -1;
            }
        }
    }

    /**
     * Applies the current session mode to the board size.
     *
     * @author sagarip
     */
    private void configureMode() {
        if (isJuniorMode() || isDuoMode()) {
            boardSize = 14;
        } else {
            boardSize = 20;
        }
    }
    /**
     * Returns {@code true} if the current game mode is JUNIOR.
     *
     * @return {@code true} for Junior mode
     * @author sagarip
     */
    private boolean isJuniorMode() {
        return "JUNIOR".equalsIgnoreCase(SessionStore.getCurrentGameMode());
    }

    /**
     * Returns {@code true} if the current game mode is DUO.
     *
     * @return {@code true} for Duo mode
     * @author sagarip
     */
    private boolean isDuoMode() {
        return "DUO".equalsIgnoreCase(SessionStore.getCurrentGameMode());
    }



    /**
     * Loads active slots and player names from {@link SessionStore}, filling
     * in default names for any missing slots.
     *
     * @author juliappl
     */
    private void loadLobbyConfig() {
        activeSlots = SessionStore.getActiveSlots();
        if (activeSlots == null) activeSlots = new boolean[]{true, true, true, true};
        playerNames = SessionStore.getPlayerNames();
        if (playerNames == null) playerNames = new String[]{"You", "Bot 1", "Bot 2", "Bot 3"};
        for (int i = 0; i < 4; i++) {
            if (activeSlots[i] && playerNames[i] == null) playerNames[i] = (i == 0) ? "You" : "Bot " + i;
            if (!activeSlots[i]) playerNames[i] = null;
        }
    }

    /**
     * Configures the board grid, piece layers, and resize listeners that keep the
     * cell size responsive to window/host size changes.
     *
     * @author juliappl
     */
    private void initBoard() {
        boardGrid.setHgap(GRID_GAP);
        boardGrid.setVgap(GRID_GAP);
        placedPiecesLayer.setMouseTransparent(true);
        ghostLayer.setMouseTransparent(true);
        rebuildBoardCells();
        updateBoardLayersSize();
        boardHost.widthProperty().addListener((obs, o, n) -> updateBoardScale());
        boardHost.heightProperty().addListener((obs, o, n) -> updateBoardScale());
        rootPane.widthProperty().addListener((obs, oldWidth, newWidth) -> {applyResponsiveLayout(newWidth.doubleValue());updateBoardScale();});
        rootPane.heightProperty().addListener((obs, o, n) -> updateBoardScale());
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) return;
            newScene.widthProperty().addListener((o, ow, nw) -> updateBoardScale());
            newScene.heightProperty().addListener((o, oh, nh) -> updateBoardScale());
            newScene.windowProperty().addListener((o, ow, nw) -> {
                if (nw instanceof Stage stage) {
                    stage.fullScreenProperty().addListener((s, ov, nv) -> Platform.runLater(this::updateBoardScale));
                    stage.maximizedProperty().addListener((s, ov, nv) -> Platform.runLater(this::updateBoardScale));
                    Platform.runLater(this::updateBoardScale);
                }
            });
            Platform.runLater(() -> { boardGrid.applyCss(); updateBoardScale(); });
        });
    }

    /**
     * Applies responsive layout settings based on the current window width.
     * In compact mode, the spacing between the main game panels is reduced and
     * the left piece panel becomes narrower. In very compact mode, the right
     * scoreboard/chat panel is hidden so the board has more available space.
     *
     * @param width current width of the game screen in pixels
     * @author julius
     */
    private void applyResponsiveLayout(double width) {
        boolean compact = width < 1150;
        boolean veryCompact = width < 950;

        gameLayout.setSpacing(compact ? 12 : 24);

        leftPanel.setMinWidth(compact ? 190 : 220);
        leftPanel.setPrefWidth(compact ? 210 : 260);

        rightPanel.setVisible(!veryCompact);
        rightPanel.setManaged(!veryCompact);
    }

    /**
     * Clears and recreates all board cell nodes in the grid at the current cell size.
     *
     * @author juliappl
     */
    private void rebuildBoardCells() {
        boardGrid.getChildren().clear();
        for (int row = 0; row < boardSize; row++)
            for (int col = 0; col < boardSize; col++)
                boardGrid.add(createBoardCell(row, col), col, row);
    }

    /**
     * Creates a single board cell node with the correct size, start-point color
     * marker (if applicable), and mouse event handlers.
     *
     * @param row cell row index
     * @param col cell column index
     * @return the configured {@link StackPane} cell node
     * @author juliappl
     */
    private StackPane createBoardCell(int row, int col) {
        StackPane cell = new StackPane();
        cell.getStyleClass().add("game-board-cell");

        int owner = startPointOwner(row, col);
        if (owner >= 0) {
            Color markerColor = PLAYER_COLORS()[owner];
            cell.setStyle("-fx-background-color: " + toCssRgba(markerColor, 0.72) + ";");
        }

        cell.setMinSize(currentCellSize, currentCellSize);
        cell.setPrefSize(currentCellSize, currentCellSize);
        cell.setMaxSize(currentCellSize, currentCellSize);

        attachCellHandlers(cell, row, col);
        return cell;
    }



    /**
     * Converts a {@link Color} and opacity value to a CSS {@code rgba()} string.
     *
     * @param color   the color to convert
     * @param opacity the alpha value (0.0–1.0)
     * @return CSS rgba string, e.g. {@code "rgba(255, 0, 0, 0.5)"}
     * @author juliappl
     */
    private String toCssRgba(Color color, double opacity) {
        int red = (int) Math.round(color.getRed() * 255);
        int green = (int) Math.round(color.getGreen() * 255);
        int blue = (int) Math.round(color.getBlue() * 255);

        return "rgba(" + red + ", " + green + ", " + blue + ", " + opacity + ")";
    }


    /**
     * Returns the player index whose starting corner is at the given cell,
     * or -1 if no player starts there.
     *
     * @param row cell row
     * @param col cell column
     * @return player index (0–3) or -1
     * @author juliappl
     */
    private int startPointOwner(int row, int col) {
        for (int i = 0; i < 4; i++) {
            int[] start = startPointForPlayer(i);
            if (start != null && start[0] == row && start[1] == col) {
                return i;
            }
        }
        return -1;
    }


    /**
     * Attaches click and press handlers to a board cell for piece placement and drag initiation.
     *
     * @param cell the cell node to attach handlers to
     * @param row  cell row index
     * @param col  cell column index
     * @author juliappl
     */
    private void attachCellHandlers(StackPane cell, int row, int col) {
        cell.setOnMouseClicked(event -> {
            if (activeDragPieceId == null && hasPendingPlacement()) {
                if (!stagePendingPlacement(pendingPieceId, row, col)) {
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

    /**
     * Returns {@code true} if the pending placement occupies the given board cell,
     * used to detect when the user presses on an already-staged piece to re-drag it.
     *
     * @param row cell row
     * @param col cell column
     * @return {@code true} if the cell is part of the pending placement
     * @author juliappl
     */
    private boolean pendingContainsCell(int row, int col) {
        if (!hasPendingPlacement()) return false;
        boolean[][] grid = resolvedGrid(pendingPieceId);
        if (grid == null) return false;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[r].length; c++)
                if (grid[r][c] && pendingAnchorRow + r == row && pendingAnchorCol + c == col) return true;
        return false;
    }

    /**
     * Renders the currently dragged piece on the drag layer centered on the given scene coordinates.
     *
     * @param sceneX current mouse X in scene coordinates
     * @param sceneY current mouse Y in scene coordinates
     * @author juliappl
     */
    private void updateDragLayer(double sceneX, double sceneY) {
        if (activeDragPieceId == null || dragLayer == null) return;
        dragLayer.getChildren().clear();
        Shape shape = shapes.get(activeDragPieceId);
        if (shape != null) {
            Pane preview = createPiecePreview(shape,
                    rotations[currentPlayerIndex].getOrDefault(activeDragPieceId, 0),
                    PLAYER_COLORS()[currentPlayerIndex],
                    mirrors[currentPlayerIndex].getOrDefault(activeDragPieceId, false));
            javafx.geometry.Point2D local = dragLayer.sceneToLocal(sceneX, sceneY);
            if (local != null) {
                preview.setTranslateX(local.getX() - preview.getPrefWidth() / 2);
                preview.setTranslateY(local.getY() - preview.getPrefHeight() / 2);
            }
            dragLayer.getChildren().add(preview);
        }
    }

    /**
     * Recalculates the optimal cell size to fill the board host and rebuilds the
     * board if the size changed.
     *
     * @author juliappl
     */
    private void updateBoardScale() {
        if (boardHost.getWidth() <= 0 || boardHost.getHeight() <= 0) return;
        double hostWidth = boardHost.getWidth(), hostHeight = boardHost.getHeight();
        Insets insets = boardHost.getInsets();
        if (insets != null) { hostWidth -= insets.getLeft() + insets.getRight(); hostHeight -= insets.getTop() + insets.getBottom(); }
        double gap = getBoardGapX();
        double availW = hostWidth  - (getBoardInsetLeft(boardGrid) + getBoardInsetRight(boardGrid))  - (gap * (boardSize - 1));
        double availH = hostHeight - (getBoardInsetTop(boardGrid)  + getBoardInsetBottom(boardGrid)) - (gap * (boardSize - 1));
        int target = Math.max(MIN_CELL_SIZE, Math.min(MAX_CELL_SIZE, (int) Math.floor(Math.min(availW, availH)) / boardSize));
        if (target == currentCellSize) return;
        currentCellSize = target;
        rebuildBoardCells();
        updateBoardLayersSize();
        renderPlacedPieces();
        if (activeDragPieceId != null && hoverRow >= 0 && hoverCol >= 0) {
            int[] anchor = anchorFromHover(activeDragPieceId, hoverRow, hoverCol);
            showGhostPreview(activeDragPieceId, anchor[0], anchor[1], canPlace(activeDragPieceId, anchor[0], anchor[1]));
        }
    }

    /**
     * Synchronises the preferred size of the board grid, placed-pieces layer,
     * and ghost layer to match the current cell size.
     *
     * @author juliappl
     */
    private void updateBoardLayersSize() {
        double bw = getBoardInsetLeft(boardGrid) + getBoardInsetRight(boardGrid) + (boardSize * currentCellSize) + ((boardSize - 1.0) * getBoardGapX());
        double bh = getBoardInsetTop(boardGrid) + getBoardInsetBottom(boardGrid) + (boardSize * currentCellSize) + ((boardSize - 1.0) * getBoardGapY());
        for (javafx.scene.layout.Region r : new javafx.scene.layout.Region[]{boardGrid, placedPiecesLayer, ghostLayer}) {
            r.setMinSize(0, 0); r.setPrefSize(bw, bh); r.setMaxSize(bw, bh);
        }
    }


    /**
     * Loads all piece shapes from the backend via {@link Piece#createShapeMap()}.
     * IDs are stored as Strings matching the backend integer keys.
     * @author juliappl
     */
    private void initPiecePalette() {
        if (isJuniorMode()) {
            Piece.createJuniorShapeMap().forEach((id, shape) -> shapes.put(String.valueOf(id), shape));
        } else {
            Piece.createShapeMap().forEach((id, shape) -> shapes.put(String.valueOf(id), shape));
        }

        for (int p = 0; p < 4; p++) {
            paletteNodes[p] = new HashMap<>();
            rotations[p]    = new HashMap<>();
            mirrors[p]      = new HashMap<>();
            for (Map.Entry<String, Shape> e : shapes.entrySet()) {
                paletteNodes[p].put(e.getKey(), buildPalettePieceCard(e.getKey(), e.getValue(), p));
                rotations[p].put(e.getKey(), 0);
            }
        }
        refreshPaletteForLocalPlayer();
        if (piecePalette != null && piecePaletteScrollPane != null)
            piecePalette.prefWrapLengthProperty().bind(piecePaletteScrollPane.widthProperty().subtract(24));
    }

    /**
     * Repopulates the piece palette with the local player's remaining pieces,
     * sorted by piece ID.
     *
     * @author juliappl
     */
    private void refreshPaletteForLocalPlayer() {
        piecePalette.getChildren().clear();
        List<String> ids = new ArrayList<>(paletteNodes[localPlayerIndex].keySet());
        ids.sort((a, b) -> Integer.compare(Integer.parseInt(a), Integer.parseInt(b)));
        ids.forEach(id -> piecePalette.getChildren().add(paletteNodes[localPlayerIndex].get(id)));
    }

    /**
     * Builds a palette card node for a piece: shows its preview, wires drag-start
     * and hover effects, and stores the piece ID as user data.
     *
     * @param id          the piece ID string
     * @param shape       the piece {@link Shape}
     * @param playerIndex the owning player index (determines color)
     * @return the built {@link StackPane} card
     * @author juliappl
     */
    private StackPane buildPalettePieceCard(String id, Shape shape, int playerIndex) {
        StackPane card = new StackPane();
        card.getStyleClass().add("game-piece-card");
        card.setPadding(new Insets(10));
        card.setUserData(id);
        card.getChildren().add(createPiecePreview(shape, 0, PLAYER_COLORS()[playerIndex], false));
        card.setOnMousePressed(event -> {
            if (currentPlayerIndex != localPlayerIndex) {
                turnLabel.setText("Wait for your turn");
                event.consume();
                return;
            }

            rootPane.requestFocus();

            if (!paletteNodes[localPlayerIndex].containsKey(id)) {
                event.consume();
                return;
            }

            selectedPieceId = activeDragPieceId = id;
            lastMouseSceneX = event.getSceneX();
            lastMouseSceneY = event.getSceneY();
            updateDragLayer(event.getSceneX(), event.getSceneY());
            turnLabel.setText("Dragging " + id + " (R rot, M mir)");
            event.consume();
        });
        Border normal  = new Border(new BorderStroke(Color.web("#ffffff", 0.25), BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)));
        Border hovered = new Border(new BorderStroke(Color.web("#ffffff", 0.60), BorderStrokeStyle.SOLID, new CornerRadii(6), new BorderWidths(1)));
        DropShadow glow = new DropShadow(BlurType.GAUSSIAN, PLAYER_COLORS()[playerIndex].deriveColor(0, 1, 1, 0.55), 12, 0.25, 0, 0);
        card.setBorder(normal);
        card.setOnMouseEntered(e -> { card.setBorder(hovered); card.setEffect(glow); });
        card.setOnMouseExited(e -> { card.setBorder(normal); card.setEffect(null); });
        return card;
    }

    /**
     * Renders a piece shape into a Pane using backend Shape.resolve().toGrid().
     * @author juliappl
     */
    private Pane createPiecePreview(Shape shape, int rotationStep, Color color, boolean mirror) {
        boolean[][] grid = shape.resolve(rotationStep, mirror).toGrid();
        Pane pane = new Pane();
        int rows = grid.length, cols = rows == 0 ? 0 : grid[0].length;
        double cellStep = PALETTE_CELL_SIZE - 8.0, cellSize = PALETTE_CELL_SIZE - 10.0;
        pane.setPrefWidth(cols * cellStep);
        pane.setPrefHeight(rows * cellStep);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!grid[r][c]) continue;
                Rectangle block = new Rectangle(cellSize, cellSize);
                block.setArcWidth(6); block.setArcHeight(6);
                block.setFill(color);
                block.setStroke(color.deriveColor(0, 1, 0.50, 1.0));
                block.setStrokeWidth(1.2);
                block.setEffect(new DropShadow(BlurType.GAUSSIAN, color.deriveColor(0, 1, 1, 0.40), 5, 0.20, 0, 1));
                block.getStyleClass().add("game-piece-block");
                block.setTranslateX(c * cellStep);
                block.setTranslateY(r * cellStep);
                pane.getChildren().add(block);
            }
        }
        return pane;
    }


    /**
     * Converts a board hover cell into the anchor (top-left of bounding box) so
     * that the piece's visual centre lands on the hovered cell.
     *
     * @param pieceId  the piece being dragged
     * @param hoverRow the row the cursor is over
     * @param hoverCol the column the cursor is over
     * @return {@code {anchorRow, anchorCol}}
     * @author juliappl
     */
    private int[] anchorFromHover(String pieceId, int hoverRow, int hoverCol) {
        boolean[][] grid = resolvedGrid(pieceId);
        if (grid == null) return new int[]{hoverRow, hoverCol};
        int rows = grid.length, cols = rows == 0 ? 0 : grid[0].length;
        int anchorRow = hoverRow - rows / 2;
        int anchorCol = hoverCol - cols / 2;
        return new int[]{anchorRow, anchorCol};
    }

    /**
     * Returns the resolved boolean grid for a piece at the local player's current
     * rotation and mirror state. Delegates to {@link Shape#resolve(int, boolean)}.
     *
     * @param pieceId the piece ID to resolve
     * @return the boolean occupancy grid, or {@code null} if the piece is unknown
     * @author juliappl
     */
    private boolean[][] resolvedGrid(String pieceId) {
        Shape shape = shapes.get(pieceId);
        if (shape == null) return null;
        return shape.resolve(
                rotations[localPlayerIndex].getOrDefault(pieceId, 0),
                mirrors[localPlayerIndex].getOrDefault(pieceId, false)).toGrid();
    }

    /**
     * Returns {@code true} if the current player may place the given piece at the
     * specified anchor. Enforces: piece is in palette, cells are on the board and
     * unoccupied, no edge-adjacency to own pieces, and corner-adjacency or start-point
     * coverage for the first move.
     *
     * @param pieceId   the piece to check
     * @param anchorRow top-left row of the bounding box
     * @param anchorCol top-left column of the bounding box
     * @return {@code true} if placement is valid
     * @author juliappl
     */
    private boolean canPlace(String pieceId, int anchorRow, int anchorCol) {
        if (pieceId == null || !shapes.containsKey(pieceId)) {
            return false;
        }

        if (!paletteNodes[currentPlayerIndex].containsKey(pieceId) && !pieceId.equals(pendingPieceId)) {
            return false;
        }

        boolean[][] grid = resolvedGrid(pieceId);
        if (grid == null) {
            return false;
        }

        boolean firstMove = !playerHasAnyCell(currentPlayerIndex);
        boolean coversStart = false;
        boolean hasOwnCornerContact = false;

        int[] start = startPointForPlayer(currentPlayerIndex);

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (!grid[r][c]) {
                    continue;
                }

                int boardRow = anchorRow + r;
                int boardCol = anchorCol + c;

                if (!isInsideBoard(boardRow, boardCol)) {
                    return false;
                }

                if (occupied[boardRow][boardCol]) {
                    return false;
                }

                if (touchesOwnEdge(boardRow, boardCol, currentPlayerIndex)) {
                    return false;
                }

                if (touchesOwnCorner(boardRow, boardCol, currentPlayerIndex)) {
                    hasOwnCornerContact = true;
                }

                if (start != null && boardRow == start[0] && boardCol == start[1]) {
                    coversStart = true;
                }
            }
        }

        if (firstMove) {
            return coversStart;
        }

        return hasOwnCornerContact;
    }

    /**
     * Returns {@code true} if the given player already occupies at least one board cell.
     *
     * @param playerIndex the player to check
     * @return {@code true} if the player has placed at least one piece
     * @author juliappl
     */
    private boolean playerHasAnyCell(int playerIndex) {
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (occupiedBy[row][col] == playerIndex) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns the mandatory starting corner {@code {row, col}} for the given player,
     * or {@code null} for players 2–3 in Junior/Duo mode (only two players play).
     *
     * @param playerIndex the player index (0–3)
     * @return starting cell coordinates or {@code null}
     * @author juliappl
     */
    private int[] startPointForPlayer(int playerIndex) {
        if (isJuniorMode() || isDuoMode()) {
            switch (playerIndex) {
                case 0:
                    return new int[] {4, 4};
                case 1:
                    return new int[] {9, 9};
                default:
                    return null;
            }
        }

       
        switch (playerIndex) {
            case 0:
                return new int[] {0, 0};
            case 1:
                return new int[] {0, boardSize - 1};
            case 2:
                return new int[] {boardSize - 1, boardSize - 1};
            case 3:
                return new int[] {boardSize - 1, 0};
            default:
                return null;
        }
    }


    /**
     * Returns {@code true} if the cell at (row, col) is orthogonally adjacent to
     * any cell already owned by the given player (Blokus edge-touch rule).
     *
     * @param row         board row
     * @param col         board column
     * @param playerIndex the player to check against
     * @return {@code true} if an edge-adjacent own cell exists
     * @author juliappl
     */
    private boolean touchesOwnEdge(int row, int col, int playerIndex) {
        int[][] dirs = {
                {1, 0},
                {-1, 0},
                {0, 1},
                {0, -1}
        };

        for (int[] dir : dirs) {
            int nr = row + dir[0];
            int nc = col + dir[1];

            if (isInsideBoard(nr, nc) && occupiedBy[nr][nc] == playerIndex) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns {@code true} if the cell at (row, col) is diagonally adjacent to
     * any cell already owned by the given player (Blokus corner-touch rule).
     *
     * @param row         board row
     * @param col         board column
     * @param playerIndex the player to check against
     * @return {@code true} if a diagonal own cell exists
     * @author juliappl
     */
    private boolean touchesOwnCorner(int row, int col, int playerIndex) {
        int[][] dirs = {
                {1, 1},
                {1, -1},
                {-1, 1},
                {-1, -1}
        };

        for (int[] dir : dirs) {
            int nr = row + dir[0];
            int nc = col + dir[1];

            if (isInsideBoard(nr, nc) && occupiedBy[nr][nc] == playerIndex) {
                return true;
            }
        }

        return false;
    }



    /**
     * Permanently places a piece on the board (local offline mode): validates, updates
     * the occupied arrays, increments the score, removes the piece from the palette,
     * redraws placed pieces, and advances the turn.
     *
     * @param pieceId   the piece to place
     * @param anchorRow top-left row of the bounding box
     * @param anchorCol top-left column of the bounding box
     * @return {@code true} if placement succeeded
     * @author juliappl
     */
    private boolean placePiece(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) return false;
        if (!paletteNodes[currentPlayerIndex].containsKey(pieceId)) return false;
        int rotation = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
        boolean mirror = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        PlacedPiece pp = new PlacedPiece(pieceId, anchorRow, anchorCol, rotation, currentPlayerIndex, mirror);
        placedPieces.add(pp);
        applyPlacementToOccupied(pp);
        scores[currentPlayerIndex] += countCells(resolvedGrid(pieceId));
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

    /**
     * Stages a piece as a pending placement (shows ghost, waits for confirm button).
     * Does not commit to the board until {@link #onConfirmButtonClicked()} is called.
     *
     * @param pieceId   the piece to stage
     * @param anchorRow top-left row of the bounding box
     * @param anchorCol top-left column of the bounding box
     * @return {@code true} if the position is valid and the piece was staged
     * @author juliappl
     */
    private boolean stagePendingPlacement(String pieceId, int anchorRow, int anchorCol) {
        if (!canPlace(pieceId, anchorRow, anchorCol)) return false;
        pendingPieceId = pieceId; pendingAnchorRow = anchorRow; pendingAnchorCol = anchorCol;
        selectedPieceId = pieceId;
        showGhostPreview(pieceId, anchorRow, anchorCol, true);
        turnLabel.setText("Placement ready - press Confirm");
        return true;
    }

    /**
     * Redraws the board from the game state returned by the server.
     *
     * @author sagarip
     */
    private void renderGameState(GameStateResponse response) {
        if (response == null || response.getOccupiedCells() == null) return;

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

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                occupied[row][col] = false;
                occupiedBy[row][col] = -1;
            }
        }

        placedPieces.clear();
        placedPiecesLayer.getChildren().clear();

        for (int i = 0; i < 4; i++) {
            scores[i] = 0;
        }


        for (PlacedCell cell : response.getOccupiedCells()) {
            int row = cell.getRow();
            int col = cell.getCol();
            int pi = cell.getPlayerIndex();

            if (!isInsideBoard(row, col)) {
                continue;
            }

            occupied[row][col] = true;
            occupiedBy[row][col] = pi;

            int colorIndex = Math.max(0, Math.min(pi, PLAYER_COLORS().length - 1));
            Color pColor = PLAYER_COLORS()[colorIndex];

            Rectangle block = new Rectangle(currentCellSize, currentCellSize);
            block.setArcWidth(4);
            block.setArcHeight(4);
            block.setFill(pColor);
            block.setStroke(pColor.deriveColor(0, 1, 0.45, 1.0));
            block.setStrokeWidth(1.2);
            block.getStyleClass().add("game-piece-block");
            block.setTranslateX(toBoardPixelX(col));
            block.setTranslateY(toBoardPixelY(row));

            placedPiecesLayer.getChildren().add(block);

            if (pi >= 0 && pi < 4) {
                scores[pi]++;
            }
        }

        clearDragState();
        List<Integer> serverScores = response.getPlayerScores();
        if (serverScores != null && !serverScores.isEmpty()) {
            for (int i = 0; i < 4 && i < serverScores.size(); i++) {
                Integer s = serverScores.get(i);
                if (s != null) {
                    scores[i] = s;
                }
            }
        }

        int idx = response.getCurrentPlayerIndex();
        currentPlayerIndex = (idx >= 0 && idx < 4) ? idx : 0;

        syncPalettesFromServer(response.getRemainingPieceIds());

        updateLeaderboard();
        updateTurnLabelFromGameState(response);
        updateScoreboardTurnHighlight();
        refreshPaletteForLocalPlayer();

        if (response.isGameOver()) {
            triggerGameEndTransition();
        }
    }

    /**
     * Drops palette cards for any piece the server no longer lists as remaining.
     * Covers timeout/random-move cases where the local player did not actively place the piece.
     *
     * @param remainingPieceIds per-player list of piece IDs still available, as reported by the server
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
     * @author sagarip
     * @author juliappl
     */
    @Override @FXML
    protected void onConfirmButtonClicked() {
        if (!hasPendingPlacement()) { turnLabel.setText("Select and place a piece first"); return; }
        String gameId = SessionStore.getCurrentGameId();
        if (gameId == null || gameId.isBlank()) {
            boolean placed = placePiece(pendingPieceId, pendingAnchorRow, pendingAnchorCol);
            clearPendingPlacement(); clearGhostPreview();
            if (placed) turnLabel.setText("Move placed locally");
            return;
        }
        try {
            String placedId = pendingPieceId;
            int rotation = rotations[localPlayerIndex].getOrDefault(placedId, 0);
            boolean mirrored = mirrors[localPlayerIndex].getOrDefault(placedId, false);
            GameStateResponse response = new AuthService().sendMove(gameId, pendingPieceId, pendingAnchorRow, pendingAnchorCol, rotation, mirrored, buildPendingMoveCells());
            clearPendingPlacement(); clearGhostPreview(); dragLayer.getChildren().clear();
            if (response.isMoveAccepted()) {
                StackPane usedCard = paletteNodes[currentPlayerIndex].remove(placedId);
                if (usedCard != null) piecePalette.getChildren().remove(usedCard);
                rotations[currentPlayerIndex].remove(placedId);
                mirrors[currentPlayerIndex].remove(placedId);
                renderGameState(response); turnLabel.setText("Move sent");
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


    /**
     * Updates the drag layer and hover position while the mouse is dragged.
     *
     * @param event the mouse-dragged event
     * @author juliappl
     */
    @Override
    protected void handleMouseDragged(javafx.scene.input.MouseEvent event) {
        lastMouseSceneX = event.getSceneX(); lastMouseSceneY = event.getSceneY();
        if (activeDragPieceId != null) { updateDragLayer(event.getSceneX(), event.getSceneY()); updateHoverPosition(event.getSceneX(), event.getSceneY()); }
    }

    /**
     * Converts scene coordinates to a board cell and updates the ghost preview
     * if the hovered cell changed.
     *
     * @param sceneX mouse X in scene coordinates
     * @param sceneY mouse Y in scene coordinates
     * @author juliappl
     */
    private void updateHoverPosition(double sceneX, double sceneY) {
        if (boardGrid == null) return;
        javafx.geometry.Point2D local = boardGrid.sceneToLocal(sceneX, sceneY);
        if (local == null) return;
        double x = local.getX() - getBoardInsetLeft(boardGrid), y = local.getY() - getBoardInsetTop(boardGrid);
        if (x < 0 || y < 0) { clearHover(); return; }
        int col = (int)(x / (currentCellSize + getBoardGapX())), row = (int)(y / (currentCellSize + getBoardGapY()));
        if (row >= 0 && row < boardSize && col >= 0 && col < boardSize) {
            if (row != hoverRow || col != hoverCol) {
                hoverRow = row; hoverCol = col;
                int[] anchor = anchorFromHover(activeDragPieceId, row, col);
                showGhostPreview(activeDragPieceId, anchor[0], anchor[1], canPlace(activeDragPieceId, anchor[0], anchor[1]));
            }
        } else { clearHover(); }
    }

    /**
     * Resets the hover position and clears or restores the ghost preview accordingly.
     *
     * @author juliappl
     */
    private void clearHover() {
        if (hoverRow != -1 || hoverCol != -1) {
            hoverRow = -1; hoverCol = -1;
            if (!hasPendingPlacement()) clearGhostPreview();
            else if (activeDragPieceId == null) showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
            else clearGhostPreview();
        }
    }

    /**
     * Drops a dragged piece onto the board cell under the cursor, or cancels the
     * drag if the position is invalid or outside the board.
     *
     * @param event the mouse-released event
     * @author juliappl
     */
    @Override
    protected void handleMouseReleased(javafx.scene.input.MouseEvent event) {
        if (activeDragPieceId == null) return;
        if (!paletteNodes[localPlayerIndex].containsKey(activeDragPieceId) && !activeDragPieceId.equals(pendingPieceId)) {
            activeDragPieceId = null; hoverRow = -1; hoverCol = -1; dragLayer.getChildren().clear();
            if (hasPendingPlacement()) showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true); else clearGhostPreview();
            return;
        }
        if (hoverRow >= 0 && hoverCol >= 0) {
            int[] anchor = anchorFromHover(activeDragPieceId, hoverRow, hoverCol);
            if (!stagePendingPlacement(activeDragPieceId, anchor[0], anchor[1])) { playInvalidMoveAnimation(); clearGhostPreview(); }
            else { activeDragPieceId = null; dragLayer.getChildren().clear(); return; }
        }
        activeDragPieceId = null; hoverRow = -1; hoverCol = -1; dragLayer.getChildren().clear();
        if (hasPendingPlacement()) showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        else { clearGhostPreview(); updateTurnLabel(); }
    }

    /**
     * Toggles the mirror state of the active or pending piece and refreshes the
     * ghost preview and palette card. Reverts if the mirrored position is invalid.
     *
     * @author juliappl
     */
    @Override
    protected void mirrorActiveDragPiece() {
        String id = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (id == null) return;
        boolean prev = mirrors[currentPlayerIndex].getOrDefault(id, false);
        mirrors[currentPlayerIndex].put(id, !prev);
        if (hasPendingPlacement() && id.equals(pendingPieceId)) {
            if (!canPlace(pendingPieceId, pendingAnchorRow, pendingAnchorCol)) {
                mirrors[currentPlayerIndex].put(id, prev);
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                showToast("Can't mirror here — try a different position"); return;
            }
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (id.equals(activeDragPieceId) && hoverRow >= 0 && hoverCol >= 0) {
            int[] anchor = anchorFromHover(id, hoverRow, hoverCol);
            showGhostPreview(id, anchor[0], anchor[1], canPlace(id, anchor[0], anchor[1]));
        }
        refreshPaletteCard(id);
        if (activeDragPieceId != null) updateDragLayer(lastMouseSceneX, lastMouseSceneY);
    }

    /**
     * Rotates the active or pending piece by one step counter-clockwise and refreshes
     * the ghost preview and palette card. Reverts if the rotated position is invalid.
     *
     * @author juliappl
     */
    @Override
    protected void rotateActiveDragPiece() {
        String id = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (id == null) return;
        int prev = rotations[currentPlayerIndex].getOrDefault(id, 0);
        int next = Math.floorMod(prev - 1, ROTATION_STEPS);
        rotations[currentPlayerIndex].put(id, next);
        if (hasPendingPlacement() && id.equals(pendingPieceId)) {
            if (!canPlace(pendingPieceId, pendingAnchorRow, pendingAnchorCol)) {
                rotations[currentPlayerIndex].put(id, prev);
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                showToast("Can't rotate here — try a different position"); return;
            }
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (id.equals(activeDragPieceId) && hoverRow >= 0 && hoverCol >= 0) {
            int[] anchor = anchorFromHover(id, hoverRow, hoverCol);
            showGhostPreview(id, anchor[0], anchor[1], canPlace(id, anchor[0], anchor[1]));
        }
        refreshPaletteCard(id);
        if (activeDragPieceId != null) updateDragLayer(lastMouseSceneX, lastMouseSceneY);
    }

    /**
     * Redraws the palette card preview for the given piece at its current
     * rotation and mirror state.
     *
     * @param id the piece ID whose card should be refreshed
     * @author juliappl
     */
    private void refreshPaletteCard(String id) {
        StackPane card = paletteNodes[currentPlayerIndex].get(id);
        Shape shape = shapes.get(id);
        if (card == null || shape == null) return;
        card.getChildren().clear();
        card.getChildren().add(createPiecePreview(shape,
                rotations[localPlayerIndex].getOrDefault(id, 0), PLAYER_COLORS()[localPlayerIndex],
                mirrors[localPlayerIndex].getOrDefault(id, false)));
    }


    /**
     * Renders a translucent ghost of the piece at the given anchor on the ghost layer.
     * Green tint for valid positions, red tint for invalid.
     *
     * @param pieceId   the piece to preview
     * @param anchorRow top-left row of the bounding box
     * @param anchorCol top-left column of the bounding box
     * @param valid     {@code true} to show a green valid ghost, {@code false} for red invalid
     * @author juliappl
     */
    private void showGhostPreview(String pieceId, int anchorRow, int anchorCol, boolean valid) {
        ghostLayer.getChildren().clear();
        boolean[][] grid = resolvedGrid(pieceId);
        if (grid == null) return;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (!grid[r][c]) continue;
                int br = anchorRow + r, bc = anchorCol + c;
                if (isInsideBoard(br, bc)) {
                    Rectangle ghost = new Rectangle(currentCellSize, currentCellSize);
                    Color col = PLAYER_COLORS()[localPlayerIndex];
                    ghost.setArcWidth(6); ghost.setArcHeight(6);
                    if (valid) {
                        ghost.setFill(col.deriveColor(0, 1, 1, 0.42)); ghost.setStroke(col.deriveColor(0, 1, 1.3, 1.0)); ghost.setStrokeWidth(1.8);
                        ghost.setEffect(new DropShadow(BlurType.GAUSSIAN, col.deriveColor(0, 1, 1.2, 0.70), 7, 0.30, 0, 0));
                    } else {
                        ghost.setFill(Color.web("#e74c3c", 0.38)); ghost.setStroke(Color.web("#ff8176", 0.90)); ghost.setStrokeWidth(1.5);
                    }
                    ghost.getStyleClass().add("game-piece-block");
                    ghost.setTranslateX(toBoardPixelX(bc)); ghost.setTranslateY(toBoardPixelY(br));
                    ghostLayer.getChildren().add(ghost);
                }
            }
        }
    }

    /**
     * Removes all ghost preview nodes from the ghost layer.
     *
     * @author juliappl
     */
    private void clearGhostPreview() { if (ghostLayer != null) ghostLayer.getChildren().clear(); }

    /**
     * Redraws all locally tracked placed pieces on the placed-pieces layer at the
     * current cell size.
     *
     * @author juliappl
     */
    private void renderPlacedPieces() {
        placedPiecesLayer.getChildren().clear();
        for (PlacedPiece pp : placedPieces) {
            Shape shape = shapes.get(pp.pieceId);
            if (shape == null) continue;
            boolean[][] grid = shape.resolve(pp.rotation, pp.mirrored).toGrid();
            Color pColor = PLAYER_COLORS()[pp.playerIndex];
            for (int r = 0; r < grid.length; r++) {
                for (int c = 0; c < grid[r].length; c++) {
                    if (!grid[r][c]) continue;
                    int br = pp.anchorRow + r, bc = pp.anchorCol + c;
                    if (!isInsideBoard(br, bc)) continue;
                    Rectangle block = new Rectangle(currentCellSize, currentCellSize);
                    block.setArcWidth(4); block.setArcHeight(4);
                    block.setFill(pColor); block.setStroke(pColor.deriveColor(0, 1, 0.45, 1.0)); block.setStrokeWidth(1.2);
                    block.getStyleClass().add("game-piece-block");
                    block.setTranslateX(toBoardPixelX(bc)); block.setTranslateY(toBoardPixelY(br));
                    placedPiecesLayer.getChildren().add(block);
                }
            }
        }
    }

    /**
     * Marks all cells of the given placed piece as occupied in the occupied arrays.
     *
     * @param pp the placed piece to apply
     * @author juliappl
     */
    private void applyPlacementToOccupied(PlacedPiece pp) {
        Shape shape = shapes.get(pp.pieceId);
        if (shape == null) {
            return;
        }

        boolean[][] grid = shape.resolve(pp.rotation, pp.mirrored).toGrid();

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (!grid[r][c]) {
                    continue;
                }

                int boardRow = pp.anchorRow + r;
                int boardCol = pp.anchorCol + c;

                if (isInsideBoard(boardRow, boardCol)) {
                    occupied[boardRow][boardCol] = true;
                    occupiedBy[boardRow][boardCol] = pp.playerIndex;
                }
            }
        }
    }


    /**
     * Counts the number of {@code true} cells in a boolean grid.
     *
     * @param grid the grid to count
     * @return number of occupied cells
     * @author juliappl
     */
    private int countCells(boolean[][] grid) {
        if (grid == null) return 0;
        int n = 0; for (boolean[] row : grid) for (boolean b : row) if (b) n++; return n;
    }


    /**
     * Clears all drag-related state: active/selected piece IDs, hover position,
     * drag layer, ghost preview, and pending placement.
     *
     * @author juliappl
     */
    @Override
    protected void clearDragState() {
        activeDragPieceId = selectedPieceId = null;
        hoverRow = hoverCol = -1;
        if (dragLayer != null) dragLayer.getChildren().clear();
        clearGhostPreview(); clearPendingPlacement();
    }

    /**
     * Advances {@code currentPlayerIndex} to the next active player and refreshes
     * the palette, turn label, and scoreboard highlight.
     *
     * @author juliappl
     */
    private void advanceTurn() {
        clearDragState();
        int next = currentPlayerIndex, guard = 0;
        do { next = (next + 1) % 4; if (++guard > 4) { next = currentPlayerIndex; break; } } while (!activeSlots[next]);
        currentPlayerIndex = next;
        refreshPaletteForLocalPlayer(); updateTurnLabel(); updateScoreboardTurnHighlight();
    }

    /**
     * Populates the leaderboard rows with player names, visibility, and color dots
     * on initial load.
     *
     * @author juliappl
     */
    private void initLeaderboard() {
        Label[] names = { youNameLabel, bot1NameLabel, bot2NameLabel, bot3NameLabel };
        HBox[]  rows  = { youScoreRow,  bot1ScoreRow,  bot2ScoreRow,  bot3ScoreRow  };
        for (int i = 0; i < 4; i++) {
            if (names[i] != null) names[i].setText(playerNames[i]);
            if (rows[i]  != null) {
                rows[i].setVisible(activeSlots[i]);
                rows[i].setManaged(activeSlots[i]);
                // Add color dot
                rows[i].getChildren().add(0, createColorDot(i));
                HBox.setMargin(rows[i].getChildren().get(0), new Insets(0, 10, 0, 0));
            }
        }
        updateLeaderboard();
    }

    /**
     * FXML handler for the chat send button; delegates to {@link #sendChatMessage(String)}.
     *
     * @author juliappl
     */
    @FXML private void onChatSendClicked() { sendChatMessage("chat-message-game"); }

    /**
     * Converts a board column index to an X pixel offset on the placed-pieces/ghost layer.
     *
     * @param col column index
     * @return X offset in pixels
     * @author juliappl
     */
    private double toBoardPixelX(int col) { return getBoardInsetLeft(boardGrid) + col * (currentCellSize + getBoardGapX()); }

    /**
     * Converts a board row index to a Y pixel offset on the placed-pieces/ghost layer.
     *
     * @param row row index
     * @return Y offset in pixels
     * @author juliappl
     */
    private double toBoardPixelY(int row) { return getBoardInsetTop(boardGrid)  + row * (currentCellSize + getBoardGapY()); }

    /**
     * Returns the horizontal gap between board cells in pixels.
     *
     * @return horizontal gap
     * @author juliappl
     */
    private double getBoardGapX() { return boardGrid != null ? boardGrid.getHgap() : GRID_GAP; }

    /**
     * Returns the vertical gap between board cells in pixels.
     *
     * @return vertical gap
     * @author juliappl
     */
    private double getBoardGapY() { return boardGrid != null ? boardGrid.getVgap() : GRID_GAP; }

    /**
     * Returns {@code true} if the given row and column are within the active board bounds.
     *
     * @param row board row
     * @param col board column
     * @return {@code true} if inside the board
     * @author juliappl
     */
    private boolean isInsideBoard(int row, int col) { return row >= 0 && row < boardSize && col >= 0 && col < boardSize; }


    /**
     * Loads the first server snapshot for the current game.
     *
     * @author sagarip
     */
    private void loadInitialGameStateFromBackend() {
        String gameId = SessionStore.getCurrentGameId();
        if (gameId == null || gameId.isBlank()) return;
        try {
            renderGameState(new AuthService().getGameState(gameId));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not load game state", e);
            turnLabel.setText("Could not load game state");
        }
    }

    /**
     * Updates the turn controls from the latest server state.
     *
     * @author sagarip
     */
    private void updateTurnLabelFromGameState(GameStateResponse response) {
        String me = SessionStore.getCurrentUsername(), current = response.getCurrentPlayer();
        myTurn = current != null && current.equals(me);
        if (myTurn) {
            turnLabel.setText("Your turn");
            confirmButton.setDisable(false); rotateButton.setDisable(false); mirrorButton.setDisable(false);
        } else {
            turnLabel.setText("Waiting for " + current);
            confirmButton.setDisable(true); rotateButton.setDisable(true); mirrorButton.setDisable(true);
        }
        if (currentPlayerIndex >= 0 && currentPlayerIndex < PLAYER_COLORS().length)
            turnLabel.setTextFill(PLAYER_COLORS()[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));

        lastKnownRemainingSeconds = response.getRemainingTurnSeconds();
        lastResponseTimestampMs   = System.currentTimeMillis();
        updateTimerLabel(lastKnownRemainingSeconds);
    }

    /**
     * Keeps the local game screen in sync with the server.
     *
     * @author sagarip
     * @author sestreit
     */
    private void startGameStatePolling() {
        String gameId = SessionStore.getCurrentGameId();
        if (gameId == null || gameId.isBlank() || gameStatePolling != null) return;
        int[] lastSeenChatCount = {0};
        gameStatePolling = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (hasPendingPlacement() || activeDragPieceId != null) return;
            String id = SessionStore.getCurrentGameId();
            if (id == null || id.isBlank()) return;
            try {
                renderGameState(new AuthService().getGameState(id));
            } catch (Exception ex) {
                LOGGER.log(Level.FINE, "Could not refresh game state", ex);
            }
            pollChatMessages(lastSeenChatCount);
        }));
        gameStatePolling.setCycleCount(Animation.INDEFINITE);
        gameStatePolling.play();

        timerCountdown = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (lastKnownRemainingSeconds <= 0) return;
            long elapsed = (System.currentTimeMillis() - lastResponseTimestampMs) / 1000;
            long display = Math.max(0, lastKnownRemainingSeconds - elapsed);
            updateTimerLabel(display);
        }));
        timerCountdown.setCycleCount(Animation.INDEFINITE);
        timerCountdown.play();
    }

    @Override
    protected void stopGameStatePolling() {
        if (gameStatePolling != null) { gameStatePolling.stop(); gameStatePolling = null; }
        if (timerCountdown  != null) { timerCountdown.stop();  timerCountdown  = null; }
    }

    /**
     * Converts the pending placement into cells for the server request.
     *
     * @author sagarip
     */
    private List<PlacedCell> buildPendingMoveCells() {
        List<PlacedCell> cells = new ArrayList<>();
        if (!hasPendingPlacement()) return cells;
        boolean[][] grid = resolvedGrid(pendingPieceId);
        if (grid == null) return cells;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[r].length; c++)
                if (grid[r][c]) cells.add(new PlacedCell(pendingAnchorRow + r, pendingAnchorCol + c, localPlayerIndex));
        return cells;
    }

    /**
     * Immutable snapshot of a piece that has been placed on the board,
     * used to redraw placed pieces when the cell size changes.
     *
     * @author juliappl
     */
    private static final class PlacedPiece {
        final String pieceId;
        final int anchorRow, anchorCol, rotation, playerIndex;
        final boolean mirrored;
        PlacedPiece(String pieceId, int anchorRow, int anchorCol, int rotation, int playerIndex, boolean mirrored) {
            this.pieceId = pieceId; this.anchorRow = anchorRow; this.anchorCol = anchorCol;
            this.rotation = rotation; this.playerIndex = playerIndex; this.mirrored = mirrored;
        }
    }
}
