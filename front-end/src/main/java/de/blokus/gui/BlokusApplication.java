package de.blokus.gui;

import de.blokus.UiAnimations;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.network.server.NetworkManager;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX Application entry point for Blokus.
 * 
 *  @author lohuber
 */
public class BlokusApplication extends Application {

    private static final Logger LOG = Logger.getLogger(BlokusApplication.class.getName());

    @Override
    public void start(Stage primaryStage) throws Exception {

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                String username = SessionStore.getCurrentUsername();
                if (username != null && !username.isBlank()) {
                    new AuthService().logout();
                    LOG.log(Level.INFO, "Logged out: {0}", username);
                }
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Logout failed during shutdown hook", e);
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

    /**
     * Logs out the active user and clears the stored session when the application closes.
     *
     * @author sagarip
     */
    public void stop() {
        try {
            AuthService authService = new AuthService();
            authService.logout();
            SessionStore.clear();
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Logout failed during application close", e);
        }
        LOG.info("Application is closing");
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
