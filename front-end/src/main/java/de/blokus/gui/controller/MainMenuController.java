//@author juliappl

package de.blokus.gui.controller;

import de.blokus.gui.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controller for the Main Menu screen.
 */
public class MainMenuController {

    @FXML
    private VBox rootPane;

    @FXML
    private Button createGameButton;

    @FXML
    private Button joinGameButton;

    @FXML
    private Button settingsButton;

    @FXML
    private void initialize() {
        // Initialization logic
    }

    @FXML
    private void onCreateGameClicked(ActionEvent event) {
        // TODO: Navigate to Create Game screen
        System.out.println("Create Game clicked");
    }

    @FXML
    private void onJoinGameClicked(ActionEvent event) {
        // TODO: Navigate to Join Game screen
        System.out.println("Join Game clicked");
    }

    @FXML
    private void onSettingsClicked(ActionEvent event) {
        // TODO: Navigate to Settings screen
        System.out.println("Settings clicked");
    }
}

