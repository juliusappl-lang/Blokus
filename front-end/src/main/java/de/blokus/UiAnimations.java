package de.blokus;

// @author lohuber

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public final class UiAnimations {

    private UiAnimations() {
    }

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

    public static void animateFromBottom(Node node) {
        node.setOpacity(0);
        node.setTranslateY(80); // weiter unten starten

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


}