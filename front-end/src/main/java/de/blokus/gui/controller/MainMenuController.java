//@author juliappl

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
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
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

/**
 * Controller for the Main Menu / Auth screen.
 * Provides Login and Register forms with animated toggle.
 */
public class MainMenuController {

    // ── FXML nodes ──
    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;
    @FXML private VBox contentCard;
    @FXML private ImageView authLogo;
    @FXML private HBox tabBar;
    @FXML private Button tabLogin, tabRegister;

    @FXML private StackPane formArea;
    @FXML private VBox loginForm, registerForm;

    @FXML private TextField loginUsername, registerUsername;
    @FXML private PasswordField loginPassword, registerPassword;
    @FXML private Button loginSubmit, registerSubmit;

    @FXML private Slider experienceSlider;
    @FXML private Label experienceLabel;

    @FXML private Button settingsButton;
    @FXML private Button devSkipButton;

    // ── Static: which tab to show on entry ──
    private static boolean startOnRegister = false;
    public static void setStartOnRegister(boolean val) { startOnRegister = val; }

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

    private static final String[] EXP_LABELS = {
            "Newcomer", "Beginner", "Intermediate", "Advanced", "Expert"
    };

    private static final String TAB_ACTIVE_LOGIN =
            "-fx-background-color: #2f89de66; -fx-text-fill: #f5fbff; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10 0 0 10; -fx-border-radius: 10 0 0 10; -fx-border-color: #9fd1ff99; -fx-border-width: 1; -fx-cursor: hand;";
    private static final String TAB_INACTIVE_LOGIN =
            "-fx-background-color: rgba(12,28,46,0.50); -fx-text-fill: #dce9f8; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10 0 0 10; -fx-border-radius: 10 0 0 10; -fx-border-color: #b8cde544; -fx-border-width: 1; -fx-cursor: hand;";
    private static final String TAB_ACTIVE_REGISTER =
            "-fx-background-color: #c8983d88; -fx-text-fill: #fff8e9; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 0 10 10 0; -fx-border-radius: 0 10 10 0; -fx-border-color: #f3d18899; -fx-border-width: 1; -fx-cursor: hand;";
    private static final String TAB_INACTIVE_REGISTER =
            "-fx-background-color: rgba(12,28,46,0.50); -fx-text-fill: #dce9f8; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 0 10 10 0; -fx-border-radius: 0 10 10 0; -fx-border-color: #b8cde544; -fx-border-width: 1; -fx-cursor: hand;";

    private String settingsStyle;
    private String loginSubmitStyle, registerSubmitStyle;
    private boolean showingLogin = true;
    private final Random random = new Random();

    // ═══════════════════════════════════════════════════════
    //  INITIALIZE
    // ═══════════════════════════════════════════════════════

    @FXML
    private void initialize() {
        // Background blur
        backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
        backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
        backgroundImage.setPreserveRatio(false);
        backgroundImage.setEffect(new GaussianBlur(8));

        vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
        vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());

        settingsStyle      = settingsButton.getStyle();
        loginSubmitStyle   = loginSubmit.getStyle();
        registerSubmitStyle = registerSubmit.getStyle();

        // ── Experience slider ──
        experienceSlider.valueProperty().addListener((obs, oldV, newV) -> {
            int idx = Math.min(newV.intValue(), EXP_LABELS.length - 1);
            experienceLabel.setText(EXP_LABELS[idx]);
        });

        // ── Falling pieces ──
        startFallingPieces();

        // ── Logo animation ──
        animateAuthLogo();

        // ── Card entrance ──
        contentCard.setOpacity(0);
        contentCard.setTranslateY(30);
        new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(contentCard.opacityProperty(), 0),
                        new KeyValue(contentCard.translateYProperty(), 30)),
                new KeyFrame(Duration.millis(900),
                        new KeyValue(contentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(contentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
        ).play();

        // ── Button hovers ──
        setupButtonHover(loginSubmit, loginSubmitStyle,
                "-fx-background-color: #7e2828; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #339dff88; -fx-border-width: 1; -fx-cursor: hand;");
        setupButtonHover(registerSubmit, registerSubmitStyle,
                "-fx-background-color: #5c4e18; -fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: #f0d00088; -fx-border-width: 1; -fx-cursor: hand;");

        // ── Settings gear ──
        settingsButton.setOpacity(0);
        FadeTransition gearFade = new FadeTransition(Duration.millis(1000), settingsButton);
        gearFade.setToValue(1);
        gearFade.setDelay(Duration.millis(1000));
        gearFade.play();
        setupGearHover();

        // ── Initial tab from Welcome screen ──
        if (startOnRegister) {
            showingLogin = false;
            loginForm.setVisible(false);
            loginForm.setOpacity(0);
            registerForm.setVisible(true);
            registerForm.setOpacity(1);
            tabLogin.setStyle(TAB_INACTIVE_LOGIN);
            tabRegister.setStyle(TAB_ACTIVE_REGISTER);
            startOnRegister = false;
        }

        // ── Dev skip button: fade in + hover ──
        devSkipButton.setOpacity(0);
        FadeTransition devFade = new FadeTransition(Duration.millis(1000), devSkipButton);
        devFade.setToValue(1);
        devFade.setDelay(Duration.millis(1200));
        devFade.play();

        String devNormal = devSkipButton.getStyle();
        String devHover  = "-fx-background-color: #ffffff18; -fx-text-fill: #ffffff88; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 12; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #ffffff30; -fx-border-width: 1;";
        setupButtonHover(devSkipButton, devNormal, devHover);
    }

    // ═══════════════════════════════════════════════════════
    //  TAB TOGGLE
    // ═══════════════════════════════════════════════════════

    @FXML
    private void onTabLoginClicked(ActionEvent event) {
        if (showingLogin) return;
        showingLogin = true;
        tabLogin.setStyle(TAB_ACTIVE_LOGIN);
        tabRegister.setStyle(TAB_INACTIVE_REGISTER);
        crossFade(registerForm, loginForm);
    }

    @FXML
    private void onTabRegisterClicked(ActionEvent event) {
        if (!showingLogin) return;
        showingLogin = false;
        tabLogin.setStyle(TAB_INACTIVE_LOGIN);
        tabRegister.setStyle(TAB_ACTIVE_REGISTER);
        crossFade(loginForm, registerForm);
    }

    private void crossFade(VBox fadeOut, VBox fadeIn) {
        FadeTransition out = new FadeTransition(Duration.millis(200), fadeOut);
        out.setToValue(0);
        out.setInterpolator(Interpolator.EASE_IN);
        out.setOnFinished(e -> {
            fadeOut.setVisible(false);
            fadeIn.setVisible(true);
            fadeIn.setOpacity(0);
            fadeIn.setTranslateY(12);
            new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(fadeIn.opacityProperty(), 0),
                            new KeyValue(fadeIn.translateYProperty(), 12)),
                    new KeyFrame(Duration.millis(300),
                            new KeyValue(fadeIn.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(fadeIn.translateYProperty(), 0, Interpolator.EASE_OUT))
            ).play();
        });
        out.play();
    }

    // ═══════════════════════════════════════════════════════
    //  FORM ACTIONS
    // ═══════════════════════════════════════════════════════

    @FXML
    private void onLoginSubmit(ActionEvent event) {
        String user = loginUsername.getText().trim();
        String pass = loginPassword.getText().trim();
        if (user.isEmpty() || pass.isEmpty()) {
            shakeNode(user.isEmpty() ? loginUsername : loginPassword);
            return;
        }
        System.out.println("Login: user=" + user);
        // TODO: actual authentication
    }

    @FXML
    private void onRegisterSubmit(ActionEvent event) {
        String user = registerUsername.getText().trim();
        String pass = registerPassword.getText().trim();
        int exp = (int) experienceSlider.getValue();
        if (user.isEmpty() || pass.isEmpty()) {
            shakeNode(user.isEmpty() ? registerUsername : registerPassword);
            return;
        }
        System.out.println("Register: user=" + user + ", experience=" + EXP_LABELS[exp]);
        // TODO: actual registration
    }

    private void shakeNode(javafx.scene.Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setInterpolator(Interpolator.LINEAR);
        shake.setOnFinished(e -> node.setTranslateX(0));
        shake.play();
    }

    @FXML
    private void onSettingsClicked(ActionEvent event) {
        de.blokus.gui.SettingsOverlay.getInstance().show(rootPane);
    }

    @FXML
    private void onDevSkipClicked(ActionEvent event) {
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

    // ═══════════════════════════════════════════════════════
    //  LOGO – cinematic breathing + floating glow
    // ═══════════════════════════════════════════════════════

    private void animateAuthLogo() {
        if (authLogo.getImage() == null) {
            authLogo.setImage(new javafx.scene.image.Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
        }

        DropShadow logoGlow = new DropShadow();
        logoGlow.setColor(Color.web("#ffffff", 0.52));
        logoGlow.setRadius(28);
        logoGlow.setSpread(0.16);
        authLogo.setEffect(logoGlow);

        ScaleTransition breathe = new ScaleTransition(Duration.millis(3600), authLogo);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.04);
        breathe.setToY(1.04);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.setAutoReverse(true);
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.play();

        TranslateTransition floatUp = new TranslateTransition(Duration.millis(3000), authLogo);
        floatUp.setFromY(0);
        floatUp.setToY(-7);
        floatUp.setAutoReverse(true);
        floatUp.setCycleCount(Animation.INDEFINITE);
        floatUp.setInterpolator(Interpolator.EASE_BOTH);
        floatUp.play();

        Timeline glowPulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(logoGlow.radiusProperty(), 20)),
                new KeyFrame(Duration.millis(1800), new KeyValue(logoGlow.radiusProperty(), 38, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(3600), new KeyValue(logoGlow.radiusProperty(), 20, Interpolator.EASE_BOTH))
        );
        glowPulse.setCycleCount(Animation.INDEFINITE);
        glowPulse.play();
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
        for (int i = 0; i < 4; i++) spawnFallingPiece();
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
        glow.setColor(Color.web("#ffffff", 0.2));
        glow.setRadius(14);
        glow.setSpread(0.06);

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
}
