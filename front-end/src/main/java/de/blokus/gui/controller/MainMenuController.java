//@author juliappl

package de.blokus.gui.controller;

import java.io.IOException;
import java.util.Random;

import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import de.blokus.gui.exception.AuthenticationException;
import de.blokus.gui.service.AuthService;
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
import javafx.application.Platform;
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

    
    private final AuthService authService = new AuthService();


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
        UiAnimations.setupButtonHoverAnimation(loginSubmit);
        UiAnimations.clickButtonSound(loginSubmit);
        UiAnimations.fancyButtonSound(loginSubmit);
        UiAnimations.setupButtonHoverAnimation(registerSubmit);
        UiAnimations.clickButtonSound(registerSubmit);
        UiAnimations.fancyButtonSound(registerSubmit);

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
            tabLogin.getStyleClass().remove("auth-tab-active");
            tabRegister.getStyleClass().add("auth-tab-active");
            startOnRegister = false;
        } else {
            tabLogin.getStyleClass().add("auth-tab-active");
            tabRegister.getStyleClass().remove("auth-tab-active");
        }

        // ── Dev skip button: fade in + hover ──
        devSkipButton.setOpacity(0);
        FadeTransition devFade = new FadeTransition(Duration.millis(1000), devSkipButton);
        devFade.setToValue(1);
        devFade.setDelay(Duration.millis(1200));
        devFade.play();
        UiAnimations.setupButtonHoverAnimation(devSkipButton);
        UiAnimations.clickButtonSound(devSkipButton);
    }

    // ═══════════════════════════════════════════════════════
    //  TAB TOGGLE
    // ═══════════════════════════════════════════════════════

    @FXML
    private void onTabLoginClicked(ActionEvent event) {
        if (showingLogin) return;
        showingLogin = true;
        tabLogin.getStyleClass().add("auth-tab-active");
        tabRegister.getStyleClass().remove("auth-tab-active");
        crossFade(registerForm, loginForm);
    }

    @FXML
    private void onTabRegisterClicked(ActionEvent event) {
        if (!showingLogin) return;
        showingLogin = false;
        tabLogin.getStyleClass().remove("auth-tab-active");
        tabRegister.getStyleClass().add("auth-tab-active");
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

    //@auhtor sagarip
    @FXML
    private void onLoginSubmit(ActionEvent event) {
        System.out.println("Login button clicked");

        String username = loginUsername.getText().trim();
        String password = loginPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            shakeNode(username.isEmpty() ? loginUsername : loginPassword);
            return;
        }

        System.out.println("Sending login request for: " + username);

        new Thread(() -> {
            try {
                authService.login(username, password);

                Platform.runLater(() -> {
                    try {
                        Stage stage = SceneManager.getStage(contentCard);
                        SceneManager.switchTo(stage, "HomeView.fxml");
                    } catch (IOException e) {
                        e.printStackTrace();
                        System.out.println("Failed to open the home screen.");
                    }
                });

            } catch (AuthenticationException e) {
                Platform.runLater(() -> {
                    System.out.println(e.getMessage());
                    de.blokus.gui.Toast.showError(rootPane, e.getMessage());
                    shakeNode(loginPassword);
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    e.printStackTrace();
                    de.blokus.gui.Toast.showError(rootPane,
                    "Server is unreachable or returned an invalid response.");
                    System.out.println("Server is unreachable or returned an invalid response.");
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Platform.runLater(() ->
                        System.out.println("Login request was interrupted."));
            }
        }).start();
    }

    @FXML
    private void onRegisterSubmit(ActionEvent event) {
        System.out.println("Register button clicked");

        String username = registerUsername.getText().trim();
        String password = registerPassword.getText().trim();
        int experienceIndex = (int) experienceSlider.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            shakeNode(username.isEmpty() ? registerUsername : registerPassword);
            return;
        }

        System.out.println("Sending register request for: " + username);

        new Thread(() -> {
            try {
                authService.register(username, password);

                Platform.runLater(() -> {
                    onTabLoginClicked(null);
                    de.blokus.gui.Toast.showSuccess(rootPane,
                            "Account created — you can now log in!");
                });

            } catch (AuthenticationException e) {
                Platform.runLater(() -> {
                    System.out.println(e.getMessage());
                    de.blokus.gui.Toast.showError(rootPane, e.getMessage());
                    shakeNode(registerUsername);
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    e.printStackTrace();
                    System.out.println("Server is unreachable or returned an invalid response.");
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Platform.runLater(() ->
                        System.out.println("Registration request was interrupted."));
            }
        }).start();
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
    //  SETTINGS GEAR – Hover: brighten + slow spin
    // ═══════════════════════════════════════════════════════

    private void setupGearHover() {
        RotateTransition spin = new RotateTransition(Duration.millis(600), settingsButton);
        spin.setByAngle(90);
        spin.setInterpolator(Interpolator.EASE_BOTH);

        settingsButton.setOnMouseEntered(e -> {
            settingsButton.getStyleClass().add("settings-button-hover");
            spin.playFromStart();
        });
        settingsButton.setOnMouseExited(e -> settingsButton.getStyleClass().remove("settings-button-hover"));
    }
    //@auhtor sagarip
    // to give optical feedback. Moves left and right if wrong password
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
}
