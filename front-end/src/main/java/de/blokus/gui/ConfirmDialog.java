package de.blokus.gui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Glass-styled confirmation dialog overlay.
 *
 * @author juliappl
 */
public final class ConfirmDialog {

    private static final String ID_BACKDROP = "confirmDialogBackdrop";
    private static final Duration ANIM_IN  = Duration.millis(240);
    private static final Duration ANIM_OUT = Duration.millis(180);

    private ConfirmDialog() {}

    /**
     * Shows a modal confirmation dialog on top of the given StackPane.
     *
     * @author juliappl
     */
    public static void show(StackPane root, String title, String message,
                            String confirmText, String cancelText, Runnable onConfirm) {
        if (root == null || root.lookup("#" + ID_BACKDROP) != null) return;

        Pane backdrop = buildBackdrop(root);
        VBox card = buildCard(title, message);

        Button cancelBtn  = buildCancelButton(cancelText);
        Button confirmBtn = buildConfirmButton(confirmText);
        HBox buttonRow = new HBox(14, cancelBtn, confirmBtn);
        buttonRow.setAlignment(Pos.CENTER);
        card.getChildren().add(buttonRow);

        StackPane.setAlignment(card, Pos.CENTER);
        root.getChildren().addAll(backdrop, card);

        playEnter(backdrop, card);

        Runnable dismiss = () -> playExit(root, backdrop, card);
        backdrop.setOnMouseClicked(e -> dismiss.run());
        cancelBtn.setOnAction(e -> dismiss.run());
        confirmBtn.setOnAction(e -> {
            dismiss.run();
            if (onConfirm != null) onConfirm.run();
        });
    }

    /**
     * Builds the dimming backdrop that fills the StackPane and absorbs clicks.
     *
     * @author juliappl
     */
    private static Pane buildBackdrop(StackPane root) {
        Pane backdrop = new Pane();
        backdrop.setId(ID_BACKDROP);
        backdrop.setStyle("-fx-background-color: rgba(0, 0, 10, 0.55);");
        backdrop.prefWidthProperty().bind(root.widthProperty());
        backdrop.prefHeightProperty().bind(root.heightProperty());
        return backdrop;
    }

    /**
     * Builds the centered glass card containing title and message.
     *
     * @author juliappl
     */
    private static VBox buildCard(String title, String message) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("game-panel-title");
        titleLabel.setStyle("-fx-font-size: 22px;");

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("game-score-name");
        messageLabel.setWrapText(true);
        messageLabel.setStyle("-fx-font-size: 15px; -fx-text-alignment: center;");
        messageLabel.setMaxWidth(360);

        VBox card = new VBox(18, titleLabel, messageLabel);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28, 36, 24, 36));
        card.setMaxWidth(440);
        card.setMaxHeight(220);
        card.getStyleClass().add("game-card");
        return card;
    }

    /**
     * Builds the cancel button (red back-style).
     *
     * @author juliappl
     */
    private static Button buildCancelButton(String text) {
        Button btn = new Button(text);
        if ("Stay".equalsIgnoreCase(text)) {
            btn.getStyleClass().add("game-Confirm-Button"); // Green-style
        } else {
            btn.getStyleClass().add("game-back-btn");
        }
        btn.setStyle("-fx-font-size: 14px; -fx-padding: 10 26;");
        return btn;
    }

    /**
     * Builds the confirm button (green confirm-style).
     *
     * @author juliappl
     */
    private static Button buildConfirmButton(String text) {
        Button btn = new Button(text);
        if ("Leave".equalsIgnoreCase(text)) {
            btn.getStyleClass().add("game-back-btn"); // Red-style
        } else {
            btn.getStyleClass().add("game-Confirm-Button");
        }
        btn.setStyle("-fx-font-size: 14px; -fx-padding: 10 26;");
        return btn;
    }

    /**
     * Plays the fade + scale-up entry animation for backdrop and card.
     *
     * @author juliappl
     */
    private static void playEnter(Pane backdrop, VBox card) {
        backdrop.setOpacity(0);
        card.setOpacity(0);
        card.setScaleX(0.92);
        card.setScaleY(0.92);

        FadeTransition backdropFade = new FadeTransition(ANIM_IN, backdrop);
        backdropFade.setToValue(1);
        FadeTransition cardFade = new FadeTransition(ANIM_IN, card);
        cardFade.setToValue(1);
        ScaleTransition cardScale = new ScaleTransition(ANIM_IN, card);
        cardScale.setToX(1);
        cardScale.setToY(1);

        new ParallelTransition(backdropFade, cardFade, cardScale).play();
    }

    /**
     * Plays the fade + scale-down exit animation, then removes overlay nodes.
     *
     * @author juliappl
     */
    private static void playExit(StackPane root, Pane backdrop, VBox card) {
        FadeTransition backdropFade = new FadeTransition(ANIM_OUT, backdrop);
        backdropFade.setToValue(0);
        FadeTransition cardFade = new FadeTransition(ANIM_OUT, card);
        cardFade.setToValue(0);
        ScaleTransition cardShrink = new ScaleTransition(ANIM_OUT, card);
        cardShrink.setToX(0.94);
        cardShrink.setToY(0.94);

        ParallelTransition exit = new ParallelTransition(backdropFade, cardFade, cardShrink);
        exit.setOnFinished(e -> root.getChildren().removeAll(backdrop, card));
        exit.play();
    }
}
