//@author: lohuber

package de.blokus.gui;

import de.blokus.UiAnimations;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Reusable settings overlay that can be shown on any StackPane.
 * Contains: Sound, Resolution, Display Mode, Theme.
 */
public class SettingsOverlay {

    private static SettingsOverlay instance;

    // ── Persisted state across overlay open/close ──
    private double volume = 70;
    private boolean muted = false;
    private String resolution = "1024 × 768";
    private boolean fullscreen = false;
    private boolean darkMode = true;

    private SettingsOverlay() {}

    public static SettingsOverlay getInstance() {
        if (instance == null) instance = new SettingsOverlay();
        return instance;
    }

    // ═══════════════════════════════════════════════════════
    //  SHOW
    // ═══════════════════════════════════════════════════════

    /**
     * Build and display the settings overlay on top of the given root StackPane.
     */
    public void show(StackPane root) {
        // If already showing, ignore
        if (root.lookup("#settingsBackdrop") != null) return;

        // ── Backdrop ──
        Pane backdrop = new Pane();
        backdrop.setId("settingsBackdrop");
        backdrop.setStyle("-fx-background-color: rgba(239, 246, 248, 0.22)");
        backdrop.prefWidthProperty().bind(root.widthProperty());
        backdrop.prefHeightProperty().bind(root.heightProperty());
        backdrop.setOnMouseClicked(e -> dismiss(root, backdrop));

        // ── Card ──
        VBox card = buildCard(root, backdrop);
        card.setMaxWidth(420);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane.setAlignment(card, Pos.CENTER);

        // ── Animate in ──
        backdrop.setOpacity(0);
        card.setOpacity(0);
        card.setScaleX(0.92);
        card.setScaleY(0.92);

        root.getChildren().addAll(backdrop, card);

        FadeTransition backdropFade = new FadeTransition(Duration.millis(250), backdrop);
        backdropFade.setToValue(1);
        backdropFade.play();

        Timeline cardIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(card.opacityProperty(), 0),
                        new KeyValue(card.scaleXProperty(), 0.92),
                        new KeyValue(card.scaleYProperty(), 0.92)),
                new KeyFrame(Duration.millis(350),
                        new KeyValue(card.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.scaleXProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.scaleYProperty(), 1, Interpolator.EASE_OUT))
        );
        cardIn.play();
    }

    // ═══════════════════════════════════════════════════════
    //  DISMISS
    // ═══════════════════════════════════════════════════════

    private void dismiss(StackPane root, Pane backdrop) {
        // Card is the node after backdrop
        javafx.scene.Node card = null;
        for (javafx.scene.Node n : root.getChildren()) {
            if ("settingsCard".equals(n.getId())) { card = n; break; }
        }

        javafx.scene.Node finalCard = card;

        FadeTransition backdropOut = new FadeTransition(Duration.millis(200), backdrop);
        backdropOut.setToValue(0);

        if (card != null) {
            Timeline cardOut = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(card.opacityProperty(), 1),
                            new KeyValue(card.scaleXProperty(), 1),
                            new KeyValue(card.scaleYProperty(), 1)),
                    new KeyFrame(Duration.millis(200),
                            new KeyValue(card.opacityProperty(), 0, Interpolator.EASE_IN),
                            new KeyValue(card.scaleXProperty(), 0.94, Interpolator.EASE_IN),
                            new KeyValue(card.scaleYProperty(), 0.94, Interpolator.EASE_IN))
            );
            ParallelTransition exit = new ParallelTransition(backdropOut, cardOut);
            exit.setOnFinished(e -> {
                root.getChildren().remove(backdrop);
                root.getChildren().remove(finalCard);
            });
            exit.play();
        } else {
            backdropOut.setOnFinished(e -> root.getChildren().remove(backdrop));
            backdropOut.play();
        }
    }

    // ═══════════════════════════════════════════════════════
    //  BUILD CARD
    // ═══════════════════════════════════════════════════════

    private VBox buildCard(StackPane root, Pane backdrop) {
        VBox card = new VBox(18);
        card.setId("settingsCard");
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(36, 44, 36, 44));
        card.setStyle(
                "-fx-background-color:  rgba(15, 25, 62, 0.93); -fx-background-radius: 24; " +
                "-fx-border-color: #ffffff18; -fx-border-radius: 24; -fx-border-width: 1;");
        card.setEffect(new DropShadow(30, Color.web("#000000", 0.5)));

        // Consume clicks so they don't dismiss via backdrop
        card.setOnMouseClicked(e -> e.consume());

        // ── Title ──
        Label title = new Label("Settings");
        title.setStyle("-fx-text-fill: #ffffffcc; -fx-font-size: 28px; -fx-font-weight: bold;");

        // ── Separator ──
        HBox sep = buildSeparator();

        // ── Sound Section ──
        VBox soundSection = buildSoundSection();

        // ── Resolution Section ──
        VBox resolutionSection = buildResolutionSection(root);

        // ── Theme Section ──
        VBox themeSection = buildThemeSection();

        // ── Back Button ──
        Button backBtn = new Button("← Back");
        backBtn.setPrefWidth(200);
        backBtn.setPrefHeight(44);
        backBtn.setStyle(
                "-fx-background-color: #1a1a3a; -fx-text-fill: #ffffffaa; -fx-font-size: 15px; " +
                "-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; " +
                "-fx-border-color: #ffffff22; -fx-border-width: 1; -fx-cursor: hand;");
        String backNormal = backBtn.getStyle();
        String backHover = "-fx-background-color: #252550; -fx-text-fill: #ffffffdd; -fx-font-size: 15px; " +
                "-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; " +
                "-fx-border-color: #339dff55; -fx-border-width: 1; -fx-cursor: hand;";
        setupBtnHover(backBtn, backNormal, backHover);
        backBtn.setOnAction(e -> dismiss(root, backdrop));

        card.getChildren().addAll(title, sep, soundSection, resolutionSection, themeSection, backBtn);
        return card;
    }

    // ═════════════════════════════════════════════════════���═
    //  SOUND
    // ═══════════════════════════════════════════════════════

    private VBox buildSoundSection() {
        Label header = sectionLabel("Sound");

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button muteBtn = new Button(muted ? "🔇" : "🔊");
        muteBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #ffffffaa; " +
                "-fx-font-size: 22px; -fx-cursor: hand; -fx-padding: 4;");

        Slider volumeSlider = new Slider(0, 100, volume);
        volumeSlider.setPrefWidth(220);
        volumeSlider.setDisable(muted);
        HBox.setHgrow(volumeSlider, Priority.ALWAYS);

        Label volumeLabel = new Label(muted ? "Muted" : ((int) volume) + "%");
        volumeLabel.setStyle("-fx-text-fill: #ffffff66; -fx-font-size: 13px; -fx-min-width: 48;");

        volumeSlider.valueProperty().addListener((obs, o, n) -> {
            volume = n.doubleValue();
            volumeLabel.setText(((int) volume) + "%");
        });

        muteBtn.setOnAction(e -> {
            muted = !muted;
            muteBtn.setText(muted ? "🔇" : "🔊");
            volumeSlider.setDisable(muted);
            volumeLabel.setText(muted ? "Muted" : ((int) volume) + "%");
        });

        row.getChildren().addAll(muteBtn, volumeSlider, volumeLabel);

        VBox section = new VBox(8, header, row);
        return section;
    }

    // ═══════════════════════════════════════════════════════
    //  RESOLUTION
    // ═══════════════════════════════════════════════════════

    private VBox buildResolutionSection(StackPane root) {
        Label header = sectionLabel("Display");

        // Resolution combo
        HBox resRow = new HBox(12);
        resRow.setAlignment(Pos.CENTER_LEFT);

        Label resLabel = new Label("Resolution");
        resLabel.setStyle("-fx-text-fill: #ffffff88; -fx-font-size: 13px;");

        ComboBox<String> resCombo = new ComboBox<>();
        resCombo.getItems().addAll("800 × 600", "1024 × 768", "1280 × 720", "1440 × 900",
                "1600 × 900", "1920 × 1080");
        resCombo.setValue(resolution);
        resCombo.setStyle(
                "-fx-background-color: #ffffff; -fx-text-fill: #ffffffdd; -fx-font-size: 13px; " +
                "-fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: #ffffff15; -fx-border-width: 1;");
        resCombo.valueProperty().addListener((obs, o, n) -> {
            resolution = n;
            applyResolution(root);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        resRow.getChildren().addAll(resLabel, spacer, resCombo);

        // Fullscreen toggle
        HBox fsRow = new HBox(12);
        fsRow.setAlignment(Pos.CENTER_LEFT);

        Label fsLabel = new Label("Display Mode");
        fsLabel.setStyle("-fx-text-fill: #ffffff88; -fx-font-size: 13px;");

        Button windowBtn = new Button("Windowed");
        Button fullBtn = new Button("Fullscreen");
        styleTogglePair(windowBtn, fullBtn, !fullscreen);

        windowBtn.setOnAction(e -> {
            fullscreen = false;
            styleTogglePair(windowBtn, fullBtn, true);
            Stage stage = (Stage) root.getScene().getWindow();
            stage.setFullScreen(false);
        });
        fullBtn.setOnAction(e -> {
            fullscreen = true;
            styleTogglePair(windowBtn, fullBtn, false);
            Stage stage = (Stage) root.getScene().getWindow();
            stage.setFullScreen(true);
        });

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        fsRow.getChildren().addAll(fsLabel, spacer2, windowBtn, fullBtn);

        VBox section = new VBox(10, header, resRow, fsRow);
        return section;
    }

    private void applyResolution(StackPane root) {
        Stage stage = (Stage) root.getScene().getWindow();
        String[] parts = resolution.split(" × ");
        if (parts.length == 2) {
            try {
                stage.setWidth(Double.parseDouble(parts[0]));
                stage.setHeight(Double.parseDouble(parts[1]));
                stage.centerOnScreen();
            } catch (NumberFormatException ignored) {}
        }
    }

    // ═══════════════════════════════════════════════════════
    //  THEME
    // ═══════════════════════════════════════════════════════

    private VBox buildThemeSection() {
        Label header = sectionLabel("Theme");

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER);

      VBox theme1Box = createThemeOption("BackGround.png", "Theme 1");
        VBox theme2Box = createThemeOption("BackGround.png", "Theme 2");
       VBox theme3Box = createThemeOption("BackGround.png", "Theme 3");

        row.getChildren().addAll(theme1Box, theme2Box, theme3Box);
       
        VBox section = new VBox(8, header, row);
        return section;
    }
  

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    private final ToggleGroup themeGroup = new ToggleGroup();

    private VBox createThemeOption(String imagePath, String buttonText) {
    java.io.InputStream is = getClass().getResourceAsStream("/de/blokus/images/" + imagePath);
    ImageView preview;
    if (is != null) {
        preview = new ImageView(new Image(is));
    } else {
        System.err.println("Missing image resource: /de/blokus/images/" + imagePath);
        preview = new ImageView();
    }
    preview.setFitWidth(90);
    preview.setFitHeight(60);
    preview.setPreserveRatio(false);

    ToggleButton  selectBtn = new ToggleButton (buttonText);
    selectBtn.setToggleGroup(themeGroup);
    selectBtn.getStyleClass().add("theme-select-btn");
    UiAnimations.setupButtonHoverAnimation(selectBtn);
    selectBtn.setOnAction(e -> {
        System.out.println(buttonText + " ausgewählt");
    });

    VBox box = new VBox(8, preview, selectBtn);
    box.setAlignment(Pos.CENTER);

    return box;
}

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #ffffff99; -fx-font-size: 14px; -fx-font-weight: bold;");
        return l;
    }

    private HBox buildSeparator() {
        HBox sep = new HBox(0);
        sep.setAlignment(Pos.CENTER);
        sep.getChildren().addAll(
                colorBar(30, 1, "#ffffff15"),
                colorBar(10, 2, "#339dff"),
                colorBar(40, 1, "#ffffff10"),
                colorBar(10, 2, "#f0d000"),
                colorBar(40, 1, "#ffffff10"),
                colorBar(10, 2, "#e8304a"),
                colorBar(40, 1, "#ffffff10"),
                colorBar(10, 2, "#2ae88a"),
                colorBar(30, 1, "#ffffff15")
        );
        return sep;
    }

    private Rectangle colorBar(double width, double height, String color) {
        Rectangle r = new Rectangle(width, height);
        r.setFill(Color.web(color));
        r.setArcWidth(1);
        r.setArcHeight(1);
        if (height == 2) r.setOpacity(0.7);
        return r;
    }

    private void styleTogglePair(Button left, Button right, boolean leftActive) {
        String active =
                "-fx-background-color: #339dff33; -fx-text-fill: #339dff; -fx-font-size: 12px; " +
                "-fx-font-weight: bold; -fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-border-color: #339dff55; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 6 14;";
        String inactive =
                "-fx-background-color: transparent; -fx-text-fill: #ffffff44; -fx-font-size: 12px; " +
                "-fx-font-weight: bold; -fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-border-color: #ffffff22; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 6 14;";
        left.setStyle(leftActive ? active : inactive);
        right.setStyle(leftActive ? inactive : active);
    }

    private void setupBtnHover(Button btn, String normalStyle, String hoverStyle) {
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(150), btn);
        scaleUp.setToX(1.03);
        scaleUp.setToY(1.03);
        scaleUp.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(150), btn);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);
        scaleDown.setInterpolator(Interpolator.EASE_OUT);

        btn.setOnMouseEntered(e -> { scaleUp.playFromStart(); btn.setStyle(hoverStyle); });
        btn.setOnMouseExited(e -> { scaleDown.playFromStart(); btn.setStyle(normalStyle); });
    }
}

