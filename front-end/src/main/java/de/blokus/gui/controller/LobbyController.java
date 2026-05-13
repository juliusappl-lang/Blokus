package de.blokus.gui.controller;

// author lohuber
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.LobbyDiscoveryService;
import de.blokus.gui.service.SessionStore;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.LobbyResponse;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LobbyController {

    private static final double REFERENCE_WIDTH = 1920.0;
    private static final double REFERENCE_HEIGHT = 1080.0;

    @FXML
    private StackPane rootPane;
    @FXML
    private ImageView backgroundImage;
    @FXML
    private Pane vignetteLayer;
    @FXML
    private Pane particleLayer;
    @FXML
    private VBox mainContent;
    @FXML
    private ImageView headerLogo;
    @FXML
    private TextField gameNameField;
    @FXML
    private ComboBox<String> modeCombo;
    @FXML
    private ComboBox<String> botDifficultyCombo;
    @FXML
    private Label playerCountLabel;
    @FXML
    private Label lobbySubtitleLabel;
    @FXML
    private Label lobbyIdLabel;
    @FXML
    private Label playersTitleLabel;
    @FXML
    private Button backButton;
    @FXML
    private Button createButton;
    @FXML
    private Button privacyButton;
    @FXML
    private ImageView privacyIcon;
    @FXML
    private VBox playersList;
    @FXML
    private ImageView hostAvatarImage;
    @FXML
    private Label hostNameLabel;
    @FXML
    private HBox botSlot1Row;
    @FXML
    private ImageView bot1AvatarImage;
    @FXML
    private Label bot1NameLabel;
    @FXML
    private Label bot1MetaLabel;
    @FXML
    private HBox botSlot2Row;
    @FXML
    private ImageView bot2AvatarImage;
    @FXML
    private Label bot2NameLabel;
    @FXML
    private Label bot2MetaLabel;
    @FXML
    private HBox botSlot3Row;
    @FXML
    private ImageView bot3AvatarImage;
    @FXML
    private Label bot3NameLabel;
    @FXML
    private Label bot3MetaLabel;
    @FXML
    private ScrollPane chatScrollPane;
    @FXML
    private VBox chatMessagesBox;
    @FXML
    private TextField chatInputField;
    @FXML
    private Button chatSendButton;
    @FXML
    private Button settingsButton;
    @FXML
    private CheckBox roundModeCheck;
    @FXML
    private VBox normalModeBox;
    @FXML
    private VBox roundModeSectionBox;
    @FXML
    private VBox roundRowsContainer;
    @FXML
    private ScrollPane roundRowsScrollPane;
    @FXML
    private Button addRoundButton;
    @FXML
    private Button removeRoundButton;

    private final List<ComboBox<String>> roundVariantCombos = new ArrayList<>();
    private static final List<String> ALL_MODES = List.of("Classic", "Junior", "Duo", "Trigon");

    static String resolveModeFxml(String mode) {
        if (mode == null) {
            return "GameView.fxml";
        }
        if ("Trigon".equalsIgnoreCase(mode)) {
            return "TrigonModeGameView.fxml";
        }

        // Junior soll NICHT mehr JuniorView.fxml benutzen.
        // GameScreenController kann Junior schon über SessionStore.getCurrentGameMode().
        if ("Junior".equalsIgnoreCase(mode)) {
            return "GameView.fxml";
        }

        return "GameView.fxml";
    }



    private int maxPlayers = 4;
    private boolean isPrivateLobby = false;
    private final Random random = new Random();
    private boolean currentUserIsHost = false;
    private int lastSeenMessageCount = 0;

    private static final Color BLUE = Color.web("#339dff");
    private static final Color YELLOW = Color.web("#f0d000");
    private static final Color RED = Color.web("#e8304a");
    private static final Color GREEN = Color.web("#2ae88a");
    private static final Color[] COLORS = { BLUE, YELLOW, RED, GREEN };

    private static final int[][][] PIECE_SHAPES = {
            { { 0, 0 }, { 1, 0 }, { 2, 0 }, { 3, 0 } },
            { { 0, 0 }, { 1, 0 }, { 0, 1 }, { 1, 1 } },
            { { 0, 0 }, { 1, 0 }, { 2, 0 }, { 2, 1 } },
            { { 0, 0 }, { 1, 0 }, { 2, 0 }, { 1, 1 } },
            { { 0, 0 }, { 1, 0 }, { 1, 1 }, { 2, 1 } }
    };
    private Timeline lobbyRefreshTimeline;

    @FXML
    public void initialize() {
        startLobbyRefresh();
        setupBackground();
        setupResponsiveScale();
        setupHeader();
        setupComboBoxes();
        setupPlayerSlots();
        setupButtons();
        setupChat();
        startParticleAnimation();
        animateContentEntry();
        loadAndDisplayLobbyId();
    }

    // @author sagarip
    // Starts an automatic refresh loop so the lobby always shows the newest players
    private void startLobbyRefresh() {
        String lobbyId = SessionStore.getCurrentLobbyId();

        if (lobbyId == null || lobbyId.isBlank()) {
            return;
        }

        lobbyRefreshTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, e -> refreshLobbyFromServer()),
                new KeyFrame(Duration.seconds(2), e -> refreshLobbyFromServer()));

        lobbyRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        lobbyRefreshTimeline.play();
    }

    // @author sagarip
    // Loads the current lobby from the server in the background.

    private void refreshLobbyFromServer() {
        String lobbyId = SessionStore.getCurrentLobbyId();

        if (lobbyId == null || lobbyId.isBlank()) {
            return;
        }

        new Thread(() -> {
            try {
                AuthService authService = new AuthService();
                LobbyResponse lobby = authService.getLobby(lobbyId);
                java.util.List<String> messages = authService.getLobbyChatMessages(lobbyId);

                javafx.application.Platform.runLater(() -> {
                    displayLobbyPlayers(lobby);
                    displayNewMessages(messages);

                    if ("RUNNING".equals(lobby.getStatus()) && !currentUserIsHost) {
                        handleRemoteGameStart(lobby);
                    }
                });

            } catch (Exception e) {
                System.err.println("Lobby could not be updated: " + e.getMessage());
            }
        }).start();
    }

    private void displayNewMessages(java.util.List<String> messages) {
        if (messages == null || chatMessagesBox == null)
            return;
        for (int i = lastSeenMessageCount; i < messages.size(); i++) {
            Label msg = new Label(messages.get(i));
            msg.getStyleClass().add("chat-message");
            msg.setWrapText(true);
            msg.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            chatMessagesBox.getChildren().add(msg);
        }
        lastSeenMessageCount = messages.size();
        if (lastSeenMessageCount > 0 && chatScrollPane != null) {
            chatScrollPane.setVvalue(1.0);
        }
    }

    // @author sagarip
    // Updates the lobby screen with the real player names from the server
    private void displayLobbyPlayers(LobbyResponse lobby) {
        if (lobby == null || lobby.getPlayers() == null) {
            return;
        }

        java.util.List<String> playersList = lobby.getPlayers();
        String[] namesArr = new String[4];
        boolean[] activeArr = new boolean[4];
        for (int i = 0; i < 4 && i < playersList.size(); i++) {
            namesArr[i] = playersList.get(i);
            activeArr[i] = namesArr[i] != null && !namesArr[i].isBlank();
        }
        SessionStore.setPlayerNames(namesArr);
        SessionStore.setActiveSlots(activeArr);

        java.util.List<String> players = playersList;

        if (lobbyIdLabel != null) {
            lobbyIdLabel.setText("#" + lobby.getLobbyId());
        }

        if (gameNameField != null && lobby.getLobbyName() != null && !lobby.getLobbyName().isBlank()) {
            gameNameField.setText(lobby.getLobbyName());
        }

        if (hostNameLabel != null) {
            if (!players.isEmpty()) {
                hostNameLabel.setText(players.get(0) + " (Host)");
            } else {
                hostNameLabel.setText(lobby.getHostUsername() + " (Host)");
            }
        }

        java.util.List<Integer> avatars = lobby.getAvatarIndices();
        if (hostAvatarImage != null && avatars != null && !avatars.isEmpty()) {
            setAvatar(hostAvatarImage, AvatarSelectOverlay.getAvatarFilename(avatars.get(0)));
        }

        setPlayerSlot(bot1NameLabel, bot1MetaLabel, bot1AvatarImage, players, avatars, 1);
        setPlayerSlot(bot2NameLabel, bot2MetaLabel, bot2AvatarImage, players, avatars, 2);
        setPlayerSlot(bot3NameLabel, bot3MetaLabel, bot3AvatarImage, players, avatars, 3);

        int playerAmount = players.size();

        if (playersTitleLabel != null) {
            playersTitleLabel.setText("Players (" + playerAmount + "/" + maxPlayers + ")");
        }

        if (playerCountLabel != null) {
            playerCountLabel.setText(playerAmount + " Players");
        }

        String currentUser = SessionStore.getCurrentUsername();
        boolean isHost = currentUser != null && currentUser.equals(lobby.getHostUsername());
        currentUserIsHost = isHost;
        SessionStore.setHostUsername(lobby.getHostUsername());
        applyHostPermissions(isHost);

        if (createButton != null) {
            if (isHost) {
                createButton.setText("Start");
            } else {
                createButton.setDisable(true);
                createButton.setText("Waiting for Host");
            }
        }

        if (lobbySubtitleLabel != null) {
            if (isHost) {
                lobbySubtitleLabel.setText("Waiting for players...");
            } else {
                lobbySubtitleLabel.setText("Waiting for host to start...");
            }
        }

        if (!isHost && lobby.getRoundVariants() != null && !lobby.getRoundVariants().isEmpty()) {
            if (roundModeCheck != null)
                roundModeCheck.setSelected(true);
            setRoundModeVisible(true);

            if (roundVariantCombos.size() != lobby.getRoundVariants().size()) {
                roundVariantCombos.clear();
                if (roundRowsContainer != null)
                    roundRowsContainer.getChildren().clear();
                for (String v : lobby.getRoundVariants()) {
                    addRoundRow(v);
                }
            }
        } else if (!isHost) {
            if (roundModeCheck != null)
                roundModeCheck.setSelected(false);
            setRoundModeVisible(false);
        }
    }

    /**
     * ApplysHostPermissions for the host, so that only the host can change
     * settings, mode, bots, usw.
     *
     * @author juliappl
     */
    private void applyHostPermissions(boolean isHost) {
        if (gameNameField != null)
            gameNameField.setDisable(!isHost);
        if (modeCombo != null)
            modeCombo.setDisable(!isHost);
        if (botDifficultyCombo != null)
            botDifficultyCombo.setDisable(!isHost);
        if (privacyButton != null)
            privacyButton.setDisable(!isHost);

        for (HBox slot : new HBox[] { botSlot1Row, botSlot2Row, botSlot3Row }) {
            if (slot != null) {
                slot.setMouseTransparent(!isHost);
            }
        }
    }

    // @author sagarip
    // Shows one player slot as joined or empty depending on the server player list
    private void setPlayerSlot(Label nameLabel, Label metaLabel, ImageView avatarImage,
            java.util.List<String> players, java.util.List<Integer> avatars, int index) {
        if (nameLabel == null || metaLabel == null) {
            return;
        }

        if (index < players.size()) {
            String playerName = players.get(index);
            nameLabel.setText(playerName);
            metaLabel.setText("Joined");

            if (playerName != null && playerName.startsWith("Bot")) {
                setAvatar(avatarImage, "Bot-Avatar.png");
            } else if (avatars != null && index < avatars.size()) {
                setAvatar(avatarImage, AvatarSelectOverlay.getAvatarFilename(avatars.get(index)));
            } else {
                setAvatar(avatarImage, "Player-Icon.png");
            }
        } else {
            nameLabel.setText("Empty Slot");
            metaLabel.setText("Waiting");
            setAvatar(avatarImage, null);
        }
    }

    private void setupBackground() {
        if (backgroundImage != null && rootPane != null) {
            backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
            backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
            backgroundImage.setPreserveRatio(false);
            backgroundImage.setPickOnBounds(false);
        }

        if (vignetteLayer != null && rootPane != null) {
            vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
            vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());
        }
    }

    private void setupResponsiveScale() {
        if (rootPane == null || mainContent == null) {
            return;
        }

        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> applyResponsiveScale());
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> applyResponsiveScale());
        applyResponsiveScale();
    }

    private void applyResponsiveScale() {
        if (rootPane == null || mainContent == null) {
            return;
        }

        mainContent.setPrefWidth(REFERENCE_WIDTH);
        mainContent.setMaxWidth(REFERENCE_WIDTH);
        mainContent.setPrefHeight(REFERENCE_HEIGHT);
        mainContent.setMaxHeight(REFERENCE_HEIGHT);

        double width = Math.max(rootPane.getWidth(), 800);
        double height = Math.max(rootPane.getHeight(), 600);
        double scale = Math.min(width / REFERENCE_WIDTH, height / REFERENCE_HEIGHT);
        double clampedScale = Math.max(0.5, Math.min(scale, 1.5));

        mainContent.setScaleX(clampedScale);
        mainContent.setScaleY(clampedScale);
    }

    private void setupHeader() {
        if (headerLogo != null && headerLogo.getImage() == null) {
            try {
                headerLogo.setImage(new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
            } catch (Exception e) {
                System.out.println("Warning: Logo image not found.");
            }
        }
    }

    private void setupComboBoxes() {
        if (modeCombo != null) {
            modeCombo.getItems().addAll("Classic", "Junior", "Duo", "Trigon");
            modeCombo.getSelectionModel().selectFirst();
            modeCombo.setOnAction(e -> updateGameMode());
        }

        if (botDifficultyCombo != null) {
            botDifficultyCombo.getItems().addAll("Easy", "Medium", "Hard");
            botDifficultyCombo.getSelectionModel().selectFirst();
        }

        if (roundModeCheck != null)
            roundModeCheck.setSelected(false);
        setRoundModeVisible(false);
    }

    private void setupPlayerSlots() {
        if (hostNameLabel != null) {
            hostNameLabel.setText("You (Host)");
            int dbAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
            setAvatar(hostAvatarImage, AvatarSelectOverlay.getAvatarFilename(dbAvatarIndex));
        }
        resetBotSlot(bot1NameLabel, bot1MetaLabel, bot1AvatarImage);
        resetBotSlot(bot2NameLabel, bot2MetaLabel, bot2AvatarImage);
        resetBotSlot(bot3NameLabel, bot3MetaLabel, bot3AvatarImage);

        boolean lobbyExists = SessionStore.getCurrentLobbyId() != null && !SessionStore.getCurrentLobbyId().isBlank();
        setPlayerSlotsVisible(lobbyExists);

        updateGameMode();
    }

    private void setPlayerSlotsVisible(boolean visible) {
        for (HBox slot : new HBox[] { botSlot1Row, botSlot2Row, botSlot3Row }) {
            if (slot != null) {
                slot.setVisible(visible);
                slot.setManaged(visible);
            }
        }
    }

    private void setupButtons() {
        if (backButton != null)
            UiAnimations.setupButtonHoverAnimation(backButton);
        UiAnimations.clickButtonSound(backButton);
        if (createButton != null)
            UiAnimations.setupButtonHoverAnimation(createButton);
        UiAnimations.fancyButtonSound(createButton);
        if (chatSendButton != null)
            UiAnimations.setupButtonHoverAnimation(chatSendButton);
        UiAnimations.clickButtonSound(chatSendButton);
        if (settingsButton != null)
            UiAnimations.setupButtonHoverAnimation(settingsButton);
        UiAnimations.clickButtonSound(settingsButton);
        if (privacyButton != null)
            UiAnimations.setupButtonHoverAnimation(privacyButton);
        UiAnimations.clickButtonSound(privacyButton);
        if (addRoundButton != null)
            UiAnimations.setupButtonHoverAnimation(addRoundButton);
        UiAnimations.clickButtonSound(addRoundButton);
        if (removeRoundButton != null)
            UiAnimations.setupButtonHoverAnimation(removeRoundButton);
        UiAnimations.clickButtonSound(removeRoundButton);
    }

    private void setupChat() {
        if (chatMessagesBox != null) {
            Label sysMsg = new Label("System: Welcome to the lobby");
            sysMsg.getStyleClass().add("chat-message");
            sysMsg.setWrapText(true);
            sysMsg.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            chatMessagesBox.getChildren().add(sysMsg);
        }
    }

    private void animateContentEntry() {
        if (mainContent != null) {
            mainContent.setOpacity(0);
            mainContent.setTranslateY(30);
            new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(mainContent.opacityProperty(), 0),
                            new KeyValue(mainContent.translateYProperty(), 30)),
                    new KeyFrame(Duration.millis(800),
                            new KeyValue(mainContent.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(mainContent.translateYProperty(), 0, Interpolator.EASE_OUT)))
                    .play();
        }
    }

    private void updateGameMode() {
        if (modeCombo == null)
            return;
        String mode = modeCombo.getSelectionModel().getSelectedItem();
        if (mode == null)
            mode = "Classic";

        switch (mode) {
            case "Junior":
                maxPlayers = 2;
                break;
            case "Duo":
                maxPlayers = 2;
                break;
            case "Trigon":
                maxPlayers = 4;
                break;
            case "Classic":
                maxPlayers = 4;
                break;
            default:
                maxPlayers = 4;
                break;
        }

        updateSlotAvailability();
        updatePlayerCount();

        String lobbyId = SessionStore.getCurrentLobbyId();
        if (currentUserIsHost && lobbyId != null && !lobbyId.isBlank()) {
            try {
                new AuthService().updateLobbyMode(lobbyId, mode);
                SessionStore.setCurrentGameMode(mode.toUpperCase());
            } catch (Exception e) {
                e.printStackTrace();
                if (lobbySubtitleLabel != null) {
                    lobbySubtitleLabel.setText("Could not update game mode.");
                }
            }
        }
    }

    private void updateSlotAvailability() {
        setSlotEnabled(botSlot1Row, bot1NameLabel, bot1MetaLabel, bot1AvatarImage, 2);
        setSlotEnabled(botSlot2Row, bot2NameLabel, bot2MetaLabel, bot2AvatarImage, 3);
        setSlotEnabled(botSlot3Row, bot3NameLabel, bot3MetaLabel, bot3AvatarImage, 4);
    }

    private void setSlotEnabled(HBox slotBox, Label nameLabel, Label statusLabel, ImageView avatarImage,
            int playerIndex) {
        if (slotBox == null || nameLabel == null || statusLabel == null)
            return;

        boolean enabled = playerIndex <= maxPlayers;
        slotBox.setDisable(!enabled);
        slotBox.setMouseTransparent(!enabled);

        if (!enabled) {
            if (!slotBox.getStyleClass().contains("disabled-slot")) {
                slotBox.getStyleClass().add("disabled-slot");
            }
            nameLabel.setText("Unavailable");
            statusLabel.setText("Not available");
            setAvatar(avatarImage, null);
        } else {
            slotBox.getStyleClass().remove("disabled-slot");
            if (nameLabel.getText().equals("Unavailable")) {
                resetBotSlot(nameLabel, statusLabel, avatarImage);
            }
        }
    }

    private void setAvatar(ImageView view, String avatarName) {
        if (view == null)
            return;
        if (avatarName == null || avatarName.isEmpty()) {
            AvatarSelectOverlay.setAvatarImage(view, null, 68.0);
            return;
        }
        if (!AvatarSelectOverlay.setAvatarImage(view, avatarName, 68.0)) {
            System.out.println("Warning: Avatar image not found: " + avatarName);
        }
    }

    private void resetBotSlot(Label nameLabel, Label statusLabel, ImageView avatarImage) {
        if (nameLabel != null)
            nameLabel.setText("Empty Slot");
        if (statusLabel != null)
            statusLabel.setText("Click to add");
        setAvatar(avatarImage, null);
    }

    @FXML
    private void onRoundModeToggled() {
        boolean enabled = roundModeCheck != null && roundModeCheck.isSelected();
        setRoundModeVisible(enabled);
        if (enabled && roundVariantCombos.isEmpty()) {
            addRoundRow("Classic");
            addRoundRow("Classic");
        }
        syncRoundSettingsToServer();
    }

    @FXML
    private void onAddRoundClicked() {
        addRoundRow("Classic");
        syncRoundSettingsToServer();
    }

    @FXML
    private void onRemoveRoundClicked() {
        if (roundVariantCombos.isEmpty())
            return;
        roundVariantCombos.remove(roundVariantCombos.size() - 1);
        if (roundRowsContainer != null && !roundRowsContainer.getChildren().isEmpty()) {
            roundRowsContainer.getChildren().remove(roundRowsContainer.getChildren().size() - 1);
        }
        relabelRoundRows();
        syncRoundSettingsToServer();
    }

    private void syncRoundSettingsToServer() {
        if (!currentUserIsHost)
            return;
        String lobbyId = SessionStore.getCurrentLobbyId();
        if (lobbyId == null || lobbyId.isBlank())
            return;

        List<String> variants = isRoundModeEnabled() ? buildVariantList() : new ArrayList<>();
        new Thread(() -> {
            try {
                new AuthService().updateRoundVariants(lobbyId, variants);
            } catch (Exception e) {
                System.err.println("Could not sync round settings: " + e.getMessage());
            }
        }).start();
    }

    private void addRoundRow(String defaultMode) {
        if (roundRowsContainer == null)
            return;
        int roundNumber = roundVariantCombos.size() + 1;

        HBox row = new HBox(8.0);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label roundLabel = new Label("Round " + roundNumber);
        roundLabel.getStyleClass().add("lobby-field-label");
        roundLabel.setStyle("-fx-font-size: 14px;");
        roundLabel.setMinWidth(60);

        ComboBox<String> variantCombo = new ComboBox<>();
        variantCombo.getItems().addAll(ALL_MODES);
        variantCombo.getSelectionModel().select(defaultMode);
        variantCombo.getStyleClass().add("lobby-round-combo");
        variantCombo.setMaxWidth(Double.MAX_VALUE);
        variantCombo.setOnAction(e -> syncRoundSettingsToServer());
        HBox.setHgrow(variantCombo, javafx.scene.layout.Priority.ALWAYS);

        row.getChildren().addAll(roundLabel, variantCombo);
        roundRowsContainer.getChildren().add(row);
        roundVariantCombos.add(variantCombo);

        if (roundRowsScrollPane != null) {
            javafx.application.Platform.runLater(() -> roundRowsScrollPane.setVvalue(1.0));
        }
    }

    private void relabelRoundRows() {
        if (roundRowsContainer == null)
            return;
        List<javafx.scene.Node> rows = roundRowsContainer.getChildren();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i) instanceof HBox row) {
                if (!row.getChildren().isEmpty() && row.getChildren().get(0) instanceof Label lbl) {
                    lbl.setText("Round " + (i + 1));
                }
            }
        }
    }

    private void setRoundModeVisible(boolean enabled) {
        if (normalModeBox != null) {
            normalModeBox.setVisible(!enabled);
            normalModeBox.setManaged(!enabled);
        }
        if (roundModeSectionBox != null) {
            roundModeSectionBox.setVisible(enabled);
            roundModeSectionBox.setManaged(enabled);
        }
    }

    private boolean isRoundModeEnabled() {
        return roundModeCheck != null && roundModeCheck.isSelected();
    }

    private List<String> buildVariantList() {
        List<String> result = new ArrayList<>();
        for (ComboBox<String> combo : roundVariantCombos) {
            String v = combo.getValue();
            result.add(v != null ? v : "Classic");
        }
        return result;
    }

    @FXML
    private void onBotSlot1Clicked(MouseEvent event) {
        toggleBotSlot(bot1NameLabel, bot1MetaLabel, bot1AvatarImage);
    }

    @FXML
    private void onBotSlot2Clicked(MouseEvent event) {
        toggleBotSlot(bot2NameLabel, bot2MetaLabel, bot2AvatarImage);
    }

    @FXML
    private void onBotSlot3Clicked(MouseEvent event) {
        toggleBotSlot(bot3NameLabel, bot3MetaLabel, bot3AvatarImage);
    }

    // @author sestreit
    private void toggleBotSlot(Label nameLabel, Label statusLabel, ImageView avatarImage) {
        if (!currentUserIsHost) {
            return;
        }

        if (nameLabel == null || statusLabel == null) {
            return;
        }

        String current = nameLabel.getText();
        if (current.equals("Unavailable")) {
            return;
        }

        String lobbyId = SessionStore.getCurrentLobbyId();

        if (lobbyId == null || lobbyId.isBlank()) {
            return;
        }

        try {
            AuthService authService = new AuthService();

            if (current.startsWith("Bot")) {
                LobbyResponse lobby = authService.removeBotFromLobby(lobbyId, current);
                displayLobbyPlayers(lobby);
                return;
            }

            if (current.equals("Empty Slot")) {
                String difficulty = "Easy";

                if (botDifficultyCombo != null
                        && botDifficultyCombo.getSelectionModel().getSelectedItem() != null) {
                    difficulty = botDifficultyCombo.getSelectionModel().getSelectedItem();
                }

                String botName = "Bot " + nextAvailableBotNumber() + " (" + difficulty + ")";
                LobbyResponse lobby = authService.addBotToLobby(lobbyId, botName);
                displayLobbyPlayers(lobby);
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (lobbySubtitleLabel != null) {
                lobbySubtitleLabel.setText("Could not update bot slot.");
            }
        }
    }

    private boolean isOccupied(Label nameLabel) {
        return nameLabel != null && (nameLabel.getText().startsWith("Bot")
                || (!nameLabel.getText().equals("Empty Slot") && !nameLabel.getText().equals("Unavailable")));
    }

    private void updatePlayerCount() {
        int count = 1;
        if (isOccupied(bot1NameLabel) && 2 <= maxPlayers)
            count++;
        if (isOccupied(bot2NameLabel) && 3 <= maxPlayers)
            count++;
        if (isOccupied(bot3NameLabel) && 4 <= maxPlayers)
            count++;

        if (playersTitleLabel != null) {
            playersTitleLabel.setText("Players (" + count + "/" + maxPlayers + ")");
        }

        if (playerCountLabel != null) {
            playerCountLabel.setText(count + " Players");
        }

        if (lobbySubtitleLabel != null) {
            String currentLobbyId = SessionStore.getCurrentLobbyId();
            boolean lobbyExists = currentLobbyId != null && !currentLobbyId.isBlank();
            if (!lobbyExists) {
                lobbySubtitleLabel.setText("Create Lobby by pressing the Create button");
            } else if (count >= 2) {
                lobbySubtitleLabel.setText("Press Start Game to play");
            } else {
                lobbySubtitleLabel.setText("Waiting for players...");
            }
        }
    }

    @FXML
    private void onBackClicked(ActionEvent event) {
        String lobbyId = SessionStore.getCurrentLobbyId();

        if (lobbyId != null && !lobbyId.isBlank()) {
            try {
                new AuthService().leaveLobby(lobbyId);
            } catch (Exception e) {
                e.printStackTrace();
            }

            SessionStore.clearGameContext();
            LobbyDiscoveryService.stopBroadcastingLobby();
        }

        animateExit(() -> {
            try {
                Stage stage = (Stage) rootPane.getScene().getWindow();
                SceneManager.switchTo(stage, "HomeView.fxml");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    @FXML
    private void onCreateClicked(ActionEvent event) {
        try {
            AuthService authService = new AuthService();

            if (SessionStore.getCurrentLobbyId() != null && !currentUserIsHost) {
                if (lobbySubtitleLabel != null) {
                    lobbySubtitleLabel.setText("Only the host can start the game.");
                }
                return;
            }

            if (SessionStore.getCurrentLobbyId() == null) {
                if (gameNameField == null)
                    return;

                String gameName = gameNameField.getText().trim();
                if (gameName.isEmpty()) {
                    shakeNode(gameNameField);
                    return;
                }

                String mode = modeCombo != null ? modeCombo.getSelectionModel().getSelectedItem() : "Classic";

                LobbyResponse lobby = authService.createLobby(gameName, mode);
                SessionStore.setCurrentLobbyId(lobby.getLobbyId());
                currentUserIsHost = true;
                LobbyDiscoveryService.startBroadcastingLobby(lobby.getLobbyId());
                startLobbyRefresh();
                refreshLobbyFromServer();
                System.out.println("Lobby discovery started for code: " + lobby.getLobbyId());

                if (lobbySubtitleLabel != null) {
                    lobbySubtitleLabel.setText("Waiting for players...");
                }

                if (createButton != null) {
                    createButton.setText("Start");
                }

                setPlayerSlotsVisible(true);
                loadAndDisplayLobbyId();

                System.out.println("Lobby created with id: " + lobby.getLobbyId());
                return;
            }

            GameStateResponse gameState = authService.startGame(SessionStore.getCurrentLobbyId());
            SessionStore.setCurrentGameId(gameState.getGameId());
            SessionStore.setCurrentGameMode(gameState.getGameMode());
            LobbyDiscoveryService.stopBroadcastingLobby();
            System.out.println("Lobby discovery stopped.");

            System.out.println("Game started with id: " + gameState.getGameId());
            String[] names = new String[4];
            boolean[] active = new boolean[4];
            int count = 0;
            List<String> players = gameState.getPlayers();
            if (players != null) {
                for (int i = 0; i < names.length && i < players.size(); i++) {
                    names[i] = players.get(i);
                    active[i] = names[i] != null && !names[i].isBlank();
                    if (active[i]) {
                        count++;
                    }
                }
            }
            SessionStore.setPlayerNames(names);
            SessionStore.setActiveSlots(active);
            SessionStore.setPlayerCount(count);

            final String[] finalNames = names;
            animateExit(() -> {
                try {
                    Stage stage = (Stage) rootPane.getScene().getWindow();
                    String targetView;
                    if (isRoundModeEnabled()) {
                        List<String> variants = buildVariantList();
                        if (variants.isEmpty()) {
                            String mode = modeCombo != null ? modeCombo.getSelectionModel().getSelectedItem()
                                    : "Classic";
                            variants.add(mode != null ? mode : "Classic");
                        }
                        RoundSession.start(variants, finalNames);
                        targetView = RoundSession.currentVariantFxml();
                        } else {
                            RoundSession.reset();
                            String mode = gameState.getGameMode() != null ? gameState.getGameMode() : "Classic";
                            targetView = resolveModeFxml(mode);
                        }
                    SceneManager.switchTo(stage, targetView);
                    stage.setFullScreen(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

        } catch (Exception ex) {
            ex.printStackTrace();

            if (lobbySubtitleLabel != null) {
                lobbySubtitleLabel.setText("Could not create or start lobby.");
            }
        }
    }

    @FXML
    private void onChatSendClicked(ActionEvent event) {
        if (chatInputField == null)
            return;
        String text = chatInputField.getText().trim();
        if (text.isEmpty())
            return;
        chatInputField.clear();

        String lobbyId = SessionStore.getCurrentLobbyId();
        if (lobbyId == null || lobbyId.isBlank())
            return;

        String sender = SessionStore.getCurrentUsername();
        if (sender == null || sender.isBlank())
            sender = "You";

        final String finalSender = sender;
        new Thread(() -> {
            try {
                AuthService authService = new AuthService();
                authService.sendLobbyChatMessage(lobbyId, finalSender, text);
                java.util.List<String> messages = authService.getLobbyChatMessages(lobbyId);
                javafx.application.Platform.runLater(() -> displayNewMessages(messages));
            } catch (Exception e) {
                System.err.println("Could not send chat message: " + e.getMessage());
            }
        }).start();
    }

    @FXML
    private void onSettingsClicked(ActionEvent event) {
        try {
            de.blokus.gui.SettingsOverlay.getInstance().show(rootPane);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void onPrivacyClicked(ActionEvent event) {
        isPrivateLobby = !isPrivateLobby;
        String iconPath = isPrivateLobby ? "/de/blokus/images/closed-lock.png" : "/de/blokus/images/open-lock.png";
        try {
            if (privacyIcon != null) {
                privacyIcon.setImage(new Image(getClass().getResource(iconPath).toExternalForm()));
            }
        } catch (Exception e) {
            System.out.println("Warning: Lock icon not found.");
        }
    }

    // Load and display the current Lobby ID in the UI
    private void loadAndDisplayLobbyId() {
        String currentLobbyId = SessionStore.getCurrentLobbyId();
        if (currentLobbyId != null && !currentLobbyId.isEmpty() && lobbyIdLabel != null) {
            lobbyIdLabel.setText("#" + currentLobbyId);
            System.out.println("Displayed Lobby ID: " + currentLobbyId);
        }
    }

    private void shakeNode(javafx.scene.Node node) {
        if (node == null)
            return;
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setInterpolator(Interpolator.LINEAR);
        shake.setOnFinished(e -> node.setTranslateX(0));
        shake.play();
    }

    private void animateExit(Runnable onFinished) {
        if (mainContent == null) {
            onFinished.run();
            return;
        }

        javafx.animation.ScaleTransition zoom = new javafx.animation.ScaleTransition(Duration.millis(350), mainContent);
        zoom.setToX(0.92);
        zoom.setToY(0.92);
        zoom.setInterpolator(Interpolator.EASE_IN);

        FadeTransition fade = new FadeTransition(Duration.millis(350), mainContent);
        fade.setToValue(0);
        fade.setInterpolator(Interpolator.EASE_IN);

        ParallelTransition exit = new ParallelTransition(zoom, fade);
        exit.setOnFinished(e -> onFinished.run());
        exit.play();
    }

    private void startParticleAnimation() {
        if (particleLayer != null) {
            Timeline spawner = new Timeline(
                    new KeyFrame(Duration.millis(1400), e -> spawnFallingPiece()));
            spawner.setCycleCount(Timeline.INDEFINITE);
            spawner.play();

            for (int i = 0; i < 3; i++) {
                spawnFallingPiece();
            }
        }
    }

    private void spawnFallingPiece() {
        if (particleLayer == null || rootPane == null)
            return;

        int[][] shape = PIECE_SHAPES[random.nextInt(PIECE_SHAPES.length)];
        Color color = COLORS[random.nextInt(COLORS.length)];
        double cellSize = 6 + random.nextDouble() * 12;

        javafx.scene.Group piece = new javafx.scene.Group();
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

        javafx.animation.RotateTransition tumble = new javafx.animation.RotateTransition(Duration.millis(dur), piece);
        tumble.setByAngle(60 + random.nextDouble() * 120);
        tumble.setInterpolator(Interpolator.LINEAR);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(dur * 0.5), piece);
        fadeOut.setFromValue(piece.getOpacity());
        fadeOut.setToValue(0);
        fadeOut.setDelay(Duration.millis(dur * 0.5));

        ParallelTransition anim = new ParallelTransition(fall, tumble, fadeOut);
        anim.setOnFinished(e -> particleLayer.getChildren().remove(piece));
        anim.play();
    }

    private void handleRemoteGameStart(LobbyResponse lobby) {
        if (lobbyRefreshTimeline != null) {
            lobbyRefreshTimeline.stop();
        }

        SessionStore.setCurrentGameId(lobby.getGameId());
        SessionStore.setCurrentGameMode(lobby.getGameMode() != null ? lobby.getGameMode().toString() : null);

        LobbyDiscoveryService.stopBroadcastingLobby();

        String[] names = new String[4];
        boolean[] active = new boolean[4];
        int count = 0;
        List<String> players = lobby.getPlayers();
        if (players != null) {
            for (int i = 0; i < names.length && i < players.size(); i++) {
                names[i] = players.get(i);
                active[i] = names[i] != null && !names[i].isBlank();
                if (active[i]) {
                    count++;
                }
            }
        }
        SessionStore.setPlayerNames(names);
        SessionStore.setActiveSlots(active);
        SessionStore.setPlayerCount(count);

        final String[] finalNames = names;
        animateExit(() -> {
            try {
                Stage stage = (Stage) rootPane.getScene().getWindow();
                String targetView;

                boolean roundMode = (lobby.getRoundVariants() != null && !lobby.getRoundVariants().isEmpty())
                        || isRoundModeEnabled();

                if (roundMode) {
                    List<String> variants = lobby.getRoundVariants();
                    if (variants == null || variants.isEmpty()) {
                        variants = buildVariantList();
                    }
                    if (variants.isEmpty()) {
                        String mode = lobby.getGameMode() != null ? lobby.getGameMode().toString() : "Classic";
                        variants.add(mode);
                    }
                    RoundSession.start(variants, finalNames);
                    targetView = RoundSession.currentVariantFxml();
                } else {
                    RoundSession.reset();
                    String mode = lobby.getGameMode() != null ? lobby.getGameMode().toString() : "Classic";
                    targetView = resolveModeFxml(mode);
                }
                SceneManager.switchTo(stage, targetView);
                stage.setFullScreen(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    // @author sagarip
    private int nextAvailableBotNumber() {
        boolean[] usedBotNumbers = new boolean[4];

        markBotNumberAsUsed(usedBotNumbers, bot1NameLabel);
        markBotNumberAsUsed(usedBotNumbers, bot2NameLabel);
        markBotNumberAsUsed(usedBotNumbers, bot3NameLabel);

        for (int number = 1; number <= 3; number++) {
            if (!usedBotNumbers[number]) {
                return number;
            }
        }

        return 3;
    }

    // @author sagarip
    private void markBotNumberAsUsed(boolean[] usedBotNumbers, Label nameLabel) {
        if (nameLabel == null || nameLabel.getText() == null) {
            return;
        }

        String name = nameLabel.getText();

        if (!name.startsWith("Bot ")) {
            return;
        }

        int start = "Bot ".length();
        int end = start;

        while (end < name.length() && Character.isDigit(name.charAt(end))) {
            end++;
        }

        if (end == start) {
            return;
        }

        try {
            int number = Integer.parseInt(name.substring(start, end));

            if (number >= 1 && number <= 3) {
                usedBotNumbers[number] = true;
            }
        } catch (NumberFormatException ignored) {
        }
    }

}