//@author: juliappl

package de.blokus.gui.controller;

import de.blokus.gui.SceneManager;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;
import java.util.Random;

public class WelcomeController {

    @FXML private StackPane rootpane;
    @FXML private ImageView backgroundimage;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;
    @FXML private VBox contentCard;
    @FXML private HBox titleBox;
    @FXML private Label titleB, titleL, titleO, titleK, titleU, titleS;
    @FXML private Label subtitleLabel;
    @FXML private Button loginButton, registerButton, settingsButton;
    @FXML private Button devSkipButton;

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
            {{0,0},{1,0},{1,1},{2,1},{2,2}},
    };

    private String loginStyle, registerStyle, settingsStyle;
    private final Random random = new Random();

    @FXML
    private void initialize() {
        // Background: fill + blur for depth
        backgroundimage.fitWidthProperty().bind(rootpane.widthProperty());
        backgroundimage.fitHeightProperty().bind(rootpane.heightProperty());
        backgroundimage.setPreserveRatio(false);
        backgroundimage.setEffect(new GaussianBlur(8));

        vignetteLayer.prefWidthProperty().bind(rootpane.widthProperty());
        vignetteLayer.prefHeightProperty().bind(rootpane.heightProperty());

        loginStyle    = loginButton.getStyle();
        registerStyle = registerButton.getStyle();
        settingsStyle = settingsButton.getStyle();

        // ── Ambient falling pieces ──
        startFallingPieces();

        // ── Title animations ──
        animateTitle();

        // ── Subtitle fade ──
        subtitleLabel.setOpacity(0);
        FadeTransition subFade = new FadeTransition(Duration.millis(1500), subtitleLabel);
        subFade.setToValue(1);
        subFade.setDelay(Duration.millis(400));
        subFade.setInterpolator(Interpolator.EASE_BOTH);
        subFade.play();

        // ── Card entrance ──
        contentCard.setOpacity(0);
        contentCard.setTranslateY(35);
        new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(contentCard.opacityProperty(), 0),
                        new KeyValue(contentCard.translateYProperty(), 35)),
                new KeyFrame(Duration.millis(1200),
                        new KeyValue(contentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(contentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
        ).play();

        // ── Button entrance ──
        List<Button> cardButtons = List.of(loginButton, registerButton);
        for (int i = 0; i < cardButtons.size(); i++) {
            Button btn = cardButtons.get(i);
            btn.setOpacity(0);
            btn.setTranslateY(20);
            Timeline btnIn = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(btn.opacityProperty(), 0),
                            new KeyValue(btn.translateYProperty(), 20)),
                    new KeyFrame(Duration.millis(700),
                            new KeyValue(btn.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(btn.translateYProperty(), 0, Interpolator.EASE_OUT))
            );
            btnIn.setDelay(Duration.millis(900 + i * 200));
            btnIn.play();
        }

        // Hover for card buttons
        setupButtonHover(loginButton, loginStyle,
                "-fx-background-color: #28567e; -fx-text-fill: #ffffff; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #339dff88; -fx-border-width: 1; -fx-cursor: hand;");
        setupButtonHover(registerButton, registerStyle,
                "-fx-background-color: #5c4e18; -fx-text-fill: #ffffff; -fx-font-size: 17px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #f0d00088; -fx-border-width: 1; -fx-cursor: hand;");

        // ── Settings gear: fade in + hover ──
        settingsButton.setOpacity(0);
        FadeTransition gearFade = new FadeTransition(Duration.millis(1000), settingsButton);
        gearFade.setToValue(1);
        gearFade.setDelay(Duration.millis(1400));
        gearFade.play();
        setupGearHover();

        // ── Dev skip button: fade in + hover ──
        devSkipButton.setOpacity(0);
        FadeTransition devFade = new FadeTransition(Duration.millis(1000), devSkipButton);
        devFade.setToValue(1);
        devFade.setDelay(Duration.millis(1600));
        devFade.play();

        String devNormal = devSkipButton.getStyle();
        String devHover  = "-fx-background-color: #ffffff18; -fx-text-fill: #ffffff88; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 12; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #ffffff30; -fx-border-width: 1;";
        setupButtonHover(devSkipButton, devNormal, devHover);
    }

    // ═══════════════════════════════════════════════════════
    //  SETTINGS GEAR – Hover: brighten + slow spin
    // ═══════════════════════════════════════════════════════

    private void setupGearHover() {
        RotateTransition spin = new RotateTransition(Duration.millis(600), settingsButton);
        spin.setByAngle(90);
        spin.setInterpolator(Interpolator.EASE_BOTH);

        settingsButton.setOnMouseEntered(e -> {
            settingsButton.setStyle(
                    "-fx-background-color: transparent; -fx-text-fill: #ffffffcc; -fx-font-size: 32px; -fx-cursor: hand; -fx-padding: 8;");
            spin.playFromStart();
        });

        settingsButton.setOnMouseExited(e -> {
            settingsButton.setStyle(settingsStyle);
        });
    }

    // ═══════════════════════════════════════════════════════
    //  TITLE – Wave + soft glow + breathing
    // ═══════════════════════════════════════════════════════

    private void animateTitle() {
        Color[] letterColors = { BLUE, YELLOW, RED, GREEN, BLUE, YELLOW };
        List<Label> letters = List.of(titleB, titleL, titleO, titleK, titleU, titleS);

        for (int i = 0; i < letters.size(); i++) {
            Label letter = letters.get(i);
            Color col = letterColors[i];

            TranslateTransition wave = new TranslateTransition(Duration.millis(2800 + i * 250), letter);
            wave.setFromY(0);
            wave.setToY(-6);
            wave.setCycleCount(Animation.INDEFINITE);
            wave.setAutoReverse(true);
            wave.setInterpolator(Interpolator.EASE_BOTH);
            wave.setDelay(Duration.millis(i * 220));
            wave.play();

            DropShadow glow = new DropShadow();
            glow.setColor(col.deriveColor(0, 0.7, 1, 0.6));
            glow.setRadius(6);
            glow.setSpread(0.2);
            letter.setEffect(glow);

            Timeline glowPulse = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(glow.radiusProperty(), 6)),
                    new KeyFrame(Duration.millis(1800),
                            new KeyValue(glow.radiusProperty(), 14, Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.millis(3600),
                            new KeyValue(glow.radiusProperty(), 6, Interpolator.EASE_BOTH))
            );
            glowPulse.setCycleCount(Animation.INDEFINITE);
            glowPulse.setDelay(Duration.millis(i * 300));
            glowPulse.play();

            ScaleTransition breathe = new ScaleTransition(Duration.millis(3800 + i * 250), letter);
            breathe.setFromX(1.0);
            breathe.setFromY(1.0);
            breathe.setToX(1.03);
            breathe.setToY(1.03);
            breathe.setCycleCount(Animation.INDEFINITE);
            breathe.setAutoReverse(true);
            breathe.setInterpolator(Interpolator.EASE_BOTH);
            breathe.setDelay(Duration.millis(i * 350));
            breathe.play();
        }
    }

    // ═══════════════════════════════════════════════════════
    //  BACKGROUND – Ambient falling pieces
    // ═══════════════════════════════════════════════════════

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

        double startX = random.nextDouble() * 1200;
        piece.setLayoutX(startX);
        piece.setLayoutY(-cellSize * 6);
        piece.setRotate(random.nextDouble() * 360);
        piece.setOpacity(0.4 + random.nextDouble() * 0.25);

        if (random.nextDouble() < 0.4) {
            piece.setEffect(new GaussianBlur(2.5));
            piece.setOpacity(0.15 + random.nextDouble() * 0.1);
        }

        particleLayer.getChildren().add(piece);

        double dur = 12000 + random.nextDouble() * 14000;
        double drift = (random.nextDouble() - 0.5) * 200;

        TranslateTransition fall = new TranslateTransition(Duration.millis(dur), piece);
        fall.setFromY(0);
        fall.setToY(900 + cellSize * 6);
        fall.setFromX(0);
        fall.setToX(drift);
        fall.setInterpolator(Interpolator.LINEAR);

        RotateTransition tumble = new RotateTransition(Duration.millis(dur), piece);
        tumble.setByAngle(60 + random.nextDouble() * 120);
        tumble.setInterpolator(Interpolator.LINEAR);

        FadeTransition fade = new FadeTransition(Duration.millis(dur * 0.5), piece);
        fade.setFromValue(piece.getOpacity());
        fade.setToValue(0);
        fade.setDelay(Duration.millis(dur * 0.5));

        ParallelTransition anim = new ParallelTransition(fall, tumble, fade);
        anim.setOnFinished(e -> particleLayer.getChildren().remove(piece));
        anim.play();
    }

    // ═══════════════════════════════════════════════════════
    //  BUTTON HOVER
    // ═══════════════════════════════════════════════════════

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
        glow.setColor(Color.web("#ffffff", 0.25));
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

    // ═══════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════

    @FXML
    private void onLoginClicked(ActionEvent event) {
        MainMenuController.setStartOnRegister(false);
        transitionToMainMenu();
    }

    @FXML
    private void onRegisterClicked(ActionEvent event) {
        MainMenuController.setStartOnRegister(true);
        transitionToMainMenu();
    }

    @FXML
    private void onDevSkipClicked(ActionEvent event) {
        // Skip login/register and go straight to HomeView
        ScaleTransition zoom = new ScaleTransition(Duration.millis(350), contentCard);
        zoom.setToX(0.92);
        zoom.setToY(0.92);
        zoom.setInterpolator(Interpolator.EASE_IN);
        FadeTransition fade = new FadeTransition(Duration.millis(350), contentCard);
        fade.setToValue(0);
        fade.setInterpolator(Interpolator.EASE_IN);
        ParallelTransition exit = new ParallelTransition(zoom, fade);
        exit.setOnFinished(e -> {
            try {
                Stage stage = SceneManager.getStage(contentCard);
                SceneManager.switchTo(stage, "HomeView.fxml");
            } catch (Exception ex) { ex.printStackTrace(); }
        });
        exit.play();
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
            } catch (Exception ex) { ex.printStackTrace(); }
        });
        exit.play();
    }


    @FXML
    private void onSettingsClicked(ActionEvent event) {
        de.blokus.gui.SettingsOverlay.getInstance().show(rootpane);
    }
}
