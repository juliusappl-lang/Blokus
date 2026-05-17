package de.blokus.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Utility class to switch between different FXML views.
 *
 * @author juliappl
 */
public class SceneManager {

    private static final String VIEWS_PATH = "/de/blokus/gui/views/";

    private static String currentFXML = "";

    /**
     * Load an FXML file and set it as the current scene root.
     *
     * @author juliappl
     */
    public static void switchTo(Stage stage, String fxmlFile) throws IOException {
        currentFXML = fxmlFile;
        Parent root = FXMLLoader.load(
                SceneManager.class.getResource(VIEWS_PATH + fxmlFile));

        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1024, 768);
            scene.getStylesheets().add(
                    SceneManager.class.getResource("/de/blokus/gui/css/style.css").toExternalForm());
            stage.setScene(scene);
            ThemeManager.bindScene(scene);
        } else {
            scene.setRoot(root);
            ThemeManager.applyToScene();
        }

        updateMusic();
    }

    /**
     * Updates the music according to the current scene.
     *
     * @author juliappl
     */
    public static void updateMusic() {
        String fxml = currentFXML.toLowerCase();
        boolean isGame = fxml.contains("gameview") || fxml.contains("trigon") || fxml.contains("transition");
        SoundManager.getInstance().updateBackgroundMusic(ThemeManager.getActiveTheme(), isGame);
    }

    /**
     * Get the Stage from any controller's root node.
     *
     * @author juliappl
     */
    public static Stage getStage(javafx.scene.Node node) {
        return (Stage) node.getScene().getWindow();
    }
}

