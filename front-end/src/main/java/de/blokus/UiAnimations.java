package de.blokus;

// @author lohuber

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.effect.DropShadow;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public final class UiAnimations {

    private UiAnimations() {
    }

    // Apply hover scale and glow effect to buttons to improve affordance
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

    // Animate a node entering from below with fade-in and slide-up effect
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

    private static AudioClip loadSound(String path) {
    try {
        return new AudioClip(UiAnimations.class.getResource(path).toExternalForm());
    } catch (Exception e) {
        System.out.println("Sound not found: " + path);
        return null;
    }
}

    public static void clickButtonSound(ButtonBase button) {
    if (button == null) return;

    button.addEventHandler(ActionEvent.ACTION, e -> {
        if (CLICK_SOUND != null) {
            CLICK_SOUND.play();
          
        }
    });
}

    public static void fancyButtonSound(ButtonBase button) {
    if (button == null) return;

    button.addEventHandler(ActionEvent.ACTION, e -> {
        if (FANCY_SOUND != null) {
            FANCY_SOUND.play();
        }
    });
}
}