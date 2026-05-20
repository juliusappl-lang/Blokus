package de.blokus;

import de.blokus.gui.ThemeManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.effect.DropShadow;
import javafx.scene.media.AudioClip;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import de.blokus.gui.SoundManager;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.util.Duration;

public final class UiAnimations {

    private static final Logger LOG = Logger.getLogger(UiAnimations.class.getName());

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @author lohuber
     */
    private UiAnimations() {
    }

    /**
     * Applies hover scale and glow effect to buttons to improve affordance.
     *
     * @author lohuber
     */
    public static void setupButtonHoverAnimation(ButtonBase  btn) {
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(180), btn);
        scaleUp.setToX(1.04);
        scaleUp.setToY(1.04);
        scaleUp.setInterpolator(Interpolator.EASE_OUT);
        
        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(180), btn);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);
        scaleDown.setInterpolator(Interpolator.EASE_OUT);

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#ffffff", 0.2));
        glow.setRadius(14);
        glow.setSpread(0.06);

        btn.setOnMouseEntered(e -> {
            scaleUp.playFromStart();
            btn.setEffect(glow);
        });

        btn.setOnMouseExited(e -> {
            scaleDown.playFromStart();
            btn.setEffect(null);
        });
    }

    /**
     * Animates a node entering from below with a fade-in and slide-up effect.
     *
     * @author lohuber
     */
    public static void animateFromBottom(Node node) {
        node.setOpacity(0);
        node.setTranslateY(80); 

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(node.opacityProperty(), 0),
                        new KeyValue(node.translateYProperty(), 80)
                ),
                new KeyFrame(Duration.millis(700),
                        new KeyValue(node.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(node.translateYProperty(), 0, Interpolator.EASE_OUT)
                )
        );
        tl.play();
    }


    private static final AudioClip FANCY_SOUND = loadSound("/de/blokus/sounds/fancy-button.mp3");
    private static final AudioClip CLICK_SOUND = loadSound("/de/blokus/sounds/universal-button.mp3");
    private static final AudioClip RETRO_FANCY_SOUND = loadSound("/de/blokus/sounds/retro-fancy-button.mp3");
    private static final AudioClip RETRO_CLICK_SOUND = loadSound("/de/blokus/sounds/retro-universal-button.mp3");
    private static final AudioClip FUTURE_FANCY_SOUND = loadSound("/de/blokus/sounds/future-fancy-Button.mp3");
    private static final AudioClip FUTURE_CLICK_SOUND = loadSound("/de/blokus/sounds/future-universal-button.mp3");

    /**
     * Loads an AudioClip from the given resource path or returns null on failure.
     *
     * @author lohuber
     */
    private static AudioClip loadSound(String path) {
        try {
            return new AudioClip(UiAnimations.class.getResource(path).toExternalForm());
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Sound not found: " + path, e);
            return null;
        }
    }

    /**
     * Pre-decodes all button AudioClips by playing them once at volume 0.
     * Call this once during app startup to eliminate first-play MP3 decode latency.
     *
     * @author lohuber
     */
    public static void warmUpSounds() {
        AudioClip[] clips = {
                FANCY_SOUND,
                CLICK_SOUND,
                RETRO_FANCY_SOUND,
                RETRO_CLICK_SOUND,
                FUTURE_FANCY_SOUND,
                FUTURE_CLICK_SOUND
        };
        for (AudioClip clip : clips) {
            if (clip != null) {
                clip.setVolume(0.0);
                clip.play();
            }
        }
    }

    /**
     * Attaches the universal click sound to the given button.
     *
     * @author lohuber
     */
    public static void clickButtonSound(ButtonBase button) {
        if (button == null) return;
        if (!button.getStyleClass().contains("universal-button")) {
            button.getStyleClass().add("universal-button");
        }
        button.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            AudioClip sound = getClickSound();
            if (sound != null) {
                sound.setVolume(SoundManager.getInstance().getFinalEffectsVolume());
                sound.play();
            }
        });
    }

    /**
     * Attaches the fancy click sound to the given button.
     *
     * @author lohuber
     */
    public static void fancyButtonSound(ButtonBase button) {
        if (button == null) return;
        if (!button.getStyleClass().contains("fancybutton")) {
            button.getStyleClass().add("fancybutton");
        }
        button.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            AudioClip sound = getFancySound();
            if (sound != null) {
                sound.setVolume(SoundManager.getInstance().getFinalEffectsVolume());
                sound.play();
            }
        });
    }

    /**
     * Returns the click sound AudioClip that matches the currently active theme.
     *
     * @author lohuber
     */
    private static AudioClip getClickSound() {
        if (ThemeManager.RETRO.equals(ThemeManager.getActiveTheme())) {
            return RETRO_CLICK_SOUND;
        }
        if (ThemeManager.FUTURE.equals(ThemeManager.getActiveTheme())) {
            return FUTURE_CLICK_SOUND;
        }
        return CLICK_SOUND;
    }

    /**
     * Returns the fancy sound AudioClip that matches the currently active theme.
     *
     * @author lohuber
     */
    private static AudioClip getFancySound() {
        if (ThemeManager.RETRO.equals(ThemeManager.getActiveTheme())) {
            return RETRO_FANCY_SOUND;
        }
        if (ThemeManager.FUTURE.equals(ThemeManager.getActiveTheme())) {
            return FUTURE_FANCY_SOUND;
        }
        return FANCY_SOUND;
    }
}
