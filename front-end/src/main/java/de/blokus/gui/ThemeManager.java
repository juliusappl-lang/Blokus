package de.blokus.gui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.paint.Color;

public final class ThemeManager {

    public static final String CLASSIC = "classic";
    public static final String RETRO   = "retro";
    public static final String FUTURE  = "future";

    private static String activeTheme = CLASSIC;
    private static Scene  boundScene  = null;

    private static final Color[] COLORS_CLASSIC = {
        Color.web("#339dff"),
        Color.web("#f0d000"),
        Color.web("#e8304a"),
        Color.web("#2ae88a")
    };

    private static final Color[] COLORS_RETRO = {
        Color.web("#4a7fcb"),   // dusty blue
        Color.web("#c8913a"),   // amber
        Color.web("#b34040"),   // brick red
        Color.web("#5a9e5a")    // forest green
    };
// Colors inspired by 80s neon aesthetics
// author lohuber
    private static final Color[] COLORS_FUTURE = {
        Color.web("#00a8ff"),
        Color.web("#ff174d"),
        Color.web("#00ff72"),
        Color.web("#ffe600")
    };

    private ThemeManager() {}

    /** Called once by SceneManager when the Scene is first created.
     *
     * @author juliappl
     */
    public static void bindScene(Scene scene) {
        boundScene = scene;
        applyToScene();
    }

    /** Switches theme and immediately updates the bound Scene's stylesheets.
     *
     * @author juliappl
     */
    public static void apply(String themeKey) {
        activeTheme = (themeKey != null) ? themeKey : CLASSIC;
        applyToScene();
        SceneManager.updateMusic();
    }

    public static String getActiveTheme() {
        return activeTheme;
    }

    public static Color[] getPlayerColors() {
        if (RETRO.equals(activeTheme)) return COLORS_RETRO;
        if (FUTURE.equals(activeTheme)) return COLORS_FUTURE;
        return COLORS_CLASSIC;
    }

    /** Re-applies the current theme stylesheet to the bound scene.
     *
     * @author juliappl
     */
    public static void applyToScene() {
        if (boundScene == null) return;
        Runnable update = () -> {
            while (boundScene.getStylesheets().size() > 1) {
                boundScene.getStylesheets().remove(1);
            }
            if (RETRO.equals(activeTheme)) {
                String url = ThemeManager.class.getResource("/de/blokus/gui/css/theme-retro.css").toExternalForm();
                boundScene.getStylesheets().add(url);
            } else if (FUTURE.equals(activeTheme)) {
                String url = ThemeManager.class.getResource("css/future.css").toExternalForm();
                boundScene.getStylesheets().add(url);
            }

            if (boundScene.getRoot() != null) {
                boundScene.getRoot().applyCss();

                String imgName = RETRO.equals(activeTheme)
                        ? "BackGround-Retro.png"
                        : FUTURE.equals(activeTheme)
                                ? "Background-Future.png"
                                : "BackGround.png";
                java.net.URL imgUrl = ThemeManager.class.getResource("/de/blokus/images/" + imgName);
                if (imgUrl != null) {
                    javafx.scene.image.Image bg = new javafx.scene.image.Image(imgUrl.toExternalForm());
                    for (String selector : new String[] { "#backgroundImage", "#backgroundimage" }) {
                        for (javafx.scene.Node n : boundScene.getRoot().lookupAll(selector)) {
                            if (n instanceof javafx.scene.image.ImageView iv) {
                                iv.setImage(bg);
                            }
                        }
                    }
                }
            }
        };
        if (Platform.isFxApplicationThread()) {
            update.run();
        } else {
            Platform.runLater(update);
        }
    }
}
