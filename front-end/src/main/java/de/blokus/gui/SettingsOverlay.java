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

    private double volume = SoundManager.getInstance().getMasterVolume();
    private boolean muted = SoundManager.getInstance().isMuted();
    private String resolution = "1024 × 768";
    private boolean fullscreen = false;

    private SettingsOverlay() {}

    public static SettingsOverlay getInstance() {
        if (instance == null) instance = new SettingsOverlay();
        return instance;
    }

    /** Displays settings overlay popup. */
    public void show(StackPane root) {
        if (root.lookup("#settingsBackdrop") != null) return;


        Pane backdrop = new Pane();
        backdrop.setId("settingsBackdrop");
        backdrop.setStyle("-fx-background-color: rgba(0, 0, 10, 0.6)");
        backdrop.prefWidthProperty().bind(root.widthProperty());
        backdrop.prefHeightProperty().bind(root.heightProperty());
        backdrop.setOnMouseClicked(e -> dismiss(root, backdrop));

        VBox card = buildCard(root, backdrop);
        card.setMaxWidth(620);
        card.setMaxHeight(600);
        StackPane.setAlignment(card, Pos.CENTER);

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


    /** Closes overlay with fade-out animation. */
    private void dismiss(StackPane root, Pane backdrop) {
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


    /** Builds card UI with all settings sections. */
    private VBox buildCard(StackPane root, Pane backdrop) {
        VBox card = new VBox(28);
        card.setId("settingsCard");
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(48, 56, 48, 56));
        card.setStyle(
                "-fx-background-color: rgba(10, 10, 20, 0.55); " +
                        "-fx-background-radius: 24; " +
                        "-fx-border-color: rgba(255,255,255,0.12); " +
                        "-fx-border-radius: 24; " +
                        "-fx-border-width: 1;"
        );
        card.setEffect(new DropShadow(50, Color.web("#000000", 0.75)));

        card.setOnMouseClicked(e -> e.consume());

        Label title = new Label("Settings");
        title.setStyle("-fx-text-fill: #ffffffcc; -fx-font-size: 32px; -fx-font-weight: bold;");

        HBox sep = buildSeparator();

        VBox soundSection = buildSoundSection();

        VBox resolutionSection = buildResolutionSection(root);


        Button backBtn = new Button("← Back");
        backBtn.setPrefWidth(200);
        backBtn.setPrefHeight(44);
        backBtn.setStyle(
                "-fx-background-color: #1a1a3a; -fx-text-fill: #ffffffaa; -fx-font-size: 17px; " +
                "-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; " +
                "-fx-border-color: #ffffff22; -fx-border-width: 1; -fx-cursor: hand;");
        String backNormal = backBtn.getStyle();
        String backHover = "-fx-background-color: #252550; -fx-text-fill: #ffffffdd; -fx-font-size: 15px; " +
                "-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; " +
                "-fx-border-color: #339dff55; -fx-border-width: 1; -fx-cursor: hand;";
        setupBtnHover(backBtn, backNormal, backHover);
        backBtn.setOnAction(e -> dismiss(root, backdrop));

        card.getChildren().addAll(title, sep, soundSection, buildSectionDivider(), resolutionSection, buildSectionDivider(), backBtn);
        return card;
    }


    /** Creates sound settings section with master and sub-sliders. */
    private VBox buildSoundSection() {
        Label header = sectionLabel("Sound");

        HBox masterRow = new HBox(12);
        masterRow.setAlignment(Pos.CENTER_LEFT);

        Button muteBtn = new Button(muted ? "🔇" : "🔊");
        muteBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #ffffffaa; " +
                        "-fx-font-size: 24px; -fx-cursor: hand; -fx-padding: 4;");

        Label masterTitle = new Label("Master");
        masterTitle.setStyle("-fx-text-fill: #ffffffcc; -fx-font-size: 14px; -fx-font-weight: bold; -fx-min-width: 58;");

        Slider masterSlider = new Slider(0, 100, volume);
        masterSlider.setMinWidth(0);
        masterSlider.setPrefWidth(200);
        HBox.setHgrow(masterSlider, Priority.ALWAYS);

        Label masterLabel = new Label(muted ? "Muted" : ((int) volume) + "%");
        masterLabel.setStyle("-fx-text-fill: #ffffff88; -fx-font-size: 14px");
        masterLabel.setMinWidth(50);
        masterLabel.setAlignment(Pos.CENTER_RIGHT);

        masterSlider.valueProperty().addListener((obs, o, n) -> {
            volume = n.doubleValue();
            SoundManager.getInstance().setMasterVolume(volume);
            masterLabel.setText(((int) volume) + "%");
        });

        muteBtn.setOnAction(e -> {
            muted = !muted;
            SoundManager.getInstance().setMuted(muted);
            muteBtn.setText(muted ? "🔇" : "🔊");
            masterSlider.setDisable(muted);
            masterLabel.setText(muted ? "Muted" : ((int) volume) + "%");
        });


        masterRow.getChildren().addAll(muteBtn, masterTitle, masterSlider, masterLabel);

        HBox musicRow   = buildSubSlider("🎵", "Music",   SoundManager.getInstance().getMusicVolume(), val -> SoundManager.getInstance().setMusicVolume(val));
        HBox effectsRow = buildSubSlider("💥", "Effects", 60, val -> { /* Sound effects volume - logic comes later as requested */ });

        HBox innerDiv = new HBox();
        innerDiv.setPrefHeight(1);
        innerDiv.setMaxWidth(Double.MAX_VALUE);
        innerDiv.setStyle("-fx-background-color: rgba(255,255,255,0.06);");
        HBox.setHgrow(innerDiv, Priority.ALWAYS);

        VBox section = new VBox(10, header, masterRow, innerDiv, musicRow, effectsRow);
        section.setPadding(new Insets(16, 0, 16, 0));
        return section;
    }

    /** Creates sub-slider control. */
    private HBox buildSubSlider(String icon, String labelText, double initialValue, java.util.function.Consumer<Double> onUpdate) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #ffffffaa;");
        iconLabel.setMinWidth(24);
        iconLabel.setMaxWidth(24);

        Label title = new Label(labelText);
        title.setStyle("-fx-text-fill: #ffffff77; -fx-font-size: 13px;");
        title.setMinWidth(58);
        title.setMaxWidth(58);

        Slider slider = new Slider(0, 100, initialValue);
        slider.setMinWidth(200);
        HBox.setHgrow(slider, Priority.ALWAYS);

        Label valueLabel = new Label(((int) initialValue) + "%");
        valueLabel.setStyle("-fx-text-fill: #ffffff55; -fx-font-size: 13px;");
        valueLabel.setMinWidth(42);
        valueLabel.setMaxWidth(42);

        slider.valueProperty().addListener((obs, o, n) -> {
            double val = n.doubleValue();
            valueLabel.setText(((int) val) + "%");
            onUpdate.accept(val);
        });

        row.setPadding(new Insets(0, 0, 0, 36));


        row.getChildren().addAll(iconLabel, title, slider, valueLabel);
        return row;
    }




    /** Creates resolution and display mode section. */
    private VBox buildResolutionSection(StackPane root) {
        Label header = sectionLabel("Display");

        HBox resRow = new HBox(12);
        resRow.setAlignment(Pos.CENTER_LEFT);

        Label resLabel = new Label("Resolution");
        resLabel.setStyle("-fx-text-fill: #ffffff88; -fx-font-size: 15px;");

        ComboBox<String> resCombo = new ComboBox<>();
        resCombo.getItems().addAll("800 × 600", "1024 × 768", "1280 × 720", "1440 × 900",
                "1600 × 900", "1920 × 1080");
        resCombo.setValue(resolution);
        resCombo.setStyle(
                "-fx-background-color: rgba(20,20,40,0.9);"
                        + "-fx-background-radius: 10;"
                        + "-fx-border-radius: 10;"
                        + "-fx-border-color: rgba(255,255,255,0.12);"
                        + "-fx-border-width: 1;"
                        + "-fx-padding: 4 10 4 10;"
                        + "-fx-font-size: 13px;");
        resCombo.valueProperty().addListener((obs, o, n) -> {
            resolution = n;
            applyResolution(root);
        });

        resCombo.setCellFactory(cb -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle(
                            "-fx-background-color: rgba(15,15,30,0.98);"
                                    + "-fx-text-fill: #ffffffcc;"
                                    + "-fx-font-size: 13px;"
                                    + "-fx-padding: 4 14 4 14;"
                    );
                }
            }
        });

        resCombo.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                }
                setStyle(
                        "-fx-background-color: transparent;"
                                + "-fx-text-fill: #ffffffdd;"
                                + "-fx-font-size: 13px;"
                );
            }
        });


        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        resRow.getChildren().addAll(resLabel, spacer, resCombo);

        HBox fsRow = new HBox(12);
        fsRow.setAlignment(Pos.CENTER_LEFT);

        Label fsLabel = new Label("Display Mode");
        fsLabel.setStyle("-fx-text-fill: #ffffff88; -fx-font-size: 15px;");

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

        VBox section = new VBox(14, header, resRow, fsRow);
        section.setPadding(new Insets(16, 0, 16, 0));
        return section;
    }

    /** Applies selected resolution to window. */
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


    /** Creates styled section header label. */
    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #ffffff99; -fx-font-size: 16px; -fx-font-weight: bold;");
        return l;
    }

    /** Creates decorative separator bar. */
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

    /** Creates colored rectangle. */
    private Rectangle colorBar(double width, double height, String color) {
        Rectangle r = new Rectangle(width, height);
        r.setFill(Color.web(color));
        r.setArcWidth(1);
        r.setArcHeight(1);
        if (height == 2) r.setOpacity(0.7);
        return r;
    }

    /** Styles two toggle buttons. */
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

    /** Adds hover animation to button. */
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

    /** Creates section divider line. */
    private HBox buildSectionDivider() {
        HBox div = new HBox();
        div.setPrefHeight(1);
        div.setStyle("-fx-background-color: rgba(255,255,255,0.08);");
        div.prefWidthProperty();
        HBox.setHgrow(div, Priority.ALWAYS);
        div.setMaxWidth(Double.MAX_VALUE);
        return div;
    }
}