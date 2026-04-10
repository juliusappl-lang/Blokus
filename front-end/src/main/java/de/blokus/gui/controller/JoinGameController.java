package de.blokus.gui.controller;

import java.io.IOException;

import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class JoinGameController {

    @FXML private StackPane rootpane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;
    @FXML private VBox joinLogoBox;
    @FXML private VBox joinContentCard;
    @FXML private ImageView logoImage;
    @FXML private TextField ipField;
    @FXML private Button joinButton;
    @FXML private Button backToMainMenuButton;
    @FXML private Button refreshButton;

    @FXML
    private void initialize() {
        setupBackground();
        setupLogo();
        setupContentEntry();
        setupButtons();
        startFallingPieces();
    }

    private void setupBackground() {
        if (backgroundImage != null && rootpane != null) {
            backgroundImage.fitWidthProperty().bind(rootpane.widthProperty());
            backgroundImage.fitHeightProperty().bind(rootpane.heightProperty());
            backgroundImage.setPreserveRatio(false);
            backgroundImage.setEffect(new GaussianBlur(8));
            backgroundImage.setPickOnBounds(false);
        }

        if (vignetteLayer != null && rootpane != null) {
            vignetteLayer.prefWidthProperty().bind(rootpane.widthProperty());
            vignetteLayer.prefHeightProperty().bind(rootpane.heightProperty());
        }

        if (particleLayer != null && rootpane != null) {
            particleLayer.prefWidthProperty().bind(rootpane.widthProperty());
            particleLayer.prefHeightProperty().bind(rootpane.heightProperty());
        }
    }

    private void setupLogo() {
        if (logoImage != null && logoImage.getImage() == null) {
            Image logo = new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm());
            logoImage.setImage(logo);
        }
    }

    private void setupContentEntry() {
        if (joinContentCard == null) {
            return;
        }

        joinContentCard.setOpacity(0);
        joinContentCard.setTranslateY(28);
        new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(joinContentCard.opacityProperty(), 0),
                        new KeyValue(joinContentCard.translateYProperty(), 28)),
                new KeyFrame(Duration.millis(700),
                        new KeyValue(joinContentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(joinContentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
        ).play();
    }

    private void setupButtons() {
        UiAnimations.setupButtonHoverAnimation(joinButton);
        if (backToMainMenuButton != null) {
            UiAnimations.setupButtonHoverAnimation(backToMainMenuButton);
        }
        if (refreshButton != null) {
            UiAnimations.setupButtonHoverAnimation(refreshButton);
        }
    }

    @FXML
    private void onJoinClicked() {
        String ip = ipField != null ? ipField.getText() : null;
        if (ip == null || ip.trim().isEmpty()) {
            return;
        }

        try {
            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "LobbyView.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onBackToMainMenuClicked() {
        try {
            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "WelcomeView.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onRefreshClicked() {
        ipField.clear();
    }

    private void startFallingPieces() {
        if (particleLayer != null && rootpane != null) {
            BackgroundAnimations.startFallingPieces(particleLayer, rootpane);
        }
    }
}
