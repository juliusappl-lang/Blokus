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
 * Utility class for displaying glass-styled toast notifications on any
 * {@link StackPane}. Toasts slide in from above, hold for a configurable
 * duration, then slide out and remove themselves automatically.
 *
 * @author juliappl
 */
public final class Toast {

    /**
     * Visual style of the toast — drives the icon and accent color.
     *
     * @author juliappl
     */
    public enum Style { SUCCESS, INFO, ERROR }

    private static final Duration DEFAULT_DURATION = Duration.seconds(3);
    private static final Duration ANIM_IN  = Duration.millis(260);
    private static final Duration ANIM_OUT = Duration.millis(220);
    private static final double   SLIDE_OFFSET = -30;

    private Toast() {}

    /**
     * Shows a green success toast for the default duration.
     *
     * @param root    the {@link StackPane} to display the toast on
     * @param message the text to show
     * @author juliappl
     */
    public static void showSuccess(StackPane root, String message) {
        show(root, message, Style.SUCCESS, DEFAULT_DURATION);
    }

    /**
     * Shows a blue info toast for the default duration.
     *
     * @param root    the {@link StackPane} to display the toast on
     * @param message the text to show
     * @author juliappl
     */
    public static void showInfo(StackPane root, String message) {
        show(root, message, Style.INFO, DEFAULT_DURATION);
    }

    /**
     * Shows a red error toast for the default duration.
     *
     * @param root    the {@link StackPane} to display the toast on
     * @param message the text to show
     * @author juliappl
     */
    public static void showError(StackPane root, String message) {
        show(root, message, Style.ERROR, DEFAULT_DURATION);
    }

    /**
     * Builds and animates a toast card on top of the given {@link StackPane}.
     * The card slides in from above, holds for {@code visibleFor}, then slides out
     * and removes itself.
     *
     * @param root       the parent pane
     * @param message    the text to display
     * @param style      controls icon and accent color
     * @param visibleFor how long the toast stays visible before sliding out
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
     * Constructs the icon + text card and applies the style-specific accent color.
     *
     * @param message the text to display
     * @param style   determines the icon and border color
     * @return the configured card {@link HBox}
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
     * Plays the slide-in → hold → slide-out animation sequence, then removes
     * {@code card} from {@code root}.
     *
     * @param root       the parent pane
     * @param card       the toast card to animate
     * @param visibleFor the hold duration between in and out animations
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
     * Creates a fade transition to the given target opacity.
     *
     * @param card the node to fade
     * @param d    transition duration
     * @param to   target opacity (0.0–1.0)
     * @return the configured {@link FadeTransition}
     * @author juliappl
     */
    private static FadeTransition fade(HBox card, Duration d, double to) {
        FadeTransition ft = new FadeTransition(d, card);
        ft.setToValue(to);
        return ft;
    }

    /**
     * Creates a vertical slide transition to the given Y offset.
     *
     * @param card the node to slide
     * @param d    transition duration
     * @param toY  target {@code translateY} value in pixels
     * @return the configured {@link TranslateTransition}
     * @author juliappl
     */
    private static TranslateTransition slide(HBox card, Duration d, double toY) {
        TranslateTransition tt = new TranslateTransition(d, card);
        tt.setToY(toY);
        return tt;
    }

    /**
     * Returns the Unicode icon character for the given toast style.
     *
     * @param style the toast style
     * @return a single-character icon string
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
     * Returns the CSS rgba accent color string for the given toast style.
     *
     * @param style the toast style
     * @return a CSS color string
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
