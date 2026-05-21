package de.blokus.gui;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Overlay that shows the Blokus rulebook as a slide-by-slide card.
 * Supports keyboard navigation (←/→) and scroll-wheel zoom.
 *
 * @author sdyulger
 */
public class RulesOverlay {

    private static RulesOverlay instance;

    private static final double MIN_ZOOM  = 0.7;
    private static final double MAX_ZOOM  = 1.6;
    private static final double ZOOM_STEP = 0.15;

    private static final String ICON_BTN_NORMAL =
        "-fx-background-color: rgba(255,255,255,0.12); -fx-text-fill: #ffffffcc; " +
        "-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 8; " +
        "-fx-border-radius: 8; -fx-border-color: rgba(255,255,255,0.22); " +
        "-fx-border-width: 1; -fx-cursor: hand; -fx-padding: 4 10;";
    private static final String ICON_BTN_HOVER =
        "-fx-background-color: rgba(255,255,255,0.22); -fx-text-fill: #ffffff; " +
        "-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 8; " +
        "-fx-border-radius: 8; -fx-border-color: rgba(255,255,255,0.4); " +
        "-fx-border-width: 1; -fx-cursor: hand; -fx-padding: 4 10;";
    private static final String NAV_BTN_NORMAL =
        "-fx-background-color: #1a1a3a; -fx-text-fill: #ffffffaa; -fx-font-size: 15px; " +
        "-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; " +
        "-fx-border-color: #ffffff22; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 8 22;";
    private static final String NAV_BTN_HOVER =
        "-fx-background-color: #252550; -fx-text-fill: #ffffffdd; -fx-font-size: 15px; " +
        "-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; " +
        "-fx-border-color: #339dff55; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 8 22;";

    private static final String[] TITLES = {
        "Welcome to Blokus", "Your Pieces", "Starting the Game", "The Core Rule",
        "Opponent Pieces", "Taking Turns", "Ending the Game", "Scoring Your Game",
        "Strategy Tips", "Blokus Duo", "Blokus Trigon", "Blokus Junior", "Ready to Play?"
    };

    private static final String[] SUBTITLES = {
        "Simple Rules, Endless Strategy", "21 Unique Shapes", "Corner Coverage Required",
        "Corner-to-Corner Only", "No Side Restrictions", null, null,
        "Classic/Duo/Junior: Basic Scoring | Trigon: Advanced Scoring", null, "The Head-to-Head Challenge",
        "A New Dimension", "The Strategy Game for Kids", "Good Luck!"
    };

    private static final String[][] BULLETS = {
        {"The objective is to fit as many of your squares on the board as possible.",
         "Classic Blokus is played by 2 to 4 players.",
         "It is easy to learn but offers deep strategic potential for experts."},
        {"Each player receives a set of 21 pieces in their chosen color.",
         "The set includes pieces ranging from a single square to shapes made of five squares.",
         "Every piece in the set is a different unique shape."},
        {"The first piece played by each player must cover a corner square on the board.",
         "Play proceeds clockwise around the board."},
        {"Every new piece must touch at least one other piece of the same color, but only at the corners.",
         "Pieces of the same color can never touch along a side or flat edge."},
        {"There are no restrictions on how pieces of different colors may contact each other.",
         "Your pieces can touch an opponent's piece along a side or edge without penalty."},
        {"Players lay down one piece at a time.",
         "Once a piece is placed, it cannot be moved for the rest of the game.",
         "If you cannot place a piece according to the rules, you must pass your turn."},
        {"The game ends when no more pieces can be placed by any player.",
         "This includes players who have successfully placed all their pieces."},
        {"Basic Scoring (Classic, Duo, Junior): Count the unit squares in your remaining pieces; the player with the lowest number wins.",
        "Advanced Scoring (Trigon only): Each remaining square counts as -1 point.",
        "In Trigon, a player earns +15 points for placing all pieces.",
        "In Trigon, earn +5 bonus points if your last piece placed was the smallest piece."},
        {"Place your largest pieces early while there is still plenty of open space.",
         "Always keep at least one 'escape route' or open corner to avoid being boxed in.",
         "Watch your opponent's remaining pieces to anticipate and block their moves."},
        {"Specifically designed for two players on a smaller board with 196 squares.",
         "Uses 42 pieces total: 21 black and 21 white.",
         "Pieces are placed starting from two designated points marked with a circle."},
        {"Features triangular pieces and a hexagonal board with 486 spaces.",
         "Each player has 22 unique pieces made of unit triangles.",
         "First pieces must cover starting points marked with a triangle symbol.",
         "The same core rule applies: pieces of the same color must touch at corners, not sides."},
        {"Designed for kids ages 5+ with a simplified set of shapes.",
         "Includes two sets of 24 pieces in orange and green.",
         "Players start by covering one of the two circular starting points.",
         "Comes with double-sided Mini-Game Mats to help teach placement."},
        {"Occupy the maximum amount of space in every direction.",
         "Block your opponents whenever possible to secure victory.",
         "One Rule, Endless Possibilities!"}
    };

    private int    currentSlide = 0;
    private double zoomLevel    = 1.0;
    private VBox   contentCard;

    /**
     * @author sdyulger
     */
    private RulesOverlay() {}

    /**
     * Returns the singleton instance of this overlay.
     *
     * @author sdyulger
     */
    public static RulesOverlay getInstance() {
        if (instance == null) instance = new RulesOverlay();
        return instance;
    }

    /**
     * Shows the rules overlay on top of the given root pane.
     *
     * @author sdyulger
     */
    public void show(StackPane root) {
        if (root.lookup("#rulesBackdrop") != null) return;

        currentSlide = 0;
        zoomLevel    = 1.0;

        Pane backdrop = new Pane();
        backdrop.setId("rulesBackdrop");
        backdrop.setStyle("-fx-background-color: rgba(0,0,10,0.45)");
        backdrop.prefWidthProperty().bind(root.widthProperty());
        backdrop.prefHeightProperty().bind(root.heightProperty());

        contentCard = buildCard(root, backdrop);
        StackPane.setAlignment(contentCard, Pos.CENTER);
        contentCard.setOpacity(0);
        contentCard.setScaleX(0.92);
        contentCard.setScaleY(0.92);
        backdrop.setOpacity(0);

        root.getChildren().addAll(backdrop, contentCard);

        root.setFocusTraversable(true);
        root.requestFocus();
        root.setOnKeyPressed(e -> {
            if (root.lookup("#rulesBackdrop") == null) return;
            if      (e.getCode() == KeyCode.RIGHT  || e.getCode() == KeyCode.D)      navigate(1);
            else if (e.getCode() == KeyCode.LEFT   || e.getCode() == KeyCode.A)      navigate(-1);
            else if (e.getCode() == KeyCode.PLUS   || e.getCode() == KeyCode.EQUALS) zoom(ZOOM_STEP);
            else if (e.getCode() == KeyCode.MINUS)                                   zoom(-ZOOM_STEP);
            else if (e.getCode() == KeyCode.ESCAPE)                                  dismiss(root, backdrop);
        });
        root.setOnScroll(e -> {
            if (root.lookup("#rulesBackdrop") == null) return;
            zoom(e.getDeltaY() > 0 ? ZOOM_STEP : -ZOOM_STEP);
        });

        FadeTransition backdropIn = new FadeTransition(Duration.millis(250), backdrop);
        backdropIn.setToValue(1);
        backdropIn.play();
        new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(contentCard.opacityProperty(), 0),
                new KeyValue(contentCard.scaleXProperty(), 0.92),
                new KeyValue(contentCard.scaleYProperty(), 0.92)),
            new KeyFrame(Duration.millis(350),
                new KeyValue(contentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(contentCard.scaleXProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(contentCard.scaleYProperty(), 1, Interpolator.EASE_OUT))
        ).play();
    }

    /**
     * Fades the overlay out and removes it from the root pane.
     *
     * @author sdyulger
     */
    private void dismiss(StackPane root, Pane backdrop) {
        root.setOnKeyPressed(null);
        root.setOnScroll(null);

        FadeTransition fadeBackdrop = new FadeTransition(Duration.millis(200), backdrop);
        fadeBackdrop.setToValue(0);

        if (contentCard == null) {
            fadeBackdrop.setOnFinished(e -> root.getChildren().remove(backdrop));
            fadeBackdrop.play();
            return;
        }

        VBox card = contentCard;
        Timeline cardOut = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(card.opacityProperty(), 1),
                new KeyValue(card.scaleXProperty(), card.getScaleX()),
                new KeyValue(card.scaleYProperty(), card.getScaleY())),
            new KeyFrame(Duration.millis(200),
                new KeyValue(card.opacityProperty(), 0, Interpolator.EASE_IN),
                new KeyValue(card.scaleXProperty(), card.getScaleX() * 0.94, Interpolator.EASE_IN),
                new KeyValue(card.scaleYProperty(), card.getScaleY() * 0.94, Interpolator.EASE_IN))
        );
        ParallelTransition exit = new ParallelTransition(fadeBackdrop, cardOut);
        exit.setOnFinished(e -> root.getChildren().removeAll(backdrop, card));
        exit.play();
    }

    /**
     * Builds the main card with header, separator, slide area and nav row.
     *
     * @author sdyulger
     */
    private VBox buildCard(StackPane root, Pane backdrop) {
        VBox card = new VBox(20);
        card.setId("rulesCard");
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(40, 56, 36, 56));
        card.setMaxWidth(680);
        card.setMinWidth(480);
        card.setMaxHeight(600);
        card.setStyle(
            "-fx-background-color: rgba(30,35,60,0.92); -fx-background-radius: 24; " +
            "-fx-border-color: rgba(255,255,255,0.22); -fx-border-radius: 24; -fx-border-width: 1;");
        card.setEffect(new DropShadow(50, Color.web("#000000", 0.8)));
        card.setOnMouseClicked(e -> e.consume());

        VBox slideArea = new VBox(14);
        slideArea.setId("rulesSlideArea");
        slideArea.setAlignment(Pos.TOP_LEFT);
        slideArea.setPadding(new Insets(4, 0, 4, 0));
        VBox.setVgrow(slideArea, Priority.ALWAYS);
        populateSlide(slideArea, currentSlide);

        card.getChildren().addAll(buildHeaderRow(root, backdrop), buildSeparator(), slideArea, buildNavRow());
        return card;
    }

    /**
     * Builds the header row with the title on the left and zoom buttons, counter
     * and close button on the right.
     *
     * @author sdyulger
     */
    private HBox buildHeaderRow(StackPane root, Pane backdrop) {
        Label title = new Label("Blokus Rules");
        title.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 26px; -fx-font-weight: bold;");

        Label counter = new Label(slideCounter());
        counter.setId("rulesCounter");
        counter.setStyle("-fx-text-fill: #ffffffaa; -fx-font-size: 13px; -fx-min-width: 46; -fx-alignment: center;");

        Button closeBtn = iconButton("✕");
        closeBtn.setOnAction(e -> dismiss(root, backdrop));

        Button zoomOut = iconButton("−");
        zoomOut.setOnAction(e -> zoom(-ZOOM_STEP));
        Button zoomIn = iconButton("+");
        zoomIn.setOnAction(e -> zoom(ZOOM_STEP));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(8, title, spacer, zoomOut, zoomIn, counter, closeBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Clears and repopulates the slide area for the given slide index.
     *
     * @author sdyulger
     */
    private void populateSlide(VBox area, int index) {
        area.getChildren().clear();

        Label slideTitle = new Label(TITLES[index]);
        slideTitle.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 22px; -fx-font-weight: bold;");
        slideTitle.setWrapText(true);
        area.getChildren().add(slideTitle);

        if (SUBTITLES[index] != null) {
            Label sub = new Label(SUBTITLES[index]);
            sub.setStyle("-fx-text-fill: #66c2ff; -fx-font-size: 14px; -fx-font-weight: bold;");
            sub.setWrapText(true);
            area.getChildren().add(sub);
        }

        Node visual = buildVisualForSlide(index);
        if (visual != null) area.getChildren().add(visual);

        for (String bullet : BULLETS[index]) {
            Rectangle dot = new Rectangle(6, 6, Color.web("#339dff"));
            dot.setArcWidth(2);
            dot.setArcHeight(2);
            StackPane dotWrap = new StackPane(dot);
            dotWrap.setMinWidth(14);
            dotWrap.setPadding(new Insets(6, 0, 0, 4));

            Label text = new Label(bullet);
            text.setStyle("-fx-text-fill: #e8eeff; -fx-font-size: 14px;");
            text.setWrapText(true);
            HBox.setHgrow(text, Priority.ALWAYS);

            HBox row = new HBox(10, dotWrap, text);
            row.setAlignment(Pos.TOP_LEFT);
            area.getChildren().add(row);
        }
    }

    /**
     * Returns a slide-specific visual node, or null if the slide has none.
     *
     * @author sdyulger
     */
    private Node buildVisualForSlide(int index) {
        switch (index) {
            case 2:  return captionedGrid(buildGrid("#2ae88a", 0,0, 0,1, 1,0),
                         "First piece must cover your corner");
            case 3: {
                GridPane piece1 = buildGrid("#339dff", 0,0, 1,0, 0,1);
                GridPane piece2 = buildGrid("#339dff", 0,0, 1,0, 1,1);
                javafx.scene.layout.Pane cornerPane = new javafx.scene.layout.Pane();
                cornerPane.setPrefSize(120, 90);
                piece1.setLayoutX(0); piece1.setLayoutY(0);
                piece2.setLayoutX(48); piece2.setLayoutY(24);
                cornerPane.getChildren().addAll(piece1, piece2);
                Label validLbl = new Label("✓ Corner touch");
                validLbl.setStyle("-fx-text-fill: #2ae88a; -fx-font-size: 12px; -fx-font-weight: bold;");
                VBox validBox = new VBox(5, cornerPane, validLbl);
                validBox.setAlignment(Pos.CENTER);
                GridPane edgePiece = buildGrid("#339dff", 0,0, 1,0, 0,1, 1,1);
                Label invalidLbl = new Label("✗ Edge touch");
                invalidLbl.setStyle("-fx-text-fill: #e8304a; -fx-font-size: 12px; -fx-font-weight: bold;");
                VBox invalidBox = new VBox(5, edgePiece, invalidLbl);
                invalidBox.setAlignment(Pos.CENTER);
                HBox row = new HBox(32, validBox, invalidBox);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8, 0, 8, 0));
                return row;
            }
            case 4:  return captionedGrid(buildGrid2("#2ae88a", new int[]{0,0, 0,1, 0,2}, "#a855f7", new int[]{1,0, 1,1}),
                         "Different colors may share sides — allowed");
            case 7:  return buildScoringVisual();
            case 10: return validInvalidPair(
                         buildGrid("#f0d000", 0,0, 1,1), "✓ Vertex only",
                         buildGrid("#f0d000", 0,0, 1,0), "✗ Shared side");
            default: return null;
        }
    }

    /**
     * Builds a GridPane of same-colored cells at the given (col, row) pairs.
     * Empty cells are auto-filled to complete the bounding box.
     *
     * @author sdyulger
     */
    private GridPane buildGrid(String hex, int... colRowPairs) {
        GridPane g = new GridPane();
        g.setHgap(2);
        g.setVgap(2);
        java.util.Set<String> filled = new java.util.HashSet<>();
        int maxC = 0, maxR = 0;
        for (int i = 0; i < colRowPairs.length; i += 2) {
            maxC = Math.max(maxC, colRowPairs[i]);
            maxR = Math.max(maxR, colRowPairs[i + 1]);
            filled.add(colRowPairs[i] + "," + colRowPairs[i + 1]);
        }
        for (int r = 0; r <= maxR; r++)
            for (int c = 0; c <= maxC; c++)
                g.add(filled.contains(c + "," + r) ? coloredCell(hex, 0.9) : emptyCell(), c, r);
        return g;
    }

    /**
     * Builds a two-color grid with hex1 cells at c1Pairs positions and hex2 cells at c2Pairs positions.
     *
     * @author sdyulger
     */
    private GridPane buildGrid2(String hex1, int[] c1Pairs, String hex2, int[] c2Pairs) {
        GridPane g = new GridPane();
        g.setHgap(2);
        g.setVgap(2);
        java.util.Map<String, String> cells = new java.util.LinkedHashMap<>();
        for (int i = 0; i < c1Pairs.length; i += 2) cells.put(c1Pairs[i] + "," + c1Pairs[i+1], hex1);
        for (int i = 0; i < c2Pairs.length; i += 2) cells.put(c2Pairs[i] + "," + c2Pairs[i+1], hex2);
        int maxC = 0, maxR = 0;
        for (String k : cells.keySet()) {
            String[] p = k.split(",");
            maxC = Math.max(maxC, Integer.parseInt(p[0]));
            maxR = Math.max(maxR, Integer.parseInt(p[1]));
        }
        for (int r = 0; r <= maxR; r++)
            for (int c = 0; c <= maxC; c++) {
                String key = c + "," + r;
                g.add(cells.containsKey(key) ? coloredCell(cells.get(key), 0.9) : emptyCell(), c, r);
            }
        return g;
    }

    /**
     * Wraps a grid with a small caption label underneath.
     *
     * @author sdyulger
     */
    private HBox captionedGrid(GridPane grid, String caption) {
        Label lbl = new Label(caption);
        lbl.setStyle("-fx-text-fill: #aaaacc; -fx-font-size: 12px;");
        VBox box = new VBox(6, grid, lbl);
        box.setAlignment(Pos.CENTER_LEFT);
        HBox wrap = new HBox(box);
        wrap.setPadding(new Insets(6, 0, 6, 0));
        return wrap;
    }

    /**
     * Returns a side-by-side valid and invalid grid pair with colored labels.
     *
     * @author sdyulger
     */
    private HBox validInvalidPair(GridPane left, String leftLabel, GridPane right, String rightLabel) {
        HBox row = new HBox(32, labeledGrid(left, leftLabel, "#2ae88a"), labeledGrid(right, rightLabel, "#e8304a"));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));
        return row;
    }

    /**
     * Returns a VBox containing a grid with a colored label beneath it.
     *
     * @author sdyulger
     */
    private VBox labeledGrid(GridPane grid, String label, String color) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        VBox box = new VBox(5, grid, lbl);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /**
     * Builds the score pills visual for the scoring slide.
     *
     * @author sdyulger
     */
    private HBox buildScoringVisual() {
        HBox row = new HBox(16, scorePill("+15", "All placed", "#2ae88a"),
                                scorePill("+5",  "+ 1-square last", "#f0d000"),
                                scorePill("−1",  "Each unused □", "#e8304a"));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6, 0, 6, 0));
        return row;
    }

    /**
     * Builds a single colored score pill with a value label and a description label.
     *
     * @author sdyulger
     */
    private VBox scorePill(String value, String label, String color) {
        Label val = new Label(value);
        val.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #aaaacc; -fx-font-size: 11px;");
        lbl.setWrapText(true);
        lbl.setMaxWidth(80);
        VBox box = new VBox(2, val, lbl);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(8, 12, 8, 12));
        box.setStyle("-fx-background-color: rgba(255,255,255,0.07); -fx-background-radius: 10; " +
                     "-fx-border-color: " + color + "55; -fx-border-radius: 10; -fx-border-width: 1;");
        return box;
    }

    /**
     * Builds the bottom navigation row with Prev and Next buttons.
     *
     * @author sdyulger
     */
    private HBox buildNavRow() {
        Button prev = navButton("← Prev");
        prev.setId("rulesPrevBtn");
        prev.setDisable(currentSlide == 0);
        prev.setOnAction(e -> navigate(-1));

        Button next = navButton(isLastSlide() ? "Done ✓" : "Next →");
        next.setId("rulesNextBtn");
        next.setOnAction(e -> {
            if (isLastSlide()) {
                StackPane root = (StackPane) contentCard.getParent();
                dismiss(root, (Pane) root.lookup("#rulesBackdrop"));
            } else {
                navigate(1);
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(12, prev, spacer, next);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(4, 0, 0, 0));
        return row;
    }

    /**
     * Fades to the next or previous slide with a cross-fade animation.
     *
     * @author sdyulger
     */
    private void navigate(int delta) {
        int next = currentSlide + delta;
        if (next < 0 || next >= TITLES.length) return;

        VBox slideArea = (VBox) contentCard.lookup("#rulesSlideArea");
        if (slideArea == null) return;

        FadeTransition out = new FadeTransition(Duration.millis(120), slideArea);
        out.setToValue(0);
        out.setOnFinished(e -> {
            currentSlide = next;
            populateSlide(slideArea, currentSlide);
            ((Label) contentCard.lookup("#rulesCounter")).setText(slideCounter());
            Button prevBtn = (Button) contentCard.lookup("#rulesPrevBtn");
            Button nextBtn = (Button) contentCard.lookup("#rulesNextBtn");
            prevBtn.setDisable(currentSlide == 0);
            nextBtn.setText(isLastSlide() ? "Done ✓" : "Next →");

            FadeTransition in = new FadeTransition(Duration.millis(180), slideArea);
            in.setFromValue(0);
            in.setToValue(1);
            in.play();
        });
        out.play();
    }

    /**
     * Scales the card within the defined min and max zoom range.
     *
     * @author sdyulger
     */
    private void zoom(double delta) {
        zoomLevel = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoomLevel + delta));
        ScaleTransition st = new ScaleTransition(Duration.millis(150), contentCard);
        st.setToX(zoomLevel);
        st.setToY(zoomLevel);
        st.setInterpolator(Interpolator.EASE_OUT);
        st.play();
    }

    /**
     * @author sdyulger
     */
    private boolean isLastSlide() { return currentSlide == TITLES.length - 1; }

    /**
     * @author sdyulger
     */
    private String slideCounter() { return (currentSlide + 1) + " / " + TITLES.length; }

    /**
     * @author sdyulger
     */
    private Button iconButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(ICON_BTN_NORMAL);
        btn.setOnMouseEntered(e -> btn.setStyle(ICON_BTN_HOVER));
        btn.setOnMouseExited(e  -> btn.setStyle(ICON_BTN_NORMAL));
        return btn;
    }

    /**
     * @author sdyulger
     */
    private Button navButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(NAV_BTN_NORMAL);
        btn.setOnMouseEntered(e -> btn.setStyle(NAV_BTN_HOVER));
        btn.setOnMouseExited(e  -> btn.setStyle(NAV_BTN_NORMAL));
        return btn;
    }

    /**
     * @author sdyulger
     */
    private Rectangle coloredCell(String hex, double opacity) {
        Rectangle r = new Rectangle(22, 22, Color.web(hex, opacity));
        r.setArcWidth(4);
        r.setArcHeight(4);
        return r;
    }

    /**
     * @author sdyulger
     */
    private Rectangle emptyCell() {
        return coloredCell("#ffffff", 0.14);
    }

    /**
     * @author sdyulger
     */
    private Rectangle colorBar(double width, double height, String color) {
        Rectangle r = new Rectangle(width, height, Color.web(color));
        r.setArcWidth(1);
        r.setArcHeight(1);
        if (height == 2) r.setOpacity(0.7);
        return r;
    }

    /**
     * Builds the decorative colored separator bar shown between the header and slide content.
     *
     * @author sdyulger
     */
    private HBox buildSeparator() {
        HBox sep = new HBox(0,
            colorBar(30, 1, "#ffffff15"), colorBar(10, 2, "#339dff"),
            colorBar(40, 1, "#ffffff10"), colorBar(10, 2, "#f0d000"),
            colorBar(40, 1, "#ffffff10"), colorBar(10, 2, "#e8304a"),
            colorBar(40, 1, "#ffffff10"), colorBar(10, 2, "#2ae88a"),
            colorBar(30, 1, "#ffffff15"));
        sep.setAlignment(Pos.CENTER);
        return sep;
    }
}