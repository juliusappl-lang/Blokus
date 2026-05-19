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
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public final class DeleteAccountDialog {

    private static final String ID_BACKDROP = "deleteAccountDialogBackdrop";
    private static final Duration ANIM_IN = Duration.millis(240);
    private static final Duration ANIM_OUT = Duration.millis(180);

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @author lohuber
     */
    private DeleteAccountDialog() {}

    /**
     * Shows the delete account confirmation dialog and runs the callback on confirmation.
     *
     * @author lohuber
     */
    public static void show(StackPane root, Runnable onYes) {
        if (root == null || root.lookup("#" + ID_BACKDROP) != null) return;

        Pane backdrop = buildBackdrop(root);
        VBox card = buildCard(onYes, root, backdrop);

        StackPane.setAlignment(card, Pos.CENTER);
        root.getChildren().addAll(backdrop, card);

        playEnter(backdrop, card);
    }

    /**
     * Builds the semi-transparent backdrop pane that covers the root.
     *
     * @author lohuber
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
     * Builds the dialog card with the confirmation question and Yes/No buttons.
     *
     * @author lohuber
     */
    private static VBox buildCard(Runnable onYes, StackPane root, Pane backdrop) {
        Label questionLabel = new Label("Are you sure you want to delete your account?");
        questionLabel.getStyleClass().add("game-panel-title");
        questionLabel.setWrapText(true);
        questionLabel.setTextAlignment(TextAlignment.CENTER);
        questionLabel.setAlignment(Pos.CENTER);
        questionLabel.setMaxWidth(280);
        questionLabel.setMinHeight(Region.USE_PREF_SIZE);
        questionLabel.setStyle("-fx-font-size: 22px;");

        Button noButton = new Button("No");
        noButton.getStyleClass().add("game-back-btn");
        noButton.setStyle("-fx-font-size: 14px; -fx-padding: 10 26;");

        Button yesButton = new Button("Yes");
        yesButton.getStyleClass().add("game-Confirm-Button");
        yesButton.setStyle("-fx-font-size: 14px; -fx-padding: 10 26;");

        HBox buttonRow = new HBox(14, noButton, yesButton);
        buttonRow.setAlignment(Pos.CENTER);

        VBox dialogBox = new VBox(18, questionLabel, buttonRow);
        dialogBox.setAlignment(Pos.CENTER);
        dialogBox.setPadding(new Insets(28, 36, 24, 36));
        dialogBox.setMaxWidth(360);
        dialogBox.setMaxHeight(Region.USE_PREF_SIZE);
        dialogBox.getStyleClass().add("game-card");

        Runnable close = () -> playExit(root, backdrop, dialogBox);
        backdrop.setOnMouseClicked(e -> close.run());
        noButton.setOnAction(e -> close.run());
        yesButton.setOnAction(e -> {
            close.run();
            if (onYes != null) onYes.run();
        });

        return dialogBox;
    }

    /**
     * Plays the enter animation that fades in the backdrop and scales the card up.
     *
     * @author lohuber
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
     * Plays the exit animation and removes the dialog nodes from the root when finished.
     *
     * @author lohuber
     */
    private static void playExit(StackPane root, Pane backdrop, VBox card) {
        FadeTransition backdropFade = new FadeTransition(ANIM_OUT, backdrop);
        backdropFade.setToValue(0);

        if (card == null) {
            backdropFade.setOnFinished(e -> root.getChildren().remove(backdrop));
            backdropFade.play();
            return;
        }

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
