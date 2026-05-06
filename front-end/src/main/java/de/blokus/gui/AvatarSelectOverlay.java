//@author: lohuber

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
import javafx.util.Duration;

/**
 * Avatar selection overlay for changing player avatar.
 */
public class AvatarSelectOverlay {

    private static AvatarSelectOverlay instance;
    private static int currentSelectedAvatarIndex = 1;
    private static final Preferences PREFS = Preferences.userNodeForPackage(AvatarSelectOverlay.class);
    private static final String AVATAR_KEY = "selectedAvatarIndex";
    
    private static class Avatar {
        int index;
        String filename;
        
        Avatar(int index, String filename) {
            this.index = index;
            this.filename = filename;
        }
    }
    
    private static final Avatar[] AVATARS = {
        new Avatar(1, "1-Avatar.png"),
        new Avatar(2, "2-Avatar.png"),
        new Avatar(3, "3-Avatar.png"),
        new Avatar(4, "4-Avatar.png"),
        new Avatar(5, "5-Avatar.png"),
        new Avatar(6, "6-Avatar.png")
    };

    private AvatarSelectOverlay() {
        currentSelectedAvatarIndex = PREFS.getInt(AVATAR_KEY, 1);
    }

    /** Returns singleton instance. */
    public static AvatarSelectOverlay getInstance() {
        if (instance == null) instance = new AvatarSelectOverlay();
        return instance;
    }
    
    /** Updates the currently selected avatar by index. */
    public static void setCurrentSelectedAvatarIndex(int index) {
        currentSelectedAvatarIndex = index;
        PREFS.putInt(AVATAR_KEY, index);
    }
    
    /** Returns the currently selected avatar index. */
    public static int getCurrentSelectedAvatarIndex() {
        return currentSelectedAvatarIndex;
    }
    
    /** Returns avatar filename mapped to given index. */
    public static String getAvatarFilename(int index) {
        for (Avatar avatar : AVATARS) {
            if (avatar.index == index) return avatar.filename;
        }
        return "1-Avatar.png";
    }

    /** Displays the avatar selection overlay popup. */
    public void show(StackPane root, int currentAvatarIndex, AvatarSelectionListener listener) {
        if (root.lookup("#avatarBackdrop") != null) return;

        Pane backdrop = new Pane();
        backdrop.setId("avatarBackdrop");
        backdrop.setStyle("-fx-background-color: rgba(10, 20, 35, 0.58)");
        backdrop.prefWidthProperty().bind(root.widthProperty());
        backdrop.prefHeightProperty().bind(root.heightProperty());
        backdrop.setOnMouseClicked(e -> dismiss(root, backdrop));


        VBox card = buildCard(root, backdrop, currentSelectedAvatarIndex, listener);
        card.setMaxWidth(480);
        card.setMaxHeight(740);
        card.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(32,90,160,0.35), rgba(18,50,110,0.25)); " +
                "-fx-background-radius: 24; -fx-border-radius: 24; -fx-border-color: rgba(180, 210, 245, 0.62); " +
                "-fx-border-width: 2; -fx-effect: dropshadow(three-pass-box, rgba(5, 14, 26, 0.92), 80, 0.32, 0, 32);");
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

    /** Closes overlay with fade-out animation. */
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

    /** Builds card UI with title, avatar grid, and buttons. */
    private VBox buildCard(StackPane root, Pane backdrop, int currentAvatarIndex, AvatarSelectionListener listener) {
        VBox card = new VBox(24);
        card.setStyle("-fx-padding: 40;");
        card.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Select Avatar");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: rgba(240, 250, 255, 0.98); " +
                "-fx-effect: dropshadow(gaussian, rgba(60, 120, 200, 0.35), 8, 0.18, 0, 2);");

        GridPane grid = new GridPane();
        grid.setHgap(26);
        grid.setVgap(26);
        grid.setAlignment(Pos.CENTER);
        grid.setStyle("-fx-padding: 14; -fx-background-color: transparent;");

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
        scroll.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(25,65,130,0.45), rgba(15,40,90,0.35)); " +
                "-fx-padding: 0; -fx-border-color: transparent; -fx-border-width: 0; " +
                "-fx-border-radius: 12; -fx-background-radius: 12;");
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(580);

        scroll.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                javafx.scene.Node viewport = scroll.lookup(".viewport");
                if (viewport != null) {
                    viewport.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(25,65,130,0.45), rgba(15,40,90,0.35));");
                }
            }
        });

        VBox buttonContainer = new VBox(16);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setStyle("-fx-padding: 10 0 0 0; -fx-background-color: transparent; -fx-border-width: 0;");

        Button confirmBtn = new Button("Confirm");
        confirmBtn.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 28; -fx-background-radius: 14; " +
                "-fx-background-color: linear-gradient(to bottom, #fdf0c8 0%, #efcc79 46%, #d9a94e 100%); " +
                "-fx-text-fill: #1a2b3d; -fx-border-color: rgba(255,248,220,0.82); -fx-border-width: 0; " +
                "-fx-effect: dropshadow(gaussian, rgba(214, 168, 67, 0.50), 20, 0.18, 0, 6); -fx-cursor: hand;");
        confirmBtn.setOnAction(e -> {
            currentSelectedAvatarIndex = selectedIndex[0];
            PREFS.putInt(AVATAR_KEY, selectedIndex[0]);
            listener.onAvatarSelected(selectedIndex[0]);
            dismiss(root, backdrop);
        });

        Button closeBtn = new Button("Cancel");
        closeBtn.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 28; -fx-background-radius: 14; " +
                "-fx-background-color: linear-gradient(to bottom, rgba(245,252,255,0.26) 0%, rgba(194,218,239,0.20) 100%); " +
                "-fx-text-fill: rgba(255, 255, 255, 0.96); -fx-border-color: transparent; -fx-border-width: 0; " +
                "-fx-effect: dropshadow(gaussian, rgba(132, 178, 219, 0.34), 16, 0.14, 0, 4); -fx-cursor: hand;");
        closeBtn.setOnAction(e -> dismiss(root, backdrop));

        buttonContainer.getChildren().addAll(confirmBtn, closeBtn);
        card.getChildren().addAll(title, scroll, buttonContainer);
        return card;
    }

    /** Creates single clickable avatar option with selection highlight. */
    private StackPane createAvatarOption(Avatar avatar, int currentAvatarIndex, int[] selectedIndex, java.util.List<StackPane> allBoxes) {
        StackPane container = new StackPane();
        container.setPrefSize(190, 190);
        container.setMinSize(190, 190);
        container.setMaxSize(190, 190);
        container.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(70,130,180,0.22), rgba(50,100,150,0.12)); " +
                "-fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: rgba(150,180,220,0.35); " +
                "-fx-border-width: 1; -fx-cursor: hand;");
        
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(190, 190);
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        container.setClip(clip);

        try {
            ImageView avatarImg = new ImageView(new Image(getClass().getResource("/de/blokus/images/" + avatar.filename).toExternalForm()));
            avatarImg.setFitHeight(180);
            avatarImg.setFitWidth(180);
            avatarImg.setPreserveRatio(true);
            avatarImg.setScaleX(2.5);
            avatarImg.setScaleY(2.5);
            container.getChildren().add(avatarImg);
        } catch (Exception e) {
            Label placeholder = new Label("?");
            placeholder.setStyle("-fx-font-size: 40px;");
            container.getChildren().add(placeholder);
        }

        if (avatar.index == selectedIndex[0]) {
            container.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(120,200,120,0.45), rgba(80,160,80,0.25)); " +
                    "-fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: rgba(150,255,150,0.88); " +
                    "-fx-border-width: 2; -fx-effect: dropshadow(three-pass-box, rgba(100,200,100,0.35), 16, 0.24, 0, 0); " +
                    "-fx-cursor: hand;");
        }

        container.setOnMouseClicked(e -> {
            selectedIndex[0] = avatar.index;

            for (StackPane box : allBoxes) {
                box.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(70,130,180,0.22), rgba(50,100,150,0.12)); " +
                        "-fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: rgba(150,180,220,0.35); " +
                        "-fx-border-width: 1; -fx-cursor: hand;");
            }

            container.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(120,200,120,0.45), rgba(80,160,80,0.25)); " +
                    "-fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: rgba(150,255,150,0.88); " +
                    "-fx-border-width: 2; -fx-effect: dropshadow(three-pass-box, rgba(100,200,100,0.35), 16, 0.24, 0, 0); " +
                    "-fx-cursor: hand;");
        });

        return container;
    }

    public interface AvatarSelectionListener {
        void onAvatarSelected(int avatarIndex);
    }
}

