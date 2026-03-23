//@author: juliappl

package de.blokus.gui.controller;

import java.util.Random;

import de.blokus.gui.SceneManager;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class WelcomeController {

    @FXML private StackPane rootpane;
    @FXML private ImageView backgroundimage;
    @FXML private ImageView titleLogo;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;
    @FXML private VBox contentCard;
    @FXML private javafx.scene.control.Label subtitleLabel;
    @FXML private Button welcomeButton;
    @FXML private Button settingsButton;

    private static final Color BLUE = Color.web("#339dff");
    private static final Color YELLOW = Color.web("#f0d000");
    private static final Color RED = Color.web("#e8304a");
    private static final Color GREEN = Color.web("#2ae88a");
    private static final Color[] COLORS = { BLUE, YELLOW, RED, GREEN };

    private static final int[][][] PIECE_SHAPES = {
            {{0,0},{1,0},{2,0},{3,0}},
            {{0,0},{1,0},{0,1},{1,1}},
            {{0,0},{1,0},{2,0},{2,1}},
            {{0,0},{1,0},{2,0},{1,1}},
            {{0,0},{1,0},{1,1},{2,1}},
            {{0,0},{1,0},{2,0},{0,1},{0,2}},
            {{0,0},{1,0},{1,1},{1,2},{2,2}},
            {{0,0},{0,1},{1,1},{1,2},{2,2}},
            {{0,0},{1,0},{2,0},{3,0},{4,0}},
            {{0,0},{1,0},{1,1},{2,1},{2,2}}
    };

    private final Random random = new Random();
    private String welcomeStyle;
    private String settingsStyle;

    @FXML
    private void initialize() {
        backgroundimage.fitWidthProperty().bind(rootpane.widthProperty());
        backgroundimage.fitHeightProperty().bind(rootpane.heightProperty());
        backgroundimage.setPreserveRatio(false);
        backgroundimage.setEffect(new GaussianBlur(8));

        vignetteLayer.prefWidthProperty().bind(rootpane.widthProperty());
        vignetteLayer.prefHeightProperty().bind(rootpane.heightProperty());

        welcomeStyle = welcomeButton.getStyle();
        settingsStyle = settingsButton.getStyle();

        startFallingPieces();
        animateLogo();

        subtitleLabel.setOpacity(0);
        FadeTransition subtitleFade = new FadeTransition(Duration.millis(1400), subtitleLabel);
        subtitleFade.setToValue(1);
        subtitleFade.setDelay(Duration.millis(400));
        subtitleFade.setInterpolator(Interpolator.EASE_BOTH);
        subtitleFade.play();

        contentCard.setOpacity(0);
        contentCard.setTranslateY(32);
        new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(contentCard.opacityProperty(), 0),
                        new KeyValue(contentCard.translateYProperty(), 32)),
                new KeyFrame(Duration.millis(1150),
                        new KeyValue(contentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(contentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
        ).play();

        welcomeButton.setOpacity(0);
        welcomeButton.setTranslateY(20);
        Timeline welcomeIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(welcomeButton.opacityProperty(), 0),
                        new KeyValue(welcomeButton.translateYProperty(), 20)),
                new KeyFrame(Duration.millis(760),
                        new KeyValue(welcomeButton.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(welcomeButton.translateYProperty(), 0, Interpolator.EASE_OUT))
        );
        welcomeIn.setDelay(Duration.millis(1100));
        welcomeIn.play();

        setupButtonHover(
                welcomeButton,
                welcomeStyle,
            "-fx-background-color: linear-gradient(to bottom, #fff7cb 0%, #ffe06d 44%, #f6c24b 100%); " +
                "-fx-text-fill: #12283e; -fx-font-size: 22px; -fx-font-weight: bold; " +
                "-fx-letter-spacing: 2.2px; -fx-padding: 12 34; -fx-background-radius: 32; " +
                "-fx-border-radius: 32; -fx-border-color: #ffffffdd; -fx-border-width: 1;"
        );

        ScaleTransition pulse = new ScaleTransition(Duration.millis(1700), welcomeButton);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.035);
        pulse.setToY(1.035);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        pulse.setDelay(Duration.millis(2200));
        pulse.play();

        settingsButton.setOpacity(0);
        FadeTransition settingsFade = new FadeTransition(Duration.millis(900), settingsButton);
        settingsFade.setToValue(1);
        settingsFade.setDelay(Duration.millis(1300));
        settingsFade.play();
        setupGearHover();
    }

    private void setupGearHover() {
        RotateTransition spin = new RotateTransition(Duration.millis(560), settingsButton);
        spin.setByAngle(90);
        spin.setInterpolator(Interpolator.EASE_BOTH);

        settingsButton.setOnMouseEntered(e -> {
            settingsButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #ffffffcc; -fx-font-size: 32px; -fx-cursor: hand; -fx-padding: 8;");
            spin.playFromStart();
        });

        settingsButton.setOnMouseExited(e -> settingsButton.setStyle(settingsStyle));
    }

    private void animateLogo() {
        // Ensure logo image is loaded (if not set by FXML)
        if (titleLogo.getImage() == null) {
            titleLogo.setImage(new javafx.scene.image.Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
        }

        DropShadow logoGlow = new DropShadow();
        logoGlow.setColor(Color.web("#ffffff", 0.48));
        logoGlow.setRadius(32);
        logoGlow.setSpread(0.18);
        titleLogo.setEffect(logoGlow);

        ScaleTransition breathe = new ScaleTransition(Duration.millis(3400), titleLogo);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.055);
        breathe.setToY(1.055);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.play();

        TranslateTransition floatUp = new TranslateTransition(Duration.millis(2800), titleLogo);
        floatUp.setFromY(0);
        floatUp.setToY(-10);
        floatUp.setAutoReverse(true);
        floatUp.setCycleCount(Animation.INDEFINITE);
        floatUp.setInterpolator(Interpolator.EASE_BOTH);
        floatUp.play();

        Timeline glowPulse = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(logoGlow.radiusProperty(), 26)),
            new KeyFrame(Duration.millis(1700), new KeyValue(logoGlow.radiusProperty(), 44, Interpolator.EASE_BOTH)),
            new KeyFrame(Duration.millis(3400), new KeyValue(logoGlow.radiusProperty(), 26, Interpolator.EASE_BOTH))
        );
        glowPulse.setCycleCount(Animation.INDEFINITE);
        glowPulse.play();
    }

    private void startFallingPieces() {
        Timeline spawner = new Timeline(
                new KeyFrame(Duration.millis(1400), e -> spawnFallingPiece())
        );
        spawner.setCycleCount(Animation.INDEFINITE);
        spawner.play();

        for (int i = 0; i < 4; i++) {
            spawnFallingPiece();
        }
    }

    private void spawnFallingPiece() {
        int[][] shape = PIECE_SHAPES[random.nextInt(PIECE_SHAPES.length)];
        Color color = COLORS[random.nextInt(COLORS.length)];

        double cellSize = 6 + random.nextDouble() * 12;
        Group piece = new Group();

        for (int[] cell : shape) {
            Rectangle r = new Rectangle(cellSize - 1, cellSize - 1);
            r.setArcWidth(2);
            r.setArcHeight(2);
            r.setFill(color.deriveColor(0, 0.6, 1, 0.10 + random.nextDouble() * 0.08));
            r.setStroke(color.deriveColor(0, 0.5, 1, 0.06));
            r.setStrokeWidth(0.5);
            r.setX(cell[0] * cellSize);
            r.setY(cell[1] * cellSize);
            piece.getChildren().add(r);
        }

        double sceneWidth = Math.max(rootpane.getWidth(), 800);
        double sceneHeight = Math.max(rootpane.getHeight(), 600);

        piece.setLayoutX(random.nextDouble() * sceneWidth);
        piece.setLayoutY(-cellSize * 6);
        piece.setRotate(random.nextDouble() * 360);
        piece.setOpacity(0.38 + random.nextDouble() * 0.22);

        if (random.nextDouble() < 0.4) {
            piece.setEffect(new GaussianBlur(2.4));
            piece.setOpacity(0.12 + random.nextDouble() * 0.10);
        }

        particleLayer.getChildren().add(piece);

        double duration = 12000 + random.nextDouble() * 14000;
        double drift = (random.nextDouble() - 0.5) * 200;

        TranslateTransition fall = new TranslateTransition(Duration.millis(duration), piece);
        fall.setFromY(0);
        fall.setToY(sceneHeight + cellSize * 8);
        fall.setFromX(0);
        fall.setToX(drift);
        fall.setInterpolator(Interpolator.LINEAR);

        RotateTransition tumble = new RotateTransition(Duration.millis(duration), piece);
        tumble.setByAngle(60 + random.nextDouble() * 120);
        tumble.setInterpolator(Interpolator.LINEAR);

        FadeTransition fade = new FadeTransition(Duration.millis(duration * 0.5), piece);
        fade.setFromValue(piece.getOpacity());
        fade.setToValue(0);
        fade.setDelay(Duration.millis(duration * 0.5));

        ParallelTransition anim = new ParallelTransition(fall, tumble, fade);
        anim.setOnFinished(e -> particleLayer.getChildren().remove(piece));
        anim.play();
    }

    private void setupButtonHover(Button btn, String normalStyle, String hoverStyle) {
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(180), btn);
        scaleUp.setToX(1.04);
        scaleUp.setToY(1.04);
        scaleUp.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(180), btn);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);
        scaleDown.setInterpolator(Interpolator.EASE_OUT);

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#ffffff", 0.28));
        glow.setRadius(16);
        glow.setSpread(0.08);

        btn.setOnMouseEntered(e -> {
            scaleUp.playFromStart();
            btn.setStyle(hoverStyle);
            btn.setEffect(glow);
        });

        btn.setOnMouseExited(e -> {
            scaleDown.playFromStart();
            btn.setStyle(normalStyle);
            btn.setEffect(null);
        });
    }

    @FXML
    private void onWelcomeClicked(ActionEvent event) {
        transitionToMainMenu();
    }

    private void transitionToMainMenu() {
        ScaleTransition zoom = new ScaleTransition(Duration.millis(400), contentCard);
        zoom.setToX(0.95);
        zoom.setToY(0.95);
        zoom.setInterpolator(Interpolator.EASE_IN);

        FadeTransition fade = new FadeTransition(Duration.millis(400), contentCard);
        fade.setToValue(0);
        fade.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition exit = new ParallelTransition(zoom, fade);
        exit.setOnFinished(e -> {
            try {
                Stage stage = SceneManager.getStage(contentCard);
                SceneManager.switchTo(stage, "MainMenuView.fxml");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        exit.play();
    }

    @FXML
    private void onSettingsClicked(ActionEvent event) {
        de.blokus.gui.SettingsOverlay.getInstance().show(rootpane);
    }
}
