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

/**
 * Controller for the Home screen.
 * Left-aligned navigation panel with Create Game, Join Game,
 * Scoreboard, Manage Account buttons, Settings gear, and Logout.
 */
public class HomeController {

    // ── FXML nodes ──
    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;
    @FXML private VBox navPanel;
    @FXML private HBox titleBox;
    @FXML private Label titleB, titleL, titleO, titleK, titleU, titleS;
    @FXML private Label welcomeLabel;
    @FXML private VBox buttonContainer;
    @FXML private Button createGameBtn, joinGameBtn, scoreboardBtn, accountBtn;
    @FXML private Button logoutBtn, settingsButton;

    // ── Colors ──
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

    private String createGameStyle, joinGameStyle, scoreboardStyle, accountStyle;
    private String logoutStyle, settingsStyle;
    private final Random random = new Random();

    // ═══════════════════════════════════════════════════════
    //  INITIALIZE
    // ═══════════════════════════════════════════════════════

    @FXML
    private void initialize() {
        // Background: fill + blur for depth
        backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
        backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
        backgroundImage.setPreserveRatio(false);
        backgroundImage.setEffect(new GaussianBlur(8));

        vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
        vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());

        // Save original styles for hover reset
        createGameStyle  = createGameBtn.getStyle();
        joinGameStyle    = joinGameBtn.getStyle();
        scoreboardStyle  = scoreboardBtn.getStyle();
        accountStyle     = accountBtn.getStyle();
        logoutStyle      = logoutBtn.getStyle();
        settingsStyle    = settingsButton.getStyle();

        // ── Ambient falling pieces ──
        startFallingPieces();

        // ── Title animations ──
        animateTitle();

        // ── Welcome label fade ──
        welcomeLabel.setOpacity(0);
        FadeTransition welcomeFade = new FadeTransition(Duration.millis(1500), welcomeLabel);
        welcomeFade.setToValue(1);
        welcomeFade.setDelay(Duration.millis(400));
        welcomeFade.setInterpolator(Interpolator.EASE_BOTH);
        welcomeFade.play();

        // ── Nav panel entrance: slide from left ──
        navPanel.setOpacity(0);
        navPanel.setTranslateX(-60);
        new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(navPanel.opacityProperty(), 0),
                        new KeyValue(navPanel.translateXProperty(), -60)),
                new KeyFrame(Duration.millis(1000),
                        new KeyValue(navPanel.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(navPanel.translateXProperty(), 0, Interpolator.EASE_OUT))
        ).play();

        // ── Button staggered entrance ──
        List<Button> navButtons = List.of(createGameBtn, joinGameBtn, scoreboardBtn, accountBtn);
        for (int i = 0; i < navButtons.size(); i++) {
            Button btn = navButtons.get(i);
            btn.setOpacity(0);
            btn.setTranslateX(-30);
            Timeline btnIn = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(btn.opacityProperty(), 0),
                            new KeyValue(btn.translateXProperty(), -30)),
                    new KeyFrame(Duration.millis(600),
                            new KeyValue(btn.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(btn.translateXProperty(), 0, Interpolator.EASE_OUT))
            );
            btnIn.setDelay(Duration.millis(700 + i * 150));
            btnIn.play();
        }

        // ── Button hovers ──
        setupButtonHover(createGameBtn, createGameStyle,
                "-fx-background-color: #28567e; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #339dff88; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 0 0 0 20;");
        setupButtonHover(joinGameBtn, joinGameStyle,
                "-fx-background-color: #5c4e18; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #f0d00088; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 0 0 0 20;");
        setupButtonHover(scoreboardBtn, scoreboardStyle,
                "-fx-background-color: #5c1a28; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #e8304a88; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 0 0 0 20;");
        setupButtonHover(accountBtn, accountStyle,
                "-fx-background-color: #1e5038; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #2ae88a88; -fx-border-width: 1; -fx-cursor: hand; -fx-padding: 0 0 0 20;");

        // ── Logout hover ──
        setupButtonHover(logoutBtn, logoutStyle,
                "-fx-background-color: transparent; -fx-text-fill: #ffffffaa; -fx-font-size: 13px; -fx-cursor: hand; -fx-padding: 8 16; -fx-border-color: #ffffff44; -fx-border-radius: 8; -fx-background-radius: 8; -fx-border-width: 1;");

        // ── Settings gear ──
        settingsButton.setOpacity(0);
        FadeTransition gearFade = new FadeTransition(Duration.millis(1000), settingsButton);
        gearFade.setToValue(1);
        gearFade.setDelay(Duration.millis(1200));
        gearFade.play();
        setupGearHover();

        // ── Logout fade ──
        logoutBtn.setOpacity(0);
        FadeTransition logoutFade = new FadeTransition(Duration.millis(1000), logoutBtn);
        logoutFade.setToValue(1);
        logoutFade.setDelay(Duration.millis(1400));
        logoutFade.play();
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

        settingsButton.setOnMouseExited(e -> settingsButton.setStyle(settingsStyle));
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
    private void onCreateGame(ActionEvent event) {
        System.out.println("Create Game clicked");
        // TODO: navigate to game creation screen
    }

    @FXML
    private void onJoinGame(ActionEvent event) {
        System.out.println("Join Game clicked");
        // TODO: navigate to join game / lobby browser
    }

    @FXML
    private void onScoreboard(ActionEvent event) {
        System.out.println("Scoreboard clicked");
        // TODO: navigate to scoreboard screen
    }

    @FXML
    private void onAccount(ActionEvent event) {
        System.out.println("Manage Account clicked");
        // TODO: navigate to account management screen
    }

    @FXML
    private void onLogout(ActionEvent event) {
        // Animate exit and return to Welcome screen
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), rootPane);
        fadeOut.setToValue(0);
        fadeOut.setInterpolator(Interpolator.EASE_IN);
        fadeOut.setOnFinished(e -> {
            try {
                Stage stage = SceneManager.getStage(rootPane);
                SceneManager.switchTo(stage, "WelcomeView.fxml");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        fadeOut.play();
    }

    @FXML
    private void onSettings(ActionEvent event) {
        de.blokus.gui.SettingsOverlay.getInstance().show(rootPane);
    }
}

