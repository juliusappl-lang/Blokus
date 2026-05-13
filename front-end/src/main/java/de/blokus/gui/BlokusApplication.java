package de.blokus.gui;

import de.blokus.network.server.NetworkManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
        SoundManager.getInstance().playBackgroundMusic();
        Parent root = FXMLLoader.load(
                getClass().getResource("/de/blokus/gui/views/WelcomeView.fxml"));

        Scene scene = new Scene(root, 1024, 768);
        scene.getStylesheets().add(
                getClass().getResource("/de/blokus/gui/css/style.css").toExternalForm());

        ThemeManager.bindScene(scene);
        primaryStage.setTitle("Blokus");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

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

