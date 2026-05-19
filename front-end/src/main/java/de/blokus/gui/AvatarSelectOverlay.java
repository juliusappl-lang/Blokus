package de.blokus.gui;

import java.util.prefs.Preferences;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Avatar selection overlay for changing player avatar.
 */
public class AvatarSelectOverlay {

    private static AvatarSelectOverlay instance;
    private static int currentSelectedAvatarIndex = 1;
    private static final Preferences PREFS = Preferences.userNodeForPackage(AvatarSelectOverlay.class);
    private static final String AVATAR_KEY = "selectedAvatarIndex";
    private static final double AVATAR_RING_FILL = 0.78;
    
    private static class Avatar {
        int index;
        String filename;
        
        Avatar(int index, String filename) {
            this.index = index;
            this.filename = filename;
        }
    }
    
    private static final Avatar[] AVATARS = {
        new Avatar(1, "avatar-1-transparent.png"),
        new Avatar(2, "avatar-2-transparent.png"),
        new Avatar(3, "avatar-3-transparent.png"),
        new Avatar(4, "avatar-4-transparent.png"),
        new Avatar(5, "avatar-5-transparent.png"),
        new Avatar(6, "avatar-6-transparent.png")
    };

    /**
     * Returns the themed avatar filename for the given avatar index.
     *
     * @author lohuber
     */
    private static String themedFilename(int index) {
        String theme = ThemeManager.getActiveTheme();
        String prefix;
        if (ThemeManager.RETRO.equals(theme)) {
            prefix = "retro-";
        } else if (ThemeManager.FUTURE.equals(theme)) {
            prefix = "future-";
        } else {
            prefix = "";
        }
        return prefix + "avatar-" + index + "-transparent.png";
    }

    /**
     * Creates the overlay singleton and restores the persisted avatar index.
     *
     * @author lohuber
     */
    private AvatarSelectOverlay() {
        currentSelectedAvatarIndex = PREFS.getInt(AVATAR_KEY, 1);
    }

    /**
     * Returns singleton instance.
     *
     * @author lohuber
     */
    public static AvatarSelectOverlay getInstance() {
        if (instance == null) instance = new AvatarSelectOverlay();
        return instance;
    }
    
    /**
     * Updates the currently selected avatar by index.
     *
     * @author lohuber
     */
    public static void setCurrentSelectedAvatarIndex(int index) {
        currentSelectedAvatarIndex = index;
        PREFS.putInt(AVATAR_KEY, index);
    }
    
    /**
     * Returns the currently selected avatar index.
     *
     * @author lohuber
     */
    public static int getCurrentSelectedAvatarIndex() {
        return currentSelectedAvatarIndex;
    }
    
    /**
     * Returns avatar filename mapped to given index, theme-aware.
     *
     * @author lohuber
     */
    public static String getAvatarFilename(int index) {
        for (Avatar avatar : AVATARS) {
            if (avatar.index == index) {
                return themedFilename(avatar.index);
            }
        }
        return themedFilename(1);
    }

    /**
     * Sizes an avatar so 512px transparent images stay inside the visible ring.
     *
     * @author lohuber
     */
    public static void fitAvatarIntoRing(ImageView avatarView, double ringSize) {
        if (avatarView == null || ringSize <= 0) return;

        double avatarSize = ringSize * AVATAR_RING_FILL;
        avatarView.setFitWidth(avatarSize);
        avatarView.setFitHeight(avatarSize);
        avatarView.setPreserveRatio(true);
        avatarView.setSmooth(true);
        avatarView.setScaleX(1.0);
        avatarView.setScaleY(1.0);
        avatarView.setTranslateX(0);
        avatarView.setTranslateY(0);

        Circle clip = new Circle(avatarSize / 2.0);
        clip.setCenterX(avatarSize / 2.0);
        clip.setCenterY(avatarSize / 2.0);
        avatarView.setClip(clip);
    }

    /**
     * Loads an avatar image and applies the standard ring-safe sizing.
     *
     * @author lohuber
     */
    public static boolean setAvatarImage(ImageView avatarView, String filename, double ringSize) {
        if (avatarView == null) return false;
        fitAvatarIntoRing(avatarView, ringSize);

        if (filename == null || filename.isBlank()) {
            avatarView.setImage(null);
            return true;
        }

        try {
            java.net.URL url = AvatarSelectOverlay.class.getResource("/de/blokus/images/" + filename);
            if (url == null) {
                return false;
            }
            avatarView.setImage(new Image(url.toExternalForm()));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Displays the avatar selection overlay popup.
     *
     * @author lohuber
     */
    public void show(StackPane root, int currentAvatarIndex, AvatarSelectionListener listener) {
        if (root.lookup("#avatarBackdrop") != null) return;

        Pane backdrop = new Pane();
        backdrop.setId("avatarBackdrop");
        backdrop.getStyleClass().add("avatar-backdrop");
        backdrop.prefWidthProperty().bind(root.widthProperty());
        backdrop.prefHeightProperty().bind(root.heightProperty());
        backdrop.setOnMouseClicked(e -> dismiss(root, backdrop));


        VBox card = buildCard(root, backdrop, currentSelectedAvatarIndex, listener);
        card.getStyleClass().add("avatar-card");
        card.setMaxWidth(520);
        card.setMaxHeight(740);
        card.setId("avatarCard");
        StackPane.setAlignment(card, Pos.CENTER);

        backdrop.setOpacity(0);
        card.setOpacity(0);
        card.setScaleX(0.92);
        card.setScaleY(0.92);

        root.getChildren().addAll(backdrop, card);

        FadeTransition backdropFade = new FadeTransition(Duration.millis(250), backdrop);
        backdropFade.setToValue(1);
        backdropFade.play();

        Timeline cardIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(card.opacityProperty(), 0),
                        new KeyValue(card.scaleXProperty(), 0.92),
                        new KeyValue(card.scaleYProperty(), 0.92)),
                new KeyFrame(Duration.millis(350),
                        new KeyValue(card.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.scaleXProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(card.scaleYProperty(), 1, Interpolator.EASE_OUT))
        );
        cardIn.play();
    }

    /**
     * Closes overlay with fade-out animation.
     *
     * @author lohuber
     */
    private void dismiss(StackPane root, Pane backdrop) {
        javafx.scene.Node card = null;
        for (javafx.scene.Node n : root.getChildren()) {
            if ("avatarCard".equals(n.getId())) { card = n; break; }
        }

        javafx.scene.Node finalCard = card;

        FadeTransition backdropOut = new FadeTransition(Duration.millis(200), backdrop);
        backdropOut.setToValue(0);

        if (card != null) {
            Timeline cardOut = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(card.opacityProperty(), 1),
                            new KeyValue(card.scaleXProperty(), 1),
                            new KeyValue(card.scaleYProperty(), 1)),
                    new KeyFrame(Duration.millis(200),
                            new KeyValue(card.opacityProperty(), 0, Interpolator.EASE_IN),
                            new KeyValue(card.scaleXProperty(), 0.94, Interpolator.EASE_IN),
                            new KeyValue(card.scaleYProperty(), 0.94, Interpolator.EASE_IN))
            );
            ParallelTransition exit = new ParallelTransition(backdropOut, cardOut);
            exit.setOnFinished(e -> {
                root.getChildren().remove(backdrop);
                root.getChildren().remove(finalCard);
            });
            exit.play();
        } else {
            backdropOut.setOnFinished(e -> root.getChildren().remove(backdrop));
            backdropOut.play();
        }
    }

    /**
     * Builds card UI with title, avatar grid, and buttons.
     *
     * @author lohuber
     */
    private VBox buildCard(StackPane root, Pane backdrop, int currentAvatarIndex, AvatarSelectionListener listener) {
        VBox card = new VBox(24);
        card.getStyleClass().add("avatar-card-content");
        card.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Select Avatar");
        title.getStyleClass().add("avatar-title");

        GridPane grid = new GridPane();
        grid.setHgap(26);
        grid.setVgap(26);
        grid.setAlignment(Pos.CENTER);
        grid.getStyleClass().add("avatar-grid");

        int[] selectedIndex = {currentAvatarIndex};
        java.util.List<StackPane> avatarBoxes = new java.util.ArrayList<>();
        
        int col = 0, row = 0;

        for (Avatar avatar : AVATARS) {
            StackPane avatarBox = createAvatarOption(avatar, currentAvatarIndex, selectedIndex, avatarBoxes);
            grid.add(avatarBox, col, row);
            avatarBoxes.add(avatarBox);
            col++;
            if (col >= 2) {
                col = 0;
                row++;
            }
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.getStyleClass().add("avatar-scroll-pane");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefHeight(580);

        VBox buttonContainer = new VBox(16);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.getStyleClass().add("avatar-button-container");

        Button confirmBtn = new Button("Confirm");
        confirmBtn.getStyleClass().add("avatar-confirm-button");
        confirmBtn.setOnAction(e -> {
            currentSelectedAvatarIndex = selectedIndex[0];
            PREFS.putInt(AVATAR_KEY, selectedIndex[0]);
            listener.onAvatarSelected(selectedIndex[0]);
            dismiss(root, backdrop);
        });

        Button closeBtn = new Button("Cancel");
        closeBtn.getStyleClass().add("avatar-cancel-button");
        closeBtn.setOnAction(e -> dismiss(root, backdrop));

        buttonContainer.getChildren().addAll(confirmBtn, closeBtn);
        card.getChildren().addAll(title, scroll, buttonContainer);
        return card;
    }

    /**
     * Creates single clickable avatar option with selection highlight.
     *
     * @author lohuber
     */
    private StackPane createAvatarOption(Avatar avatar, int currentAvatarIndex, int[] selectedIndex, java.util.List<StackPane> allBoxes) {
        StackPane container = new StackPane();
        container.setPrefSize(190, 190);
        container.setMinSize(190, 190);
        container.setMaxSize(190, 190);
        container.getStyleClass().add("avatar-option");
        
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(190, 190);
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        container.setClip(clip);

        try {
            ImageView avatarImg = new ImageView(new Image(getClass().getResource("/de/blokus/images/" + themedFilename(avatar.index)).toExternalForm()));
            fitAvatarIntoRing(avatarImg, 170);
            container.getChildren().add(avatarImg);
        } catch (Exception e) {
            Label placeholder = new Label("?");
            placeholder.setStyle("-fx-font-size: 40px;");
            container.getChildren().add(placeholder);
        }

        if (avatar.index == selectedIndex[0]) {
            container.getStyleClass().add("avatar-option-selected");
        }

        container.setOnMouseClicked(e -> {
            selectedIndex[0] = avatar.index;

            for (StackPane box : allBoxes) {
                box.getStyleClass().remove("avatar-option-selected");
            }

            container.getStyleClass().add("avatar-option-selected");
        });

        return container;
    }

    public interface AvatarSelectionListener {
        void onAvatarSelected(int avatarIndex);
    }
}

