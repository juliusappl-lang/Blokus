package de.blokus.gui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Glass-styled toast notification
 * @author juliappl
 */
public final class Toast {

    /** Visual style of the toast — drives icon and accent colour. */
    public enum Style { SUCCESS, INFO, ERROR }

    private static final Duration DEFAULT_DURATION = Duration.seconds(3);
    private static final Duration ANIM_IN  = Duration.millis(260);
    private static final Duration ANIM_OUT = Duration.millis(220);
    private static final double   SLIDE_OFFSET = -30;

    private Toast() {}

    /**
     * Shows a green success toast for the default duration.
     * @author juliappl
     */
    public static void showSuccess(StackPane root, String message) {
        show(root, message, Style.SUCCESS, DEFAULT_DURATION);
    }

    /**
     * Shows a blue info toast for the default duration.
     * @author juliappl
     */
    public static void showInfo(StackPane root, String message) {
        show(root, message, Style.INFO, DEFAULT_DURATION);
    }

    /**
     * Shows a red error toast for the default duration.
     * @author juliappl
     */
    public static void showError(StackPane root, String message) {
        show(root, message, Style.ERROR, DEFAULT_DURATION);
    }

    /**
     * Builds and animates a toast card on top of the given StackPane.
     * The card slides in from above, holds for the given duration, then slides out.
     * @author juliappl
     */
    public static void show(StackPane root, String message, Style style, Duration visibleFor) {
        if (root == null) return;

        HBox card = buildCard(message, style);
        StackPane.setAlignment(card, Pos.TOP_CENTER);
        StackPane.setMargin(card, new Insets(28, 0, 0, 0));
        card.setMouseTransparent(true);
        card.setOpacity(0);
        card.setTranslateY(SLIDE_OFFSET);

        root.getChildren().add(card);
        card.toFront();

        playLifecycle(root, card, visibleFor);
    }

    /**
     * Constructs the icon + text card and applies the style-specific accent colour.
     * @author juliappl
     */
    private static HBox buildCard(String message, Style style) {
        String icon   = iconFor(style);
        String accent = accentFor(style);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: 800;" +
            "-fx-text-fill: " + accent + ";" +
            "-fx-effect: dropshadow(gaussian, " + accent + ", 10, 0.30, 0, 0);"
        );

        Label textLabel = new Label(message);
        textLabel.getStyleClass().add("game-score-name");
        textLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 700;");

        HBox card = new HBox(12, iconLabel, textLabel);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12, 22, 12, 18));
        card.setMaxWidth(420);
        card.setMaxHeight(56);
        card.getStyleClass().add("game-card");
        card.setStyle("-fx-border-color: " + accent + "; -fx-border-width: 1.4;");
        return card;
    }

    /**
     * Plays the slide-in → hold → slide-out animation, then removes the card.
     * @author juliappl
     */
    private static void playLifecycle(StackPane root, HBox card, Duration visibleFor) {
        ParallelTransition enter = new ParallelTransition(
                fade(card, ANIM_IN, 1),
                slide(card, ANIM_IN, 0));

        PauseTransition hold = new PauseTransition(visibleFor);

        ParallelTransition exit = new ParallelTransition(
                fade(card, ANIM_OUT, 0),
                slide(card, ANIM_OUT, SLIDE_OFFSET));

        SequentialTransition seq = new SequentialTransition(enter, hold, exit);
        seq.setOnFinished(e -> root.getChildren().remove(card));
        seq.play();
    }

    /**
     * Helper: fade-transition to the given target opacity.
     * @author juliappl
     */
    private static FadeTransition fade(HBox card, Duration d, double to) {
        FadeTransition ft = new FadeTransition(d, card);
        ft.setToValue(to);
        return ft;
    }

    /**
     * Helper: vertical slide-transition to the given target Y offset.
     * @author juliappl
     */
    private static TranslateTransition slide(HBox card, Duration d, double toY) {
        TranslateTransition tt = new TranslateTransition(d, card);
        tt.setToY(toY);
        return tt;
    }

    /**
     * Returns the unicode icon for the given toast style.
     * @author juliappl
     */
    private static String iconFor(Style style) {
        return switch (style) {
            case SUCCESS -> "✓";
            case ERROR   -> "✕";
            case INFO    -> "ℹ";
        };
    }

    /**
     * Returns the rgba accent colour for the given toast style.
     * @author juliappl
     */
    private static String accentFor(Style style) {
        return switch (style) {
            case SUCCESS -> "rgba(57, 255, 167, 0.95)";
            case ERROR   -> "rgba(252, 80, 80, 0.95)";
            case INFO    -> "rgba(120, 190, 255, 0.95)";
        };
    }
}
