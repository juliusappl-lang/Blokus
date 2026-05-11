package de.blokus.gui.controller;

// @author: juliappl
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.blokus.UiAnimations;
import de.blokus.game.Point;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.PlacedCell;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controller for the Trigon game screen.
 * Handles board rendering, piece placement, rotation, mirroring, drag
 * interaction,
 * leaderboard, chat, and game state synchronisation.
 *
 * @author juliappl
 */
public class TrigonGameScreenController {

    private static final Logger LOGGER = Logger.getLogger(TrigonGameScreenController.class.getName());

    /** Number of rows on the hexagonal board. */
    private static final int BOARD_ROWS = 18;
    /** Number of columns on the hexagonal board (widest row). */
    private static final int BOARD_COLS = 35;
    /** Default triangle cell size used in the piece palette (px). */
    private static final int PALETTE_CELL_SIZE = 26;
    /** Minimum allowed board cell size when scaling. */
    private static final int MIN_CELL_SIZE = 16;
    /** Maximum allowed board cell size when scaling. */
    private static final int MAX_CELL_SIZE = 44;
    /** A piece has 6 distinct rotation steps (60° each). */
    private static final int ROTATION_STEPS = 6;
    /** Height-to-base ratio of an equilateral triangle: √3/2. */
    private static final double TRI_HEIGHT_FACTOR = Math.sqrt(3) / 2.0;

    /** How many valid triangles each board row contains (hex shape). */
    private static final int[] FIELDS_IN_ROWS = {
            19, 21, 23, 25, 27, 29, 31, 33, 35, 35, 33, 31, 29, 27, 25, 23, 21, 19
    };

    /** Board positions (row, col) of the six starting-point markers. */
    private static final int[][] START_POINTS = {
            { 0, 17 }, { 8, 0 }, { 8, 34 }, { 9, 0 }, { 9, 34 }, { 17, 17 }
    };

    /** One colour per player: blue, yellow, red, green. */
    private static final Color[] PLAYER_COLORS = {
            Color.web("#339dff"),
            Color.web("#f0d000"),
            Color.web("#e8304a"),
            Color.web("#2ae88a")
    };

    /** Fill colour for tip-up board cells. */
    private static final Color CELL_COLOR_UP = Color.web("#1e2d4a", 0.88);
    /** Fill colour for tip-down board cells. */
    private static final Color CELL_COLOR_DOWN = Color.web("#16233b", 0.92);
    /** Stroke colour for all board cells. */
    private static final Color CELL_STROKE = Color.web("#4a6080", 0.70);
    /** Stroke width for board cell outlines. */
    private static final double CELL_STROKE_W = 0.9;

    // FXML injected fields

    @FXML
    private StackPane rootPane;
    @FXML
    private ImageView backgroundImage;
    @FXML
    private Pane vignetteLayer;
    @FXML
    private FlowPane piecePalette;
    @FXML
    private ScrollPane piecePaletteScrollPane;
    @FXML
    private Pane boardGrid;
    @FXML
    private StackPane boardHost;
    @FXML
    private Pane ghostLayer;
    @FXML
    private Pane placedPiecesLayer;
    @FXML
    private Pane dragLayer;
    @FXML
    private Label turnLabel;
    @FXML
    private Pane boardBase;

    @FXML
    private Label youScoreLabel;
    @FXML
    private Label bot1ScoreLabel;
    @FXML
    private Label bot2ScoreLabel;
    @FXML
    private Label bot3ScoreLabel;
    @FXML
    private Label youNameLabel;
    @FXML
    private Label bot1NameLabel;
    @FXML
    private Label bot2NameLabel;
    @FXML
    private Label bot3NameLabel;
    @FXML
    private HBox youScoreRow;
    @FXML
    private HBox bot1ScoreRow;
    @FXML
    private HBox bot2ScoreRow;
    @FXML
    private HBox bot3ScoreRow;

    @FXML
    private Button backToLobbyButton;
    @FXML
    private Button endGameButton;
    @FXML
    private Button rotateButton;
    @FXML
    private Button mirrorButton;
    @FXML
    private Button confirmButton;
    @FXML
    private ScrollPane chatScrollPane;
    @FXML
    private VBox chatMessagesBox;
    @FXML
    private TextField chatInputField;
    @FXML
    private Button chatSendButton;

    // State

    /** Which cells are currently occupied by placed pieces. */
    private final boolean[][] occupied = new boolean[BOARD_ROWS][BOARD_COLS];
    /** Which (row, col) positions are inside the hex board shape. */
    private final boolean[][] validCell = new boolean[BOARD_ROWS][BOARD_COLS];
    /** All piece templates, keyed by piece ID. */
    private final Map<String, TrigonPieceShape> pieces = new LinkedHashMap<>();

    /** Current rotation step (0–5) per piece per player. */
    @SuppressWarnings("unchecked")
    private final Map<String, Integer>[] rotations = new HashMap[4];
    /** Mirror state per piece per player. */
    @SuppressWarnings("unchecked")
    private final Map<String, Boolean>[] mirrors = new HashMap[4];
    /** Palette card nodes per player, keyed by piece ID. */
    @SuppressWarnings("unchecked")
    private final Map<String, StackPane>[] paletteNodes = new HashMap[4];

    /** All pieces that have been confirmed and placed on the board. */
    private final List<PlacedPiece> placedPieces = new ArrayList<>();
    /** Cached cells from the last server state sync (used for rescale redraws). */
    private List<PlacedCell> serverCells = null;
    /** All rendered triangle cells on the board grid. */
    private final List<TriangleCell> boardCells = new ArrayList<>();

    /** Decorative hexagon drawn behind the board. */
    private Polygon boardHex;
    /** Clip polygons that confine rendering to the hex outline. */
    private Polygon boardGridClip;
    private Polygon ghostClip;
    private Polygon placedClip;

    /** Piece currently being dragged (null if none). */
    private String activeDragPieceId;
    /** The board cell the cursor is currently hovering over. */
    private TriangleCell hoverCell;
    /** Current board triangle size in pixels. */
    private int currentCellSize = PALETTE_CELL_SIZE;
    /** Index of the player whose turn it is (0–3). */
    private int currentPlayerIndex;
    /** Running scores for each player. */
    private final int[] scores = new int[4];
    /** Last known drag scene coordinates (used after release). */
    private double lastDragSceneX = -1;
    private double lastDragSceneY = -1;

    /** Animation running on the active leaderboard row. */
    private ScaleTransition activeRowPulse;
    /** The row currently being pulsed. */
    private HBox pulsingRow;
    /** The currently visible toast notification label. */
    private Label toastLabel;
    /** The currently running toast animation. */
    private SequentialTransition activeToast;

    /** The piece the player has selected (may differ from drag piece). */
    private String selectedPieceId;
    /** Piece staged for placement but not yet confirmed. */
    private String pendingPieceId;
    /** Anchor row of the pending placement. */
    private int pendingAnchorRow = -1;
    /** Anchor column of the pending placement. */
    private int pendingAnchorCol = -1;

    /** Display names for the four player slots. */
    private String[] playerNames = { "You", "Bot 1", "Bot 2", "Bot 3" };
    /** Whether each player slot is active in this game. */
    private boolean[] activeSlots = { true, true, true, true };

    // Initialisation

    /**
     * Called by JavaFX after all FXML fields have been injected.
     * Sets up all UI components, registers event handlers, and starts the first
     * turn.
     *
     * @author juliappl
     */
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
    }

    /**
     * Binds the background image and vignette overlay to the root pane size
     * so they scale with the window.
     *
     * @author juliappl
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
                rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0),
                mirrors[currentPlayerIndex].getOrDefault(pendingPieceId, false));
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
                    rotations[currentPlayerIndex].getOrDefault(activeDragPieceId, 0),
                    PLAYER_COLORS[currentPlayerIndex],
                    mirrors[currentPlayerIndex].getOrDefault(activeDragPieceId, false));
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
        double availW = hostWidth - (getBoardInsetLeft() + getBoardInsetRight());
        double availH = hostHeight - (getBoardInsetTop() + getBoardInsetBottom());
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
     * Returns the board width in cell-size units (half-column increments).
     *
     * @author juliappl
     */
    private double boardUnitWidthFactor() {
        return (BOARD_COLS + 1) / 2.0;
    }

    /**
     * Returns the board height in cell-size units.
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
        return getBoardInsetLeft() + getBoardInsetRight() + (currentCellSize * (BOARD_COLS + 1) / 2.0);
    }

    /**
     * Returns the total pixel height of the board at the current cell size.
     *
     * @author juliappl
     */
    private double boardPixelHeight() {
        return getBoardInsetTop() + getBoardInsetBottom() + (currentCellSize * TRI_HEIGHT_FACTOR * BOARD_ROWS);
    }

    // Piece palette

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
        refreshPaletteForCurrentPlayer();
        if (piecePalette != null && piecePaletteScrollPane != null) {
            piecePalette.prefWrapLengthProperty().bind(piecePaletteScrollPane.widthProperty().subtract(24));
        }
    }

    /**
     * Replaces the palette contents with the current player's remaining pieces,
     * sorted by piece ID.
     *
     * @author juliappl
     */
    private void refreshPaletteForCurrentPlayer() {
        piecePalette.getChildren().clear();
        List<String> ids = new ArrayList<>(paletteNodes[currentPlayerIndex].keySet());
        ids.sort((a, b) -> {
            try {
                return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
            } catch (NumberFormatException e) {
                return a.compareTo(b);
            }
        });
        for (String id : ids) {
            piecePalette.getChildren().add(paletteNodes[currentPlayerIndex].get(id));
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
        card.getChildren().add(createPiecePreview(piece, 0, PLAYER_COLORS[playerIndex], false));

        card.setOnMousePressed(event -> {
            if (!paletteNodes[currentPlayerIndex].containsKey(piece.id)) {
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

    // Placement logic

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
                rotations[currentPlayerIndex].getOrDefault(pieceId, 0),
                mirrors[currentPlayerIndex].getOrDefault(pieceId, false));

        // The anchor cell must match the piece's tip orientation.
        if (tipUpAt(true, anchorRow, anchorCol) != state.tipUpAtOrigin)
            return false;

        for (Point p : state.points) {
            int r = anchorRow + p.getX();
            int c = anchorCol + p.getY();
            if (!isInsideBoard(r, c) || occupied[r][c])
                return false;
        }
        return true;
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

        int rotation = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
        boolean mirror = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        PlacedPiece placement = new PlacedPiece(pieceId, anchorRow, anchorCol, rotation, currentPlayerIndex, mirror,
                piece.size());
        placedPieces.add(placement);
        applyPlacementToOccupied(placement, true);
        scores[currentPlayerIndex] += placement.points;
        renderPlacedPieces();

        StackPane usedCard = paletteNodes[currentPlayerIndex].remove(pieceId);
        if (usedCard != null)
            piecePalette.getChildren().remove(usedCard);
        if (pieceId.equals(selectedPieceId))
            selectedPieceId = null;
        rotations[currentPlayerIndex].remove(pieceId);
        mirrors[currentPlayerIndex].remove(pieceId);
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
            if (placed)
                turnLabel.setText("Move placed locally");
            return;
        }

        try {
            AuthService authService = new AuthService();
            String prevPendingId = pendingPieceId;
            GameStateResponse response = authService.sendMove(
                    gameId, pendingPieceId, pendingAnchorRow, pendingAnchorCol,
                    rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0),
                    buildPendingMoveCells());
            clearPendingPlacement();
            clearGhostPreview();
            if (response.isMoveAccepted()) {
                StackPane usedCard = paletteNodes[currentPlayerIndex].remove(prevPendingId);
                if (usedCard != null)
                    piecePalette.getChildren().remove(usedCard);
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

    /**
     * Returns {@code true} if a piece has been staged at a valid board position.
     *
     * @author juliappl
     */
    private boolean hasPendingPlacement() {
        return pendingPieceId != null && pendingAnchorRow >= 0 && pendingAnchorCol >= 0;
    }

    /**
     * Clears the pending placement state without confirming or cancelling.
     *
     * @author juliappl
     */
    private void clearPendingPlacement() {
        pendingPieceId = null;
        pendingAnchorRow = -1;
        pendingAnchorCol = -1;
    }

    // Input handling

    /**
     * Registers keyboard (R/M) and global mouse-drag/release handlers on the scene.
     * Listeners are cleaned up when the scene changes.
     *
     * @author juliappl
     */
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
        // Handle scene already set before the listener was added.
        if (rootPane.getScene() != null) {
            rootPane.getScene().addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
            rootPane.getScene().addEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
            rootPane.getScene().addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
        }
    }

    /**
     * Tracks the drag position and updates the ghost preview while the mouse is
     * held.
     *
     * @author juliappl
     */
    private void handleMouseDragged(javafx.scene.input.MouseEvent event) {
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
    private void handleMouseReleased(javafx.scene.input.MouseEvent event) {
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

    /**
     * Handles keyboard shortcuts: R rotates, M mirrors the active or pending piece.
     *
     * @author juliappl
     */
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.R && (hasPendingPlacement() || activeDragPieceId != null)) {
            rotateActiveDragPiece();
            event.consume();
        } else if (event.getCode() == KeyCode.M && (hasPendingPlacement() || activeDragPieceId != null)) {
            mirrorActiveDragPiece();
            event.consume();
        } else if (event.getCode() == KeyCode.ENTER && hasPendingPlacement()) {
            onConfirmButtonClicked();
            event.consume();
        }
    }

    // Rotate / Mirror

    /**
     * Mirror button handler — delegates to {@link #mirrorActiveDragPiece()}.
     *
     * @author juliappl
     */
    @FXML
    private void onMirrorButtonClicked() {
        mirrorActiveDragPiece();
    }

    /**
     * Toggles the mirror state of the active or pending piece.
     * Rolls back if the mirrored orientation doesn't fit at the current position.
     *
     * @author juliappl
     */
    private void mirrorActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null)
            return;

        boolean prevMirror = mirrors[currentPlayerIndex].getOrDefault(pieceId, false);
        mirrors[currentPlayerIndex].put(pieceId, !prevMirror);

        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            if (!canPlace(pendingPieceId, pendingAnchorRow, pendingAnchorCol)) {
                mirrors[currentPlayerIndex].put(pieceId, prevMirror); // roll back
                showToast("Can't mirror here — try a different position");
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                return;
            }
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (pieceId.equals(activeDragPieceId)) {
            if (hoverCell != null) {
                showGhostPreview(pieceId, hoverCell.row, hoverCell.col,
                        canPlace(pieceId, hoverCell.row, hoverCell.col));
            }
        }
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
    private void rotateActiveDragPiece() {
        String pieceId = activeDragPieceId != null ? activeDragPieceId : pendingPieceId;
        if (pieceId == null)
            return;

        int prevRotation = rotations[currentPlayerIndex].getOrDefault(pieceId, 0);
        int nextRotation = Math.floorMod(prevRotation - 1, ROTATION_STEPS);
        rotations[currentPlayerIndex].put(pieceId, nextRotation);

        if (hasPendingPlacement() && pieceId.equals(pendingPieceId)) {
            if (!canPlace(pendingPieceId, pendingAnchorRow, pendingAnchorCol)) {
                rotations[currentPlayerIndex].put(pieceId, prevRotation); // roll back
                showToast("Can't rotate here — try a different position");
                showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
                return;
            }
            showGhostPreview(pendingPieceId, pendingAnchorRow, pendingAnchorCol, true);
        } else if (pieceId.equals(activeDragPieceId)) {
            if (hoverCell != null) {
                showGhostPreview(pieceId, hoverCell.row, hoverCell.col,
                        canPlace(pieceId, hoverCell.row, hoverCell.col));
            }
        }
        if (activeDragPieceId != null && lastDragSceneX >= 0) {
            updateDragLayer(lastDragSceneX, lastDragSceneY);
        }
    }

    /**
     * Rotate button handler — delegates to {@link #rotateActiveDragPiece()}.
     *
     * @author juliappl
     */
    @FXML
    private void onRotateButtonClicked() {
        rotateActiveDragPiece();
    }

    // Ghost preview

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
                rotations[currentPlayerIndex].getOrDefault(pieceId, 0),
                mirrors[currentPlayerIndex].getOrDefault(pieceId, false));

        // Skip if any cell would land outside the board.
        for (Point p : state.points) {
            if (!isInsideBoard(anchorRow + p.getX(), anchorCol + p.getY()))
                return;
        }

        Color pieceColor = PLAYER_COLORS[currentPlayerIndex];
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

        // Draw pieces from local placements.
        for (PlacedPiece pp : placedPieces) {
            TrigonPieceShape piece = pieces.get(pp.pieceId);
            if (piece == null)
                continue;
            TrigonPieceShape state = piece.resolve(pp.rotation, pp.mirrored);
            Color pColor = PLAYER_COLORS[pp.playerIndex];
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

        // Draw cells from the last server sync (used when placedPieces is empty
        // after a server state update, e.g. on rescale).
        if (placedPieces.isEmpty() && serverCells != null) {
            for (PlacedCell cell : serverCells) {
                int r = cell.getRow(), c = cell.getCol(), pi = cell.getPlayerIndex();
                if (!isInsideBoard(r, c))
                    continue;
                boolean tipUp = tipUpAt(true, r, c);
                Polygon block = createTriangle(r, c, currentCellSize, tipUp);
                block.getStyleClass().add("trigon-piece-block");
                Color pColor = PLAYER_COLORS[Math.min(pi, 3)];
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
     * Marks all cells of a placed piece as occupied ({@code true}) or free
     * ({@code false}).
     *
     * @author juliappl
     */
    private void applyPlacementToOccupied(PlacedPiece pp, boolean setOccupied) {
        TrigonPieceShape piece = pieces.get(pp.pieceId);
        if (piece == null)
            return;
        TrigonPieceShape state = piece.resolve(pp.rotation, pp.mirrored);
        for (Point p : state.points) {
            int r = pp.anchorRow + p.getX();
            int c = pp.anchorCol + p.getY();
            if (isInsideBoard(r, c))
                occupied[r][c] = setOccupied;
        }
    }

    // Turn management

    /**
     * Moves to the next player: advances the index, refreshes the palette, and
     * updates all turn-related UI elements.
     *
     * @author juliappl
     */
    private void advanceTurn() {
        int next = currentPlayerIndex;
        int guard = 0;
        do {
            next = (next + 1) % PLAYER_COLORS.length;
            if (++guard > PLAYER_COLORS.length) { next = currentPlayerIndex; break; }
        } while (!activeSlots[next]);
        currentPlayerIndex = next;
        refreshPaletteForCurrentPlayer();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
    }

    /**
     * Updates the turn label text and colour to reflect the current player.
     *
     * @author juliappl
     */
    private void updateTurnLabel() {
        if (turnLabel != null) {
            String name = playerNames[currentPlayerIndex] != null ? playerNames[currentPlayerIndex] : "Player";
            turnLabel.setText(name + " turn");
            turnLabel.setTextFill(PLAYER_COLORS[currentPlayerIndex].deriveColor(0, 1, 1.2, 1));
        }
    }

    /**
     * Highlights the active player's leaderboard row and starts a subtle pulse
     * animation.
     *
     * @author juliappl
     */
    private void updateScoreboardTurnHighlight() {
        HBox[] rows = { youScoreRow, bot1ScoreRow, bot2ScoreRow, bot3ScoreRow };
        for (HBox row : rows)
            if (row != null)
                row.getStyleClass().remove("game-score-row-active");
        if (currentPlayerIndex >= 0 && currentPlayerIndex < rows.length && rows[currentPlayerIndex] != null) {
            HBox activeRow = rows[currentPlayerIndex];
            activeRow.getStyleClass().add("game-score-row-active");
            startPulseOnRow(activeRow);
        } else {
            stopPulse();
        }
    }

    /**
     * Starts a looping scale-pulse animation on the given leaderboard row.
     * Stops any existing pulse first.
     *
     * @author juliappl
     */
    private void startPulseOnRow(HBox row) {
        if (row == null)
            return;
        if (pulsingRow == row && activeRowPulse != null
                && activeRowPulse.getStatus() == Animation.Status.RUNNING)
            return;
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
     * Stops the leaderboard row pulse animation and resets the row scale to 1.
     *
     * @author juliappl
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

    // Leaderboard

    /**
     * Reads player names and active slots from {@link SessionStore} and initialises
     * the leaderboard display.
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

        if (youNameLabel != null)
            youNameLabel.setText(playerNames[0] != null ? playerNames[0] : "You");
        if (bot1NameLabel != null)
            bot1NameLabel.setText(playerNames[1] != null ? playerNames[1] : "Bot 1");
        if (bot2NameLabel != null)
            bot2NameLabel.setText(playerNames[2] != null ? playerNames[2] : "Bot 2");
        if (bot3NameLabel != null)
            bot3NameLabel.setText(playerNames[3] != null ? playerNames[3] : "Bot 3");

        updateLeaderboard();
        updateScoreboardRows();
    }

    /**
     * Shows or hides each player's score row depending on whether the slot is
     * active.
     *
     * @author juliappl
     */
    private void updateScoreboardRows() {
        HBox[] rows = { youScoreRow, bot1ScoreRow, bot2ScoreRow, bot3ScoreRow };
        for (int i = 0; i < rows.length; i++) {
            if (rows[i] == null)
                continue;
            rows[i].setManaged(activeSlots[i]);
            rows[i].setVisible(activeSlots[i]);
        }
    }

    /**
     * Refreshes all score labels from the {@link #scores} array.
     *
     * @author juliappl
     */
    private void updateLeaderboard() {
        if (youScoreLabel != null)
            youScoreLabel.setText(String.valueOf(scores[0]));
        if (bot1ScoreLabel != null)
            bot1ScoreLabel.setText(String.valueOf(scores[1]));
        if (bot2ScoreLabel != null)
            bot2ScoreLabel.setText(String.valueOf(scores[2]));
        if (bot3ScoreLabel != null)
            bot3ScoreLabel.setText(String.valueOf(scores[3]));
    }

    // Chat

    /**
     * Adds the welcome system message to an empty chat box on startup.
     *
     * @author juliappl
     */
    private void setupChat() {
        if (chatMessagesBox != null && chatMessagesBox.getChildren().isEmpty()) {
            Label sysMsg = new Label("System: Welcome to the lobby");
            sysMsg.getStyleClass().add("chat-message");
            chatMessagesBox.getChildren().add(sysMsg);
        }
    }

    /**
     * Appends the user's typed message to the chat box and scrolls to the bottom.
     *
     * @author juliappl
     */
    @FXML
    private void onChatSendClicked() {
        if (chatInputField == null || chatMessagesBox == null)
            return;
        String text = chatInputField.getText().trim();
        if (text.isEmpty())
            return;
        Label msg = new Label("You: " + text);
        msg.getStyleClass().add("chat-message");
        chatMessagesBox.getChildren().add(msg);
        chatInputField.clear();
        Platform.runLater(() -> {
            try {
                if (chatScrollPane != null) {
                    chatScrollPane.setVvalue(1.0);
                }
            } catch (Exception ignored) {
                // Layout errors during scene transitions can safely be ignored.
            }
        });
    }

    // Navigation

    /**
     * Ends the game and navigates to the EndGame screen.
     *
     * @author juliappl
     */
    @FXML
    private void onEndGameClicked() {
        clearDragState();
        stopPulse();
        Stage stage = SceneManager.getStage(rootPane);
        try {
            EndGameController.setFinalScores(playerNames, scores);
            SceneManager.switchTo(stage, "EndGameView.fxml");
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to switch to EndGameView.fxml", e);
        }
    }

    /**
     * Returns to the lobby without ending the game session.
     *
     * @author juliappl
     */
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
                    Stage stage = SceneManager.getStage(rootPane);
                    try {
                        SceneManager.switchTo(stage, "LobbyView.fxml");
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Failed to switch to LobbyView.fxml", e);
                    }
                });
    }

    // Animations & feedback

    /**
     * Plays a short horizontal shake on the board to signal an invalid move
     * attempt.
     *
     * @author juliappl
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
     * Shows a brief fade-in/out toast notification at the bottom of the screen.
     * Any previously active toast is dismissed immediately.
     *
     * @author juliappl
     */
    private void showToast(String message) {
        if (rootPane == null)
            return;
        if (activeToast != null) {
            activeToast.stop();
            activeToast = null;
        }
        if (toastLabel != null)
            rootPane.getChildren().remove(toastLabel);

        toastLabel = new Label(message);
        toastLabel.getStyleClass().add("trigon-toast");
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
                        "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.60),14,0.3,0,3);");
        toastLabel.setMouseTransparent(true);
        StackPane.setAlignment(toastLabel, Pos.BOTTOM_CENTER);
        StackPane.setMargin(toastLabel, new Insets(0, 0, 48, 0));
        toastLabel.setOpacity(0);
        rootPane.getChildren().add(toastLabel);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(180), toastLabel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        PauseTransition hold = new PauseTransition(Duration.millis(1800));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), toastLabel);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        activeToast = new SequentialTransition(fadeIn, hold, fadeOut);
        Label captured = toastLabel;
        activeToast.setOnFinished(e -> rootPane.getChildren().remove(captured));
        activeToast.play();
    }

    // Geometry helpers

    /**
     * Returns the left CSS inset of the board grid pane (0 if unavailable).
     *
     * @author juliappl
     */
    private double getBoardInsetLeft() {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getLeft();
    }

    /**
     * Returns the right CSS inset of the board grid pane (0 if unavailable).
     *
     * @author juliappl
     */
    private double getBoardInsetRight() {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getRight();
    }

    /**
     * Returns the top CSS inset of the board grid pane (0 if unavailable).
     *
     * @author juliappl
     */
    private double getBoardInsetTop() {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getTop();
    }

    /**
     * Returns the bottom CSS inset of the board grid pane (0 if unavailable).
     *
     * @author juliappl
     */
    private double getBoardInsetBottom() {
        return boardGrid == null || boardGrid.getInsets() == null ? 0 : boardGrid.getInsets().getBottom();
    }

    /**
     * Returns {@code true} if (row, col) is inside the board bounds and marked
     * valid.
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

        // Build a clip polygon that follows the actual cell boundary with padding,
        // so every valid edge cell is fully contained and interactive.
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
        double pad = 2.0; // small padding in pixels

        // Walk the left edge top-to-bottom, then the right edge bottom-to-top.
        List<Double> pts = new ArrayList<>();

        // Left edge (top to bottom)
        for (int row = 0; row < BOARD_ROWS; row++) {
            int rowWidth = FIELDS_IN_ROWS[row];
            int offset = (BOARD_COLS - rowWidth) / 2;
            double x = offset * half - pad;
            double y = row * h - pad;
            pts.add(x);
            pts.add(y);
        }
        // Bottom-left corner
        {
            int lastRow = BOARD_ROWS - 1;
            int rowWidth = FIELDS_IN_ROWS[lastRow];
            int offset = (BOARD_COLS - rowWidth) / 2;
            double x = offset * half - pad;
            double y = (lastRow + 1) * h + pad;
            pts.add(x);
            pts.add(y);
        }

        // Right edge (bottom to top)
        for (int row = BOARD_ROWS - 1; row >= 0; row--) {
            int rowWidth = FIELDS_IN_ROWS[row];
            int offset = (BOARD_COLS - rowWidth) / 2;
            double x = (offset + rowWidth) * half + currentCellSize / 2.0 + pad;
            double y = (row + 1) * h + pad;
            pts.add(x);
            pts.add(y);
        }
        // Top-right corner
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
    private void clearDragState() {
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
        for (int row = 0; row < BOARD_ROWS; row++)
            for (int col = 0; col < BOARD_COLS; col++)
                occupied[row][col] = false;

        placedPieces.clear();
        // Cache the server cells so renderPlacedPieces can redraw them on rescale.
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

        // Redraw using the shared renderPlacedPieces method (now handles serverCells).
        renderPlacedPieces();

        clearDragState();
        int newIdx = response.getCurrentPlayerIndex();
        currentPlayerIndex = (newIdx >= 0 && newIdx < 4) ? newIdx : 0;
        updateLeaderboard();
        updateTurnLabel();
        updateScoreboardTurnHighlight();
        refreshPaletteForCurrentPlayer();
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
                rotations[currentPlayerIndex].getOrDefault(pendingPieceId, 0),
                mirrors[currentPlayerIndex].getOrDefault(pendingPieceId, false));
        for (Point p : state.points) {
            cells.add(new PlacedCell(pendingAnchorRow + p.getX(), pendingAnchorCol + p.getY(), currentPlayerIndex));
        }
        return cells;
    }

    // TrigonPieceShape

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

        /** Returns the number of triangles in this piece. @author juliappl */
        int size() {
            return points.size();
        }

        /**
         * Returns a new shape rotated 60° CCW using triangular grid coordinates.
         *
         * @author juliappl
         */
        TrigonPieceShape rotate() {
            List<Point> rotated = new ArrayList<>(points.size());
            for (Point p : points) {
                int r = p.getX(), c = p.getY();
                int absR = r;
                int absC = c + (tipUpAtOrigin ? 0 : 1);

                int rPrime, cPrime;
                if ((absR + absC) % 2 == 0) {
                    rPrime = (absR + absC + 2) / 2;
                    cPrime = (absC - 3 * absR) / 2;
                } else {
                    rPrime = (absR + absC + 1) / 2;
                    cPrime = (absC - 3 * absR + 1) / 2;
                }
                rotated.add(new Point(rPrime, cPrime));
            }
            return normalize(id, rotated, true);
        }

        /**
         * Returns a new shape mirrored across the vertical axis using triangular grid
         * coordinates.
         *
         * @author juliappl
         */
        TrigonPieceShape mirror() {
            List<Point> mirrored = new ArrayList<>(points.size());
            for (Point p : points) {
                int r = p.getX(), c = p.getY();
                int absR = r;
                int absC = c + (tipUpAtOrigin ? 0 : 1);

                int rPrime = absR;
                int cPrime = -absC - 2;

                mirrored.add(new Point(rPrime, cPrime));
            }
            return normalize(id, mirrored, true);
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
         * Shifts all points so min(row) = 0 and min(col) = 0, then corrects
         * tipUpAtOrigin if the shift changed the (row+col) parity of the origin cell.
         *
         * @author juliappl
         */
        private static TrigonPieceShape normalize(String id, List<Point> pts, boolean tipUp) {
            int minRow = Integer.MAX_VALUE, minCol = Integer.MAX_VALUE;
            for (Point p : pts) {
                if (p.getX() < minRow)
                    minRow = p.getX();
                if (p.getY() < minCol)
                    minCol = p.getY();
            }
            List<Point> norm = new ArrayList<>(pts.size());
            for (Point p : pts)
                norm.add(new Point(p.getX() - minRow, p.getY() - minCol));
            // If the shift (minRow + minCol) is odd, the (row+col) parity at origin flips.
            boolean newTipUp = ((minRow + minCol) % 2 != 0) ? !tipUp : tipUp;
            return new TrigonPieceShape(id, norm, newTipUp);
        }
    }

    // Piece registration

    /**
     * Registers all 22 Trigon piece shapes.
     * Coordinates are (row, col) in the piece's local 2D grid.
     * tipUpAtOrigin defines whether the cell at (0,0) is tip-up.
     *
     * @author juliappl
     */
    private void registerPieces() {
        // 1 triangle
        addPiece("101", true, 0, 0);
        // 2 triangles
        addPiece("102", true, 0, 0, 0, 1);
        // 3 triangles
        addPiece("103", true, 0, 0, 0, 1, 0, 2);
        // 4 triangles
        addPiece("104", true, 0, 0, 0, 1, 0, 2, 0, 3);
        addPiece("105", false, 0, 1, 1, 0, 1, 1, 1, 2);
        addPiece("106", true, 0, 2, 1, 0, 1, 1, 1, 2);
        // 5 triangles
        addPiece("107", true, 0, 0, 0, 1, 0, 2, 0, 3, 0, 4);
        addPiece("108", false, 0, 1, 1, 0, 1, 1, 1, 2, 1, 3);
        addPiece("109", true, 0, 0, 0, 2, 1, 0, 1, 1, 1, 2);
        addPiece("110", false, 0, 3, 1, 0, 1, 1, 1, 2, 1, 3);
        // 6 triangles
        addPiece("111", true, 0, 0, 0, 1, 0, 2, 0, 3, 0, 4, 0, 5);
        addPiece("112", false, 0, 1, 1, 0, 1, 1, 1, 2, 1, 3, 1, 4);
        addPiece("113", true, 0, 0, 0, 1, 0, 2, 1, 0, 1, 1, 1, 2);
        addPiece("114", true, 0, 4, 1, 0, 1, 1, 1, 2, 1, 3, 1, 4);
        addPiece("115", true, 0, 2, 1, 0, 1, 1, 1, 2, 1, 3, 1, 4);
        addPiece("116", false, 0, 0, 0, 1, 1, 0, 1, 1, 1, 2, 1, 3);
        addPiece("117", false, 0, 2, 0, 3, 1, 0, 1, 1, 1, 2, 1, 3);
        addPiece("118", true, 0, 1, 0, 2, 1, 0, 1, 1, 1, 2, 1, 3);
        addPiece("119", false, 0, 0, 0, 1, 0, 2, 1, 0, 1, 1, 1, 2);
        addPiece("120", true, 0, 0, 0, 1, 0, 2, 1, 2, 1, 3, 1, 4);
        addPiece("121", false, 0, 3, 0, 4, 1, 0, 1, 1, 1, 2, 1, 3);
        addPiece("122", true, 0, 0, 0, 1, 0, 2, 1, 1, 1, 2, 1, 3);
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

    // Inner data classes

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
}