package de.blokus.gui;

import de.blokus.UiAnimations;
import de.blokus.network.server.NetworkManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX Application entry point for Blokus.
 */
public class BlokusApplication extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try{
                String username = de.blokus.gui.service.SessionStore.getCurrentUsername();
                if (username != null && !username.isBlank()){
                    new de.blokus.gui.service.AuthService().logout();
                    System.out.println("Logged out: " + username);
                }
            } catch (Exception e){
                System.err.println("Logout failed: " + e.getMessage());
            }
        }));
        NetworkManager.startLocalServer();

        SceneManager.switchTo(primaryStage, "WelcomeView.fxml");

        primaryStage.setTitle("Blokus");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();

        // Pre-decode all button AudioClips at volume 0 so first real click is instant
        UiAnimations.warmUpSounds();
    }

    // @author sagarip
    // Logs out the active user and clears the stored session when the application closes.
    public void stop(){
        try {
            de.blokus.gui.service.AuthService authService = new de.blokus.gui.service.AuthService();
            authService.logout();
            de.blokus.gui.service.SessionStore.clear();
            System.out.println("Application is closing");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Application is closing");
        }
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
