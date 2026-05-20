//@author: juliappl

package de.blokus.gui.controller;

import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.blokus.UiAnimations;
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
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class WelcomeController {

    private static final Logger LOG = Logger.getLogger(WelcomeController.class.getName());

    @FXML private StackPane rootpane;
    @FXML private ImageView backgroundimage;
    @FXML private ImageView titleLogo;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;
    @FXML private VBox mainCard;
    @FXML private Label introLabel;
    @FXML private Region introSpacer;
    @FXML private Separator cardDivider;
    @FXML private Button welcomeButton;
    @FXML private Button registerButton;
    @FXML private Label subtitleLabel;
    @FXML private Button settingsButton;
    @FXML private Rectangle lightSweepRect;

    private static final Color BLUE   = Color.web("#339dff");
    private static final Color YELLOW = Color.web("#f0d000");
    private static final Color RED    = Color.web("#e8304a");
    private static final Color GREEN  = Color.web("#2ae88a");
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
    private Timeline lightSweepTimeline;

    /**
     * Sets up the scene on load: binds background size, enables node caching,
     * hides all auth elements, then kicks off the background fade, particle
     * system, card entrance animation, and settings button fade.
     *
     * @author juliappl
     */
    @FXML
    private void initialize() {
        backgroundimage.fitWidthProperty().bind(rootpane.widthProperty());
        backgroundimage.fitHeightProperty().bind(rootpane.heightProperty());
        backgroundimage.setPreserveRatio(false);
        backgroundimage.setEffect(new GaussianBlur(4));
        vignetteLayer.prefWidthProperty().bind(rootpane.widthProperty());
        vignetteLayer.prefHeightProperty().bind(rootpane.heightProperty());

        lightSweepRect.setOpacity(0.0);
        lightSweepRect.setTranslateX(-rootpane.getPrefWidth() / 2 - 320);

        mainCard.setCache(true);
        mainCard.setCacheHint(CacheHint.SPEED);
        titleLogo.setCache(false);
        titleLogo.setCacheHint(CacheHint.SPEED);
        particleLayer.setCache(true);
        particleLayer.setCacheHint(CacheHint.SPEED);

        introLabel.setOpacity(0);
        introLabel.setScaleX(1.18);
        introLabel.setScaleY(0.88);
        cardDivider.setOpacity(0);
        welcomeButton.setOpacity(0);
        welcomeButton.setTranslateY(12);
        registerButton.setOpacity(0);
        registerButton.setTranslateY(12);
        subtitleLabel.setOpacity(0);
        subtitleLabel.setTranslateY(8);

        backgroundimage.setOpacity(0);
        new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(backgroundimage.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(1800),
                        new KeyValue(backgroundimage.opacityProperty(), 1, Interpolator.EASE_OUT))
        ).play();

        startFallingPieces();

        mainCard.setOpacity(0);
        mainCard.setTranslateY(-70);
        mainCard.setScaleX(0.88);
        mainCard.setScaleY(0.88);
        Timeline cardEntrance = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(mainCard.opacityProperty(), 0),
                        new KeyValue(mainCard.translateYProperty(), -70),
                        new KeyValue(mainCard.scaleXProperty(), 0.88),
                        new KeyValue(mainCard.scaleYProperty(), 0.88)),
                new KeyFrame(Duration.millis(540),
                        new KeyValue(mainCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(mainCard.translateYProperty(), 8, Interpolator.EASE_OUT),
                        new KeyValue(mainCard.scaleXProperty(), 1.03, Interpolator.EASE_OUT),
                        new KeyValue(mainCard.scaleYProperty(), 1.03, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(760),
                        new KeyValue(mainCard.translateYProperty(), 0, Interpolator.EASE_BOTH),
                        new KeyValue(mainCard.scaleXProperty(), 1.0, Interpolator.EASE_BOTH),
                        new KeyValue(mainCard.scaleYProperty(), 1.0, Interpolator.EASE_BOTH))
        );
        cardEntrance.setDelay(Duration.millis(300));
        cardEntrance.setOnFinished(e -> {
            playLightSweep();
            playIntroSequence();
        });
        cardEntrance.play();

        animateLogo();

        UiAnimations.setupButtonHoverAnimation(welcomeButton);
        UiAnimations.clickButtonSound(welcomeButton);
        UiAnimations.fancyButtonSound(welcomeButton);
        UiAnimations.setupButtonHoverAnimation(registerButton);
        UiAnimations.clickButtonSound(registerButton);
         UiAnimations.fancyButtonSound(registerButton);

        settingsButton.setOpacity(0);
        FadeTransition settingsFade = new FadeTransition(Duration.millis(900), settingsButton);
        settingsFade.setToValue(1);
        settingsFade.setDelay(Duration.millis(1800));
        settingsFade.play();
        setupGearHover();
    }

    /**
     * Plays the "Welcome to Blokus" intro text inside the card, then fades it out
     * and reveals the login/register buttons with a staggered slide-up animation.
     *
     * @author juliappl
     */
    private void playIntroSequence() {
        DropShadow introGlow = new DropShadow();
        introGlow.setColor(Color.web("#edc785", 0.30));
        introGlow.setRadius(10);
        introGlow.setSpread(0.06);
        introLabel.setEffect(introGlow);

        Timeline introIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(introLabel.opacityProperty(), 0),
                        new KeyValue(introLabel.scaleXProperty(), 1.18),
                        new KeyValue(introLabel.scaleYProperty(), 0.88)),
                new KeyFrame(Duration.millis(480),
                        new KeyValue(introLabel.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(introLabel.scaleXProperty(), 1.0, Interpolator.EASE_OUT),
                        new KeyValue(introLabel.scaleYProperty(), 1.0, Interpolator.EASE_OUT))
        );

        Timeline introOut = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(introLabel.opacityProperty(), 1),
                        new KeyValue(introLabel.translateYProperty(), 0)),
                new KeyFrame(Duration.millis(500),
                        new KeyValue(introLabel.opacityProperty(), 0, Interpolator.EASE_IN),
                        new KeyValue(introLabel.translateYProperty(), -12, Interpolator.EASE_IN))
        );
        introOut.setDelay(Duration.millis(480 + 1800));
        introOut.setOnFinished(e -> {
            introLabel.setVisible(false);
            introLabel.setManaged(false);
            introSpacer.setVisible(false);
            introSpacer.setManaged(false);
            revealAuthContent();
        });

        introIn.play();
        introOut.play();
    }

    /**
     * Reveals the divider, buttons, and subtitle with a staggered slide-up.
     *
     * @author juliappl
     */
    private void revealAuthContent() {
        new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(cardDivider.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(300),
                        new KeyValue(cardDivider.opacityProperty(), 1, Interpolator.EASE_OUT))
        ).play();

        Timeline loginIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(welcomeButton.opacityProperty(), 0),
                        new KeyValue(welcomeButton.translateYProperty(), 12)),
                new KeyFrame(Duration.millis(360),
                        new KeyValue(welcomeButton.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(welcomeButton.translateYProperty(), 0, Interpolator.EASE_OUT))
        );
        loginIn.setDelay(Duration.millis(120));

        Timeline registerIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(registerButton.opacityProperty(), 0),
                        new KeyValue(registerButton.translateYProperty(), 12)),
                new KeyFrame(Duration.millis(360),
                        new KeyValue(registerButton.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(registerButton.translateYProperty(), 0, Interpolator.EASE_OUT))
        );
        registerIn.setDelay(Duration.millis(260));

        Timeline subtitleIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(subtitleLabel.opacityProperty(), 0),
                        new KeyValue(subtitleLabel.translateYProperty(), 8)),
                new KeyFrame(Duration.millis(400),
                        new KeyValue(subtitleLabel.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(subtitleLabel.translateYProperty(), 0, Interpolator.EASE_OUT))
        );
        subtitleIn.setDelay(Duration.millis(400));

        loginIn.play();
        registerIn.play();
        subtitleIn.play();
    }

    /**
     * Wires a 90° spin to the settings gear button on mouse-enter and
     * swaps its hover style class so the icon visually reacts to the cursor.
     *
     * @author juliappl
     */
    private void setupGearHover() {
        RotateTransition spin = new RotateTransition(Duration.millis(560), settingsButton);
        spin.setByAngle(90);
        spin.setInterpolator(Interpolator.EASE_BOTH);
        settingsButton.setOnMouseEntered(e -> {
            settingsButton.getStyleClass().add("settings-button-hover");
            spin.playFromStart();
        });
        settingsButton.setOnMouseExited(e -> settingsButton.getStyleClass().remove("settings-button-hover"));
    }

    /**
     * Starts the continuous logo breathe + float + glow-pulse animation.
     *
     * @author juliappl
     */
    private void animateLogo() {
        if (titleLogo.getImage() == null) {
            titleLogo.setImage(new javafx.scene.image.Image(
                    getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
        }

        DropShadow logoGlow = new DropShadow();
        logoGlow.setColor(Color.web("#ffffff", 0.40));
        logoGlow.setRadius(24);
        logoGlow.setSpread(0.12);
        titleLogo.setEffect(logoGlow);

        ScaleTransition breathe = new ScaleTransition(Duration.millis(4000), titleLogo);
        breathe.setFromX(1.0); breathe.setFromY(1.0);
        breathe.setToX(1.03); breathe.setToY(1.03);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.play();

        TranslateTransition floatUp = new TranslateTransition(Duration.millis(3500), titleLogo);
        floatUp.setFromY(0); floatUp.setToY(-7);
        floatUp.setAutoReverse(true);
        floatUp.setCycleCount(Animation.INDEFINITE);
        floatUp.setInterpolator(Interpolator.EASE_BOTH);
        floatUp.play();

        Timeline glowPulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(logoGlow.radiusProperty(), 20)),
                new KeyFrame(Duration.millis(2000), new KeyValue(logoGlow.radiusProperty(), 34, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(4000), new KeyValue(logoGlow.radiusProperty(), 20, Interpolator.EASE_BOTH))
        );
        glowPulse.setCycleCount(Animation.INDEFINITE);
        glowPulse.play();
    }

    /**
     * Starts the background particle system: spawns 6 pieces immediately for
     * an instant "alive" feel, then continues spawning one every 1.8 seconds.
     *
     * @author juliappl
     */
    private void startFallingPieces() {
        Timeline spawner = new Timeline(
                new KeyFrame(Duration.millis(1800), e -> spawnFallingPiece())
        );
        spawner.setCycleCount(Animation.INDEFINITE);
        spawner.play();
        for (int i = 0; i < 6; i++) spawnFallingPiece();
    }

    /**
     * Creates one randomly shaped, coloured, and sized Blokus piece that falls,
     * tumbles, and fades across the screen, then removes itself on completion.
     * Caps the particle count at 36 to keep rendering load under control.
     *
     * @author juliappl
     */
    private void spawnFallingPiece() {
        int[][] shape = PIECE_SHAPES[random.nextInt(PIECE_SHAPES.length)];
        Color color = COLORS[random.nextInt(COLORS.length)];
        double cellSize = 6 + random.nextDouble() * 12;

        if (particleLayer.getChildren().size() > 36) {
            particleLayer.getChildren().remove(0, particleLayer.getChildren().size() - 35);
        }

        Group piece = new Group();
        piece.setCache(true);
        piece.setCacheHint(CacheHint.SPEED);

        for (int[] cell : shape) {
            Rectangle r = new Rectangle(cellSize - 1, cellSize - 1);
            r.setArcWidth(2); r.setArcHeight(2);
            r.setFill(color.deriveColor(0, 0.6, 1, 0.10 + random.nextDouble() * 0.08));
            r.setStroke(color.deriveColor(0, 0.5, 1, 0.06));
            r.setStrokeWidth(0.5);
            r.setX(cell[0] * cellSize);
            r.setY(cell[1] * cellSize);
            piece.getChildren().add(r);
        }

        double sceneWidth  = Math.max(rootpane.getWidth(), 800);
        double sceneHeight = Math.max(rootpane.getHeight(), 600);

        piece.setLayoutX(random.nextDouble() * sceneWidth);
        piece.setLayoutY(particleLayer.getChildren().size() < 8
                ? random.nextDouble() * sceneHeight * 0.7 : -cellSize * 6);
        piece.setRotate(random.nextDouble() * 360);
        piece.setOpacity(0.45 + random.nextDouble() * 0.25);

        if (random.nextDouble() < 0.15) {
            piece.setEffect(new GaussianBlur(1.2));
            piece.setOpacity(0.18 + random.nextDouble() * 0.10);
        }

        particleLayer.getChildren().add(piece);

        double duration = 12000 + random.nextDouble() * 14000;
        double drift    = (random.nextDouble() - 0.5) * 200;

        TranslateTransition fall = new TranslateTransition(Duration.millis(duration), piece);
        fall.setToY(sceneHeight + cellSize * 8);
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

    /**
     * Handles the LOGIN button — routes to the login tab of MainMenuView.
     *
     * @author juliappl
     */
    @FXML
    private void onWelcomeClicked(ActionEvent event) {
        MainMenuController.setStartOnRegister(false);
        transitionToMainMenu();
    }

    /**
     * Handles the REGISTER button — routes to the register tab of MainMenuView.
     *
     * @author juliappl
     */
    @FXML
    private void onRegisterClicked(ActionEvent event) {
        MainMenuController.setStartOnRegister(true);
        transitionToMainMenu();
    }

    /**
     * Animates the whole card pulling back and fading, then cross-fades to black
     * before switching to MainMenuView.
     *
     * @author juliappl
     */
    private void transitionToMainMenu() {
        ScaleTransition cardZoom = new ScaleTransition(Duration.millis(300), mainCard);
        cardZoom.setToX(0.93); cardZoom.setToY(0.93);
        cardZoom.setInterpolator(Interpolator.EASE_IN);

        FadeTransition cardFade = new FadeTransition(Duration.millis(300), mainCard);
        cardFade.setToValue(0);
        cardFade.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition exit = new ParallelTransition(cardZoom, cardFade);

        Pane fadePane = new Pane();
        fadePane.setMouseTransparent(true);
        fadePane.setStyle("-fx-background-color: #070f1a;");
        fadePane.setOpacity(0);
        rootpane.getChildren().add(fadePane);
        fadePane.prefWidthProperty().bind(rootpane.widthProperty());
        fadePane.prefHeightProperty().bind(rootpane.heightProperty());

        Timeline fadeOut = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(fadePane.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(340),
                        new KeyValue(fadePane.opacityProperty(), 1, Interpolator.EASE_IN))
        );
        fadeOut.setOnFinished(e -> {
            try {
                Stage stage = SceneManager.getStage(rootpane);
                SceneManager.switchTo(stage, "MainMenuView.fxml");
            } catch (Exception ex) {
                LOG.log(Level.WARNING, "Failed to switch to MainMenuView", ex);
            }
        });

        exit.setOnFinished(e -> fadeOut.play());
        exit.play();
    }

    /**
     * Opens the settings overlay on top of the current scene.
     *
     * @author juliappl
     */
    @FXML
    private void onSettingsClicked() {
        de.blokus.gui.SettingsOverlay.getInstance().show(rootpane);
    }

    /**
     * Plays a one-shot horizontal light-streak across the card — triggered once
     * right after the card entrance animation finishes to give a cinematic "arrival" feel.
     *
     * @author juliappl
     */
    private void playLightSweep() {
        lightSweepRect.setOpacity(0.0);
        lightSweepRect.setTranslateX(-rootpane.getPrefWidth() / 2 - 320);
        lightSweepRect.setVisible(true);
        if (lightSweepTimeline != null) lightSweepTimeline.stop();
        double startX = -rootpane.getPrefWidth() / 2 - 320;
        double endX   =  rootpane.getPrefWidth() / 2 + 320;
        lightSweepTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(lightSweepRect.opacityProperty(), 0.0),
                        new KeyValue(lightSweepRect.translateXProperty(), startX)),
                new KeyFrame(Duration.millis(180),
                        new KeyValue(lightSweepRect.opacityProperty(), 0.85)),
                new KeyFrame(Duration.millis(900),
                        new KeyValue(lightSweepRect.opacityProperty(), 0.65)),
                new KeyFrame(Duration.millis(1100),
                        new KeyValue(lightSweepRect.translateXProperty(), endX, Interpolator.EASE_IN)),
                new KeyFrame(Duration.millis(1200),
                        new KeyValue(lightSweepRect.opacityProperty(), 0.0))
        );
        lightSweepTimeline.setOnFinished(e -> lightSweepRect.setVisible(false));
        lightSweepTimeline.play();
    }
}
