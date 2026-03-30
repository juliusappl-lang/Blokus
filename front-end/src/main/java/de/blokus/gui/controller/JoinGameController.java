package de.blokus.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import de.blokus.gui.SceneManager;

public class JoinGameController {
    @FXML private StackPane rootpane;
    @FXML private ImageView logoImage;
    @FXML private TextField ipField;
    @FXML private Button joinButton;

    @FXML
    private void initialize() {
        // Set logo image
        if (logoImage.getImage() == null) {
            logoImage.setImage(new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
        }
    }

    @FXML
    private void onJoinClicked() {
        String ip = ipField.getText();
        // TODO: Verbindung zum Server herstellen
        // Beispiel: SceneManager.switchTo(stage, "GameLobbyView.fxml");
    }
}

