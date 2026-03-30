package de.blokus.gui.controller;

import java.util.Random;

import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CreateGameController {

    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;

    @FXML private VBox contentCard;
    @FXML private ImageView headerLogo;

    @FXML private TextField gameNameField;

    @FXML private ComboBox<String> botDifficultyCombo;
    @FXML private ComboBox<String> modeCombo;

    @FXML private Label playerCountLabel;

    // Spieler-Slots
    @FXML private VBox playersList;

    @FXML private HBox hostRow;
    @FXML private Label hostNameLabel;
    @FXML private Label hostMetaLabel;

    @FXML private HBox botSlot1Row;
    @FXML private Label bot1NameLabel;
    @FXML private Label bot1MetaLabel;

    @FXML private HBox botSlot2Row;
    @FXML private Label bot2NameLabel;
    @FXML private Label bot2MetaLabel;

    @FXML private HBox botSlot3Row;
    @FXML private Label bot3NameLabel;
    @FXML private Label bot3MetaLabel;

    @FXML private Button backButton;
    @FXML private Button createButton;
    @FXML private Button settingsButton;
    // Chat UI
    @FXML private VBox chatPane;
    @FXML private VBox chatMessagesBox;
    @FXML private TextField chatInputField;
    @FXML private Button chatSendButton;

    private final Random random = new Random();
    private String settingsStyle;

    private int maxPlayers = 4; // inkl. Host
    private int botCounter = 1;

    private static final Color BLUE = Color.web("#339dff");
    private static final Color YELLOW = Color.web("#f0d000");
    private static final Color RED = Color.web("#e8304a");
    private static final Color GREEN = Color.web("#2ae88a");
    private static final Color[] COLORS = { BLUE, YELLOW, RED, GREEN };

    private static final int[][][] PIECE_SHAPES = {
            {{0,0},{1,0},{2,0},{3,0}},
            {{0,0},{1,0},{0,1},{1,1}},
            {{0,0},{1,0},{2,0},{2,1}},
            {{0,0},{1,0},{2,0},{1,1}},
            {{0,0},{1,0},{1,1},{2,1}}
    };

    @FXML
    private void initialize() {
        // Hintergrund / Blur
        if (backgroundImage != null && rootPane != null) {
            backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
            backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
            backgroundImage.setPreserveRatio(false);
            backgroundImage.setEffect(new GaussianBlur(8));
            backgroundImage.setPickOnBounds(false);
        }

        if (vignetteLayer != null && rootPane != null) {
            vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
            vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());
        }

        if (headerLogo != null && headerLogo.getImage() == null) {
            headerLogo.setImage(new Image(
                    getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()
            ));
        }

        settingsStyle = settingsButton != null ? settingsButton.getStyle() : null;

        // ComboBox Inhalte
        botDifficultyCombo.getItems().setAll("Einfach", "Medium", "Schwierig");
        botDifficultyCombo.getSelectionModel().selectFirst();

        modeCombo.getItems().setAll("Classic", "Blitz", "Team");
        modeCombo.getSelectionModel().selectFirst();

        modeCombo.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            updateModeFromSelection();
        });

        // Spieler-Slots initial
        hostNameLabel.setText("You");
        hostMetaLabel.setText("Host");

        resetBotSlot(bot1NameLabel, bot1MetaLabel);
        resetBotSlot(bot2NameLabel, bot2MetaLabel);
        resetBotSlot(bot3NameLabel, bot3MetaLabel);

        updateModeFromSelection(); // setzt maxPlayers & UI

        // Card Entrance
        if (contentCard != null) {
            contentCard.setOpacity(0);
            contentCard.setTranslateY(28);
            new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(contentCard.opacityProperty(), 0),
                            new KeyValue(contentCard.translateYProperty(), 28)),
                    new KeyFrame(Duration.millis(700),
                            new KeyValue(contentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(contentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
            ).play();
        }

        // Button Hover
        UiAnimations.setupButtonHoverAnimation(backButton);
        UiAnimations.setupButtonHoverAnimation(createButton);

        // Settings-Gear
        if (settingsButton != null) {
            settingsButton.setOpacity(0);
            FadeTransition gearFade = new FadeTransition(Duration.millis(900), settingsButton);
            gearFade.setToValue(1);
            gearFade.setDelay(Duration.millis(600));
            gearFade.play();
            setupGearHover();
        }

        // Ambient Pieces
        if (particleLayer != null) {
            startFallingPieces();
        }

        // Chat placeholders
        if (chatMessagesBox != null) {
            Label sys = new Label("System: Welcome to the lobby");
            sys.getStyleClass().add("chat-message");
            chatMessagesBox.getChildren().add(sys);
        }
    }

    // ───────────────  Modus / Spieleranzahl  ───────────────

    private void updateModeFromSelection() {
        String mode = modeCombo.getSelectionModel().getSelectedItem();
        if (mode == null) mode = "Classic";

        switch (mode) {
            case "Blitz":
                maxPlayers = 2; // Host + 1 Slot
                break;
            case "Team":
                maxPlayers = 4;
                break;
            case "Classic":
            default:
                maxPlayers = 4;
                break;
        }

        playerCountLabel.setText(maxPlayers + " Players");

        // Slots aktiv/dim je nach maxPlayers
        applySlotEnabled(botSlot1Row, bot1NameLabel, bot1MetaLabel, 2);
        applySlotEnabled(botSlot2Row, bot2NameLabel, bot2MetaLabel, 3);
        applySlotEnabled(botSlot3Row, bot3NameLabel, bot3MetaLabel, 4);
    }

    private void applySlotEnabled(HBox row, Label nameLabel, Label metaLabel, int playerIndex) {
        boolean enabled = playerIndex <= maxPlayers;
        row.setDisable(!enabled);
        row.setMouseTransparent(!enabled);
        // use CSS class for visual dimming rather than inline opacity
        if (!enabled) {
            if (!row.getStyleClass().contains("disabled-slot")) row.getStyleClass().add("disabled-slot");
        } else {
            row.getStyleClass().remove("disabled-slot");
        }

        if (!enabled) {
            nameLabel.setText("Unused Slot");
            metaLabel.setText("Not available in this mode");
        } else if (nameLabel.getText().equals("Unused Slot")) {
            resetBotSlot(nameLabel, metaLabel);
        }
    }

    private void resetBotSlot(Label nameLabel, Label metaLabel) {
        nameLabel.setText("Empty Slot");
        metaLabel.setText("Click to add bot");
    }

    // ───────────────  Aktionen  ───────────────

    @FXML
    private void onBackClicked(ActionEvent event) {
        ScaleTransition zoom = new ScaleTransition(Duration.millis(350), contentCard);
        zoom.setToX(0.92);
        zoom.setToY(0.92);
        zoom.setInterpolator(Interpolator.EASE_IN);

        FadeTransition fade = new FadeTransition(Duration.millis(350), contentCard);
        fade.setToValue(0);
        fade.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition exit = new ParallelTransition(zoom, fade);
        exit.setOnFinished(e -> {
            try {
                Stage stage = SceneManager.getStage(contentCard);
                SceneManager.switchTo(stage, "HomeView.fxml");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        exit.play();
    }

    @FXML
    private void onCreateClicked(ActionEvent event) {
        String gameName = gameNameField.getText().trim();
        String difficulty = botDifficultyCombo.getSelectionModel().getSelectedItem();
        String mode = modeCombo.getSelectionModel().getSelectedItem();

        if (gameName.isEmpty()) {
            shakeNode(gameNameField);
            return;
        }

        System.out.println("Creating Game: " + gameName +
                " | mode=" + mode +
                " | players=" + maxPlayers +
                " | defaultBotDifficulty=" + difficulty);
        // TODO: Lobby anlegen und Spiel starten
    }

    @FXML
    private void onBotSlot1Clicked(MouseEvent event) {
        toggleBotSlot(bot1NameLabel, bot1MetaLabel, 1);
    }

    @FXML
    private void onBotSlot2Clicked(MouseEvent event) {
        toggleBotSlot(bot2NameLabel, bot2MetaLabel, 2);
    }

    @FXML
    private void onBotSlot3Clicked(MouseEvent event) {
        toggleBotSlot(bot3NameLabel, bot3MetaLabel, 3);
    }

    private void toggleBotSlot(Label nameLabel, Label metaLabel, int index) {
        String current = nameLabel.getText();
        String difficulty = botDifficultyCombo.getSelectionModel().getSelectedItem();
        if (difficulty == null || difficulty.isEmpty()) difficulty = "Einfach";

        if (current.startsWith("Bot")) {
            // wieder leeren
            resetBotSlot(nameLabel, metaLabel);
        } else if (current.equals("Empty Slot")) {
            String botName = "Bot " + botCounter++;
            nameLabel.setText(botName);
            metaLabel.setText(difficulty);
        }
    }

    @FXML
    private void onSettingsClicked(ActionEvent event) {
        de.blokus.gui.SettingsOverlay.getInstance().show(rootPane);
    }

    @FXML
    private void onChatSendClicked(ActionEvent event) {
        if (chatInputField == null || chatMessagesBox == null) return;
        String text = chatInputField.getText().trim();
        if (text.isEmpty()) return;
        Label msg = new Label("You: " + text);
        msg.getStyleClass().add("chat-message");
        chatMessagesBox.getChildren().add(msg);
        chatInputField.clear();
        // auto-scroll: try to scroll the parent ScrollPane if present
        try {
            chatMessagesBox.layout();
            chatMessagesBox.getParent().layout();
        } catch (Exception ignored) {}
    }

    // ───────────────  UI-Helfer  ───────────────

    private void shakeNode(Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setInterpolator(Interpolator.LINEAR);
        shake.setOnFinished(e -> node.setTranslateX(0));
        shake.play();
    }

    private void setupGearHover() {
        RotateTransition spin = new RotateTransition(Duration.millis(600), settingsButton);
        spin.setByAngle(90);
        spin.setInterpolator(Interpolator.EASE_BOTH);

        settingsButton.setOnMouseEntered(e -> {
            settingsButton.setStyle(
                    "-fx-background-color: transparent; " +
                            "-fx-text-fill: #ffffffcc; " +
                            "-fx-font-size: 32px; " +
                            "-fx-cursor: hand; " +
                            "-fx-padding: 8;"
            );
            spin.playFromStart();
        });
        settingsButton.setOnMouseExited(e -> {
            if (settingsStyle != null) {
                settingsButton.setStyle(settingsStyle);
            }
        });
    }

    // ───────────────  Partikel-Hintergrund  ───────────────

    private void startFallingPieces() {
        Timeline spawner = new Timeline(
                new KeyFrame(Duration.millis(1400), e -> spawnFallingPiece())
        );
        spawner.setCycleCount(Timeline.INDEFINITE);
        spawner.play();

        for (int i = 0; i < 3; i++) {
            spawnFallingPiece();
        }
    }

    private void spawnFallingPiece() {
        int[][] shape = PIECE_SHAPES[random.nextInt(PIECE_SHAPES.length)];
        Color color = COLORS[random.nextInt(COLORS.length)];
        double cellSize = 6 + random.nextDouble() * 12;

        Group piece = new Group();
        for (int[] cell : shape) {
            Rectangle r = new Rectangle(cellSize - 1, cellSize - 1);
            r.setArcWidth(2);
            r.setArcHeight(2);
            r.setFill(color.deriveColor(0, 0.6, 1, 0.10 + random.nextDouble() * 0.08));
            r.setStroke(color.deriveColor(0, 0.5, 1, 0.06));
            r.setStrokeWidth(0.5);
            r.setX(cell[0] * cellSize);
            r.setY(cell[1] * cellSize);
            piece.getChildren().add(r);
        }

        double sceneWidth = Math.max(rootPane.getWidth(), 800);
        piece.setLayoutX(random.nextDouble() * sceneWidth);
        piece.setLayoutY(-cellSize * 6);
        piece.setRotate(random.nextDouble() * 360);
        piece.setOpacity(0.3 + random.nextDouble() * 0.3);

        particleLayer.getChildren().add(piece);

        double dur = 10000 + random.nextDouble() * 12000;
        double drift = (random.nextDouble() - 0.5) * 200;

        TranslateTransition fall = new TranslateTransition(Duration.millis(dur), piece);
        fall.setFromY(0);
        fall.setToY(900 + cellSize * 6);
        fall.setFromX(0);
        fall.setToX(drift);
        fall.setInterpolator(Interpolator.LINEAR);

        RotateTransition tumble = new RotateTransition(Duration.millis(dur), piece);
        tumble.setByAngle(60 + random.nextDouble() * 120);
        tumble.setInterpolator(Interpolator.LINEAR);

        FadeTransition fade = new FadeTransition(Duration.millis(dur * 0.5), piece);
        fade.setFromValue(piece.getOpacity());
        fade.setToValue(0);
        fade.setDelay(Duration.millis(dur * 0.5));

        ParallelTransition anim = new ParallelTransition(fall, tumble, fade);
        anim.setOnFinished(e -> particleLayer.getChildren().remove(piece));
        anim.play();
    }
}
