package de.blokus.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Popup overlay for configuring the round-based mode sequence.
 * Adapts visually to the active theme (Classic / Future / Retro).
 * Calls onConfirm with the selected variant list when the user closes it.
 */
public class RoundSetupOverlay {

    private static final List<String> ALL_MODES = List.of("Classic", "Junior", "Duo", "Trigon");
    private static final List<String> MODES_4P = List.of("Classic", "Trigon");
    private static final List<String> MODES_2P = List.of("Junior", "Duo");

    private final List<ComboBox<String>> roundCombos = new ArrayList<>();
    private VBox roundRowsContainer;
    private int lobbyPlayerCount = 1;

    /**
     * Returns the player count required by the given game mode.
     *
     * @author lohuber
     */
    private static int playerCount(String mode) {
        if (mode == null) return 4;
        return ("Junior".equals(mode) || "Duo".equals(mode)) ? 2 : 4;
    }

    /**
     * Returns the list of game modes allowed for the given player count.
     *
     * @author lohuber
     */
    private static List<String> allowedModesFor(int playerCount) {
        return playerCount == 2 ? MODES_2P : MODES_4P;
    }

    /**
     * Shows the round setup overlay populated with the initial mode sequence.
     *
     * @author lohuber
     */
    public void show(StackPane root, List<String> initial, int playerCount, Consumer<List<String>> onConfirm) {
        if (root.lookup("#roundSetupBackdrop") != null) return;
        roundCombos.clear();
        lobbyPlayerCount = playerCount;

        Pane backdrop = new Pane();
        backdrop.setId("roundSetupBackdrop");
        backdrop.getStyleClass().add("round-setup-backdrop");
        backdrop.prefWidthProperty().bind(root.widthProperty());
        backdrop.prefHeightProperty().bind(root.heightProperty());

        VBox card = buildCard(root, backdrop, initial, playerCount, onConfirm);
        card.setMaxWidth(500);
        card.setMaxHeight(480);
        StackPane.setAlignment(card, Pos.CENTER);

        backdrop.setOpacity(0);
        card.setOpacity(0);
        card.setScaleX(0.90);
        card.setScaleY(0.90);

        root.getChildren().addAll(backdrop, card);

        FadeTransition bf = new FadeTransition(Duration.millis(220), backdrop);
        bf.setToValue(1);
        bf.play();

        new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(card.opacityProperty(), 0),
                        new KeyValue(card.scaleXProperty(), 0.90),
                        new KeyValue(card.scaleYProperty(), 0.90)),
                new KeyFrame(Duration.millis(320),
                        new KeyValue(card.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.scaleXProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.scaleYProperty(), 1, Interpolator.EASE_OUT))
        ).play();
    }

    /**
     * Closes the overlay with a fade animation and reports the selected variant list.
     *
     * @author lohuber
     */
    private void dismiss(StackPane root, Pane backdrop, Consumer<List<String>> onConfirm) {
        onConfirm.accept(buildVariantList());

        javafx.scene.Node card = null;
        for (javafx.scene.Node n : root.getChildren()) {
            if ("roundSetupCard".equals(n.getId())) { card = n; break; }
        }

        javafx.scene.Node finalCard = card;
        FadeTransition bf = new FadeTransition(Duration.millis(180), backdrop);
        bf.setToValue(0);

        if (card != null) {
            Timeline cardOut = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(card.opacityProperty(), 1),
                            new KeyValue(card.scaleXProperty(), 1),
                            new KeyValue(card.scaleYProperty(), 1)),
                    new KeyFrame(Duration.millis(180),
                            new KeyValue(card.opacityProperty(), 0, Interpolator.EASE_IN),
                            new KeyValue(card.scaleXProperty(), 0.94, Interpolator.EASE_IN),
                            new KeyValue(card.scaleYProperty(), 0.94, Interpolator.EASE_IN))
            );
            ParallelTransition exit = new ParallelTransition(bf, cardOut);
            exit.setOnFinished(e -> {
                root.getChildren().remove(backdrop);
                root.getChildren().remove(finalCard);
            });
            exit.play();
        } else {
            bf.setOnFinished(e -> root.getChildren().remove(backdrop));
            bf.play();
        }
    }

    /**
     * Builds the dialog card with title, round rows, add/remove buttons and bottom actions.
     *
     * @author lohuber
     */
    private VBox buildCard(StackPane root, Pane backdrop, List<String> initial, int playerCount, Consumer<List<String>> onConfirm) {
        String t = ThemeManager.getActiveTheme();
        VBox card = new VBox(16);
        card.setId("roundSetupCard");
        card.getStyleClass().add("round-setup-card");
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(36, 44, 32, 44));
        card.setOnMouseClicked(javafx.event.Event::consume);

        Label icon = new Label(titleIcon(t));
        icon.getStyleClass().add("round-setup-title"); 
        icon.setStyle("-fx-font-size: 24px;"); 
        
        Label title = new Label("Round-Based Mode");
        title.getStyleClass().add("round-setup-title");
        HBox titleRow = new HBox(12, icon, title);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        HBox divider = new HBox();
        divider.getStyleClass().add("round-setup-divider");

        roundRowsContainer = new VBox(10);
        roundRowsContainer.setPadding(new Insets(10, 4, 10, 4));

        List<String> seed = (initial != null) ? initial : new ArrayList<>();
        for (String v : seed) addRoundRow(v);

        ScrollPane scroll = new ScrollPane(roundRowsContainer);
        scroll.setFitToWidth(true);
        scroll.setMaxHeight(220);
        scroll.getStyleClass().add("game-piece-scroll"); 
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button addBtn = new Button("+ Add");
        addBtn.getStyleClass().add("lobby-start-button");
        addBtn.setStyle("-fx-font-size: 16px; -fx-padding: 8 20;");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> addRoundRow(defaultModeForBucket()));

        Button remBtn = new Button("− Remove");
        remBtn.getStyleClass().add("lobby-back-button");
        remBtn.setStyle("-fx-font-size: 16px; -fx-padding: 8 20;");
        remBtn.setMaxWidth(Double.MAX_VALUE);
        remBtn.setOnAction(e -> removeLastRound());

        HBox chips = new HBox(12, addBtn, remBtn);
        HBox.setHgrow(addBtn, Priority.ALWAYS);
        HBox.setHgrow(remBtn, Priority.ALWAYS);

        Button disableBtn = new Button("✕ Disable Round-Based");
        disableBtn.getStyleClass().add("lobby-back-button");
        disableBtn.setStyle("-fx-font-size: 16px; -fx-padding: 10 20;");
        disableBtn.setMaxWidth(Double.MAX_VALUE);
        disableBtn.setOnAction(e -> {
            roundCombos.clear();
            roundRowsContainer.getChildren().clear();
            dismiss(root, backdrop, onConfirm);
        });

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("lobby-settings-button");
        backBtn.setStyle("-fx-font-size: 16px; -fx-padding: 10 24;");
        backBtn.setOnAction(e -> dismiss(root, backdrop, onConfirm));

        HBox bottomRow = new HBox(12, disableBtn, backBtn);
        bottomRow.setAlignment(Pos.CENTER);
        HBox.setHgrow(disableBtn, Priority.ALWAYS);

        card.getChildren().addAll(titleRow, divider, scroll, chips, bottomRow);
        return card;
    }

    /**
     * Adds a new round row with a numbered badge and a mode combo box.
     *
     * @author lohuber
     */
    private void addRoundRow(String defaultMode) {
        int num = roundCombos.size() + 1;
        boolean isFirst = roundCombos.isEmpty();

        Label numBadge = new Label(String.valueOf(num));
        numBadge.getStyleClass().add("round-setup-badge");

        Label lbl = new Label("Round " + num);
        lbl.getStyleClass().add("round-setup-label");
        lbl.setMinWidth(100);

        ComboBox<String> combo = new ComboBox<>();
        combo.getStyleClass().add("lobby-round-combo");
        if (isFirst) {
            List<String> firstAllowed = lobbyPlayerCount > 2 ? MODES_4P : ALL_MODES;
            combo.getItems().addAll(firstAllowed);
            String firstDefault = (defaultMode != null && firstAllowed.contains(defaultMode)) ? defaultMode : firstAllowed.get(0);
            combo.getSelectionModel().select(firstDefault);
            combo.valueProperty().addListener((obs, oldVal, newVal) -> onFirstRoundChanged(newVal));
        } else {
            List<String> allowed = allowedModesFor(currentBucket());
            combo.getItems().addAll(allowed);
            String selected = (defaultMode != null && allowed.contains(defaultMode))
                    ? defaultMode : allowed.get(0);
            combo.getSelectionModel().select(selected);
        }
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setPrefHeight(40);
        HBox.setHgrow(combo, Priority.ALWAYS);

        HBox row = new HBox(12, numBadge, lbl, combo);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("round-setup-row");

        roundRowsContainer.getChildren().add(row);
        roundCombos.add(combo);
    }

    /**
     * Returns the current player-count bucket based on the first round's selected mode.
     *
     * @author lohuber
     */
    private int currentBucket() {
        if (roundCombos.isEmpty()) return 4;
        return playerCount(roundCombos.get(0).getValue());
    }

    /**
     * Returns the default game mode for the current player-count bucket.
     *
     * @author lohuber
     */
    private String defaultModeForBucket() {
        return allowedModesFor(currentBucket()).get(0);
    }

    /**
     * Reacts to a change of the first round's mode and updates all other rows to fit the new bucket.
     *
     * @author lohuber
     */
    private void onFirstRoundChanged(String newFirstMode) {
        int newBucket = playerCount(newFirstMode);
        List<String> allowed = allowedModesFor(newBucket);
        for (int i = 1; i < roundCombos.size(); i++) {
            ComboBox<String> c = roundCombos.get(i);
            String prev = c.getValue();
            c.getItems().setAll(allowed);
            c.getSelectionModel().select(allowed.contains(prev) ? prev : allowed.get(0));
        }
    }

    /**
     * Removes the last round row from the list.
     *
     * @author lohuber
     */
    private void removeLastRound() {
        if (roundCombos.isEmpty()) return;
        roundCombos.remove(roundCombos.size() - 1);
        if (!roundRowsContainer.getChildren().isEmpty())
            roundRowsContainer.getChildren().remove(roundRowsContainer.getChildren().size() - 1);
    }

    /**
     * Collects the selected mode for each round row into a list.
     *
     * @author lohuber
     */
    private List<String> buildVariantList() {
        List<String> result = new ArrayList<>();
        for (ComboBox<String> c : roundCombos) result.add(c.getValue() != null ? c.getValue() : "Classic");
        return result;
    }

    /**
     * Returns a decorative title icon glyph matching the active theme.
     *
     * @author lohuber
     */
    private String titleIcon(String t) {
        if (ThemeManager.FUTURE.equals(t)) return "NEXT";
        if (ThemeManager.RETRO.equals(t))  return "PLAY";
        return "GO";
    }
}
