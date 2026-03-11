package de.blokus.gui.controller;

import de.blokus.gui.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controller for the Welcome / Start screen.
 */
public class WelcomeController {

    @FXML
    private VBox rootPane;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    @FXML
    private void initialize() {
        // Initialization logic
    }

    @FXML
    private void onLoginClicked(ActionEvent event) {
        try {
            Stage stage = SceneManager.getStage(rootPane);
            SceneManager.switchTo(stage, "MainMenuView.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onRegisterClicked(ActionEvent event) {
        // TODO: Navigate to Register screen
        System.out.println("Register clicked");
    }
}

