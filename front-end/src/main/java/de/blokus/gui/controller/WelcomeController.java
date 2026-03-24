//@author: juliappl

package de.blokus.gui.controller;

import java.util.Random;

import de.blokus.gui.SceneManager;
import de.blokus.gui.controller.MainMenuController;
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
import javafx.scene.control.Label;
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
    @FXML private VBox authChoiceBox;
    @FXML private Label introLabel;
    @FXML private Button welcomeButton;
    @FXML private Button registerButton;
    @FXML private Button settingsButton;
    @FXML private Rectangle lightSweepRect;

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

    private Timeline lightSweepTimeline;
    private boolean parallaxActive = false;

    @FXML
    private void initialize() {
        backgroundimage.fitWidthProperty().bind(rootpane.widthProperty());
        backgroundimage.fitHeightProperty().bind(rootpane.heightProperty());
        backgroundimage.setPreserveRatio(false);
        backgroundimage.setEffect(new GaussianBlur(8));
        vignetteLayer.prefWidthProperty().bind(rootpane.widthProperty());
        vignetteLayer.prefHeightProperty().bind(rootpane.heightProperty());

        // Light Sweep vorbereiten
        lightSweepRect.setOpacity(0.0);
        lightSweepRect.setTranslateX(-rootpane.getPrefWidth() / 2 - 320); // Start ganz links
        lightSweepRect.setVisible(true);

        welcomeStyle = welcomeButton.getStyle();
        settingsStyle = settingsButton.getStyle();
        startFallingPieces();
        animateLogo();
        contentCard.setOpacity(0);
        contentCard.setTranslateY(32);
        Timeline introCardIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(contentCard.opacityProperty(), 0),
                        new KeyValue(contentCard.translateYProperty(), 32)),
                new KeyFrame(Duration.millis(1150),
                        new KeyValue(contentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(contentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
        );
        introCardIn.play();
        authChoiceBox.setOpacity(0);
        authChoiceBox.setTranslateY(18);
        authChoiceBox.setVisible(false);
        authChoiceBox.setManaged(false);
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
        setupButtonHover(
                registerButton,
                registerButton.getStyle(),
                "-fx-background-color: linear-gradient(to bottom, rgba(255,255,255,0.34) 0%, rgba(224,236,248,0.20) 100%); " +
                        "-fx-text-fill: #eaf3ff; -fx-font-size: 18px; -fx-font-weight: bold; " +
                        "-fx-letter-spacing: 1.2px; -fx-padding: 10 28; -fx-background-radius: 28; " +
                        "-fx-border-radius: 28; -fx-border-color: #d9e6f6cc; -fx-border-width: 1;"
        );
        playIntroTextSequence();
        settingsButton.setOpacity(0);
        FadeTransition settingsFade = new FadeTransition(Duration.millis(900), settingsButton);
        settingsFade.setToValue(1);
        settingsFade.setDelay(Duration.millis(1300));
        settingsFade.play();
        setupGearHover();

        // Parallax-Listener für Welcome-Text
        rootpane.setOnMouseMoved(e -> {
            if (introLabel.isVisible()) {
                double x = e.getX() / rootpane.getWidth();
                double y = e.getY() / rootpane.getHeight();
                double dx = (x - 0.5) * 8; // max ±4px
                double dy = (y - 0.5) * 8;
                introLabel.setTranslateX(dx);
                introLabel.setTranslateY(14 + dy);
            }
        });
        rootpane.setOnMouseExited(e -> {
            introLabel.setTranslateX(0);
            introLabel.setTranslateY(14);
        });
    }

    private void revealAuthChoices() {
        authChoiceBox.setManaged(true);
        authChoiceBox.setVisible(true);
        welcomeButton.setOpacity(0);
        welcomeButton.setTranslateY(18);
        registerButton.setOpacity(0);
        registerButton.setTranslateY(18);
        Timeline loginIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(welcomeButton.opacityProperty(), 0),
                        new KeyValue(welcomeButton.translateYProperty(), 18)),
                new KeyFrame(Duration.millis(340),
                        new KeyValue(welcomeButton.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(welcomeButton.translateYProperty(), 0, Interpolator.EASE_OUT))
        );
        Timeline registerIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(registerButton.opacityProperty(), 0),
                        new KeyValue(registerButton.translateYProperty(), 18)),
                new KeyFrame(Duration.millis(340),
                        new KeyValue(registerButton.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(registerButton.translateYProperty(), 0, Interpolator.EASE_OUT))
        );
        loginIn.setOnFinished(e -> {
            registerIn.setDelay(Duration.millis(180));
            registerIn.play();
        });
        loginIn.play();
        Timeline authBoxFade = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(authChoiceBox.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(620),
                        new KeyValue(authChoiceBox.opacityProperty(), 1, Interpolator.EASE_OUT))
        );
        authBoxFade.play();
    }

    private void playIntroTextSequence() {
        DropShadow introGlow = new DropShadow();
        introGlow.setColor(Color.web("#edc785", 0.34));
        introGlow.setRadius(8);
        introGlow.setSpread(0.08);
        introGlow.setOffsetX(-8);
        introGlow.setOffsetY(1.5);
        introLabel.setEffect(introGlow);

        introLabel.setOpacity(0);
        introLabel.setScaleX(0.88);
        introLabel.setScaleY(0.88);
        introLabel.setTranslateY(14);

        // Light Sweep starten
        playLightSweep();

        Timeline shimmer = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(introGlow.radiusProperty(), 8),
                        new KeyValue(introGlow.offsetXProperty(), -8),
                        new KeyValue(introGlow.colorProperty(), Color.web("#edc785", 0.30))),
                new KeyFrame(Duration.millis(520),
                        new KeyValue(introGlow.radiusProperty(), 12, Interpolator.EASE_BOTH),
                        new KeyValue(introGlow.offsetXProperty(), 0, Interpolator.EASE_BOTH),
                        new KeyValue(introGlow.colorProperty(), Color.web("#f6e0ae", 0.44), Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(1040),
                        new KeyValue(introGlow.radiusProperty(), 8, Interpolator.EASE_BOTH),
                        new KeyValue(introGlow.offsetXProperty(), 8, Interpolator.EASE_BOTH),
                        new KeyValue(introGlow.colorProperty(), Color.web("#edc785", 0.30), Interpolator.EASE_BOTH))
        );
        shimmer.setCycleCount(3);

        Timeline introPop = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(introLabel.opacityProperty(), 0),
                        new KeyValue(introLabel.scaleXProperty(), 0.88),
                        new KeyValue(introLabel.scaleYProperty(), 0.88),
                        new KeyValue(introLabel.translateYProperty(), 14)),
                new KeyFrame(Duration.millis(620),
                        new KeyValue(introLabel.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(introLabel.scaleXProperty(), 1.03, Interpolator.EASE_OUT),
                        new KeyValue(introLabel.scaleYProperty(), 1.03, Interpolator.EASE_OUT),
                        new KeyValue(introLabel.translateYProperty(), 0, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(900),
                        new KeyValue(introLabel.scaleXProperty(), 1.0, Interpolator.EASE_BOTH),
                        new KeyValue(introLabel.scaleYProperty(), 1.0, Interpolator.EASE_BOTH))
        );

        Timeline introFadeOut = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(introLabel.opacityProperty(), 1),
                        new KeyValue(introLabel.translateYProperty(), 0)),
                new KeyFrame(Duration.millis(760),
                        new KeyValue(introLabel.opacityProperty(), 0, Interpolator.EASE_IN),
                        new KeyValue(introLabel.translateYProperty(), -12, Interpolator.EASE_IN))
        );
        introFadeOut.setDelay(Duration.millis(2200));
        introFadeOut.setOnFinished(e -> {
            shimmer.stop();
            introLabel.setVisible(false);
            introLabel.setManaged(false);
            revealAuthChoices();
        });

        introPop.play();
        shimmer.play();
        introFadeOut.play();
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
        MainMenuController.setStartOnRegister(false);
        transitionToMainMenu();
    }

    @FXML
    private void onRegisterClicked(ActionEvent event) {
        MainMenuController.setStartOnRegister(true);
        transitionToMainMenu();
    }

    private void transitionToMainMenu() {
        ScaleTransition logoZoom = new ScaleTransition(Duration.millis(380), contentCard);
        logoZoom.setToX(0.96);
        logoZoom.setToY(0.96);
        logoZoom.setInterpolator(Interpolator.EASE_IN);

        FadeTransition logoFade = new FadeTransition(Duration.millis(380), contentCard);
        logoFade.setToValue(0);
        logoFade.setInterpolator(Interpolator.EASE_IN);

        ScaleTransition authZoom = new ScaleTransition(Duration.millis(380), authChoiceBox);
        authZoom.setToX(0.96);
        authZoom.setToY(0.96);
        authZoom.setInterpolator(Interpolator.EASE_IN);

        FadeTransition authFade = new FadeTransition(Duration.millis(380), authChoiceBox);
        authFade.setToValue(0);
        authFade.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition exit = new ParallelTransition(logoZoom, logoFade, authZoom, authFade);
        exit.setOnFinished(e -> {
            try {
                Stage stage = SceneManager.getStage(rootpane);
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

    private void playLightSweep() {
        lightSweepRect.setOpacity(0.0);
        lightSweepRect.setTranslateX(-rootpane.getPrefWidth() / 2 - 320);
        lightSweepRect.setVisible(true);
        if (lightSweepTimeline != null) lightSweepTimeline.stop();
        double startX = -rootpane.getPrefWidth() / 2 - 320;
        double endX = rootpane.getPrefWidth() / 2 + 320;
        lightSweepTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(lightSweepRect.opacityProperty(), 0.0),
                        new KeyValue(lightSweepRect.translateXProperty(), startX)),
                new KeyFrame(Duration.millis(180),
                        new KeyValue(lightSweepRect.opacityProperty(), 0.85)),
                new KeyFrame(Duration.millis(900),
                        new KeyValue(lightSweepRect.opacityProperty(), 0.65)),
                new KeyFrame(Duration.millis(1200),
                        new KeyValue(lightSweepRect.opacityProperty(), 0.0)),
                new KeyFrame(Duration.millis(1100),
                        new KeyValue(lightSweepRect.translateXProperty(), endX, Interpolator.EASE_IN))
        );
        lightSweepTimeline.setOnFinished(e -> lightSweepRect.setVisible(false));
        lightSweepTimeline.play();
    }
}
