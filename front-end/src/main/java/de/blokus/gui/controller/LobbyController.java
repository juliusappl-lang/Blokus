package de.blokus.gui.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.RoundSetupOverlay;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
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

/**
 * Controller for the lobby screen.
 * Handles lobby creation, player slot management, game mode selection,
 * chat, round-based setup, and transitions to the game screen.
 *
 * @author juliappl
 */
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
    private VBox normalModeBox;
    @FXML
    private Button roundModeButton;

    private final List<String> roundVariants = new ArrayList<>();
    private int currentPlayerCount = 1;

    /**
     * Returns {@code true} for game modes that are limited to two players (Junior, Duo).
     *
     * @param mode the mode name to check
     * @return {@code true} if the mode is two-player only
     * @author juliappl
     */
    static boolean isTwoPlayerMode(String mode) {
        return "Junior".equalsIgnoreCase(mode) || "Duo".equalsIgnoreCase(mode);
    }

    /**
     * Returns the FXML filename for the game screen that matches the given mode.
     * Trigon uses its own view; all other modes use {@code GameView.fxml}.
     *
     * @param mode the game mode string (case-insensitive); {@code null} defaults to Classic
     * @return the FXML filename to load
     * @author juliappl
     */
    static String resolveModeFxml(String mode) {
        if (mode == null) {
            return "GameView.fxml";
        }

        if ("Trigon".equalsIgnoreCase(mode)) {
            return "TrigonModeGameView.fxml";
        }

        if ("Junior".equalsIgnoreCase(mode)) {
            return "GameView.fxml";
        }

        if ("Duo".equalsIgnoreCase(mode)) {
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

    /**
     * Initializes the lobby screen: starts server refresh, sets up background,
     * scaling, header, combo boxes, player slots, buttons, chat, particle
     * animation, content entry animation, and displays the current lobby ID.
     *
     * @author juliappl
     */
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
    // Starts a refresh loop so the lobby can show the newest server state.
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
    // Loads the current lobby and chat state from the server.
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

    /**
     * Appends any chat messages that arrived since the last refresh to the chat box
     * and scrolls to the bottom.
     *
     * @param messages the full message list from the server
     * @author juliappl
     */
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
    // Copies the server lobby data into the local player slots.
    private void displayLobbyPlayers(LobbyResponse lobby) {
        if (lobby == null || lobby.getPlayers() == null) {
            return;
        }

        java.util.List<String> playersList = lobby.getPlayers();
        java.util.List<Integer> avatarsList = lobby.getAvatarIndices();
        String[] namesArr = new String[4];
        boolean[] activeArr = new boolean[4];
        int[] avatarsArr = new int[4];
        for (int i = 0; i < 4 && i < playersList.size(); i++) {
            namesArr[i] = playersList.get(i);
            activeArr[i] = namesArr[i] != null && !namesArr[i].isBlank();
            avatarsArr[i] = (avatarsList != null && i < avatarsList.size() && avatarsList.get(i) != null)
                    ? avatarsList.get(i) : -1;
        }
        SessionStore.setPlayerNames(namesArr);
        SessionStore.setActiveSlots(activeArr);
        SessionStore.setPlayerAvatars(avatarsArr);

        java.util.List<String> players = playersList;

        if (lobbyIdLabel != null) {
            lobbyIdLabel.setText("#" + lobby.getLobbyId());
        }

        if (gameNameField != null && lobby.getLobbyName() != null && !lobby.getLobbyName().isBlank()) {
            gameNameField.setText(lobby.getLobbyName());
        }

        if (hostNameLabel != null) {
            if (!players.isEmpty()) {
                hostNameLabel.setText(players.get(0) );
            } else {
                hostNameLabel.setText(lobby.getHostUsername() );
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
        currentPlayerCount = playerAmount;
        refreshModeComboAvailability();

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

        if (!isHost) {
            if (lobby.getRoundVariants() != null && !lobby.getRoundVariants().isEmpty()) {
                roundVariants.clear();
                roundVariants.addAll(lobby.getRoundVariants());
            } else {
                roundVariants.clear();
            }
            updateRoundModeButtonLabel();
            updateNormalModeVisibility();

            if (modeCombo != null && lobby.getGameMode() != null) {
                String serverMode = normalizeMode(lobby.getGameMode().toString());
                String selected = modeCombo.getSelectionModel().getSelectedItem();
                if (!serverMode.equalsIgnoreCase(selected)) {
                    modeCombo.getSelectionModel().select(serverMode);
                }
            }
        }
    }

    /**
     * Converts a raw server-side mode string (e.g. {@code "JUNIOR"}) to the
     * display name used in the mode combo box (e.g. {@code "Junior"}).
     *
     * @param raw the raw mode string from the server; may be {@code null}
     * @return the normalised display name, defaulting to {@code "Classic"}
     * @author juliappl
     */
    static String normalizeMode(String raw) {
        if (raw == null) return "Classic";
        switch (raw.toUpperCase()) {
            case "JUNIOR": return "Junior";
            case "DUO":    return "Duo";
            case "TRIGON": return "Trigon";
            default:        return "Classic";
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
        if (roundModeButton != null)
            roundModeButton.setDisable(!isHost);

        for (HBox slot : new HBox[] { botSlot1Row, botSlot2Row, botSlot3Row }) {
            if (slot != null) {
                slot.setMouseTransparent(!isHost);
            }
        }
    }

    // @author sagarip
    // Shows one lobby slot from the player data returned by the server.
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

    /**
     * Binds the background image and vignette overlay to the root pane dimensions.
     *
     * @author juliappl
     */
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

    /**
     * Registers listeners on the root pane that recompute the main content scale
     * whenever the window is resized.
     *
     * @author juliappl
     */
    private void setupResponsiveScale() {
        if (rootPane == null || mainContent == null) {
            return;
        }

        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> applyResponsiveScale());
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> applyResponsiveScale());
        applyResponsiveScale();
    }

    /**
     * Scales the main content pane to fit the current window size, clamped
     * between 0.5× and 1.5× of the reference resolution (1920×1080).
     *
     * @author juliappl
     */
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

    /**
     * Loads and sets the header logo image if it has not already been set.
     *
     * @author juliappl
     */
    private void setupHeader() {
        if (headerLogo != null && headerLogo.getImage() == null) {
            try {
                headerLogo.setImage(new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
            } catch (Exception e) {
                System.out.println("Warning: Logo image not found.");
            }
        }
    }

    /**
     * Populates the mode and bot-difficulty combo boxes with their options and
     * wires the mode-change handler.
     *
     * @author juliappl
     */
    private void setupComboBoxes() {
        if (modeCombo != null) {
            modeCombo.getItems().addAll("Classic", "Junior", "Duo", "Trigon");
            modeCombo.getSelectionModel().selectFirst();
            modeCombo.setOnAction(e -> updateGameMode());
            modeCombo.setCellFactory(lv -> new ListCell<>() {
                {
                    keepComboPopupWidth(modeCombo, lv);
                }

                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setDisable(false);
                        setOpacity(1.0);
                    } else {
                        setText(item);
                        boolean disabled = currentPlayerCount > 2 && isTwoPlayerMode(item);
                        setDisable(disabled);
                        setOpacity(disabled ? 0.4 : 1.0);
                    }
                }
            });
        }

        if (botDifficultyCombo != null) {
            botDifficultyCombo.getItems().addAll("Easy", "Medium", "Hard");
            botDifficultyCombo.getSelectionModel().selectFirst();
            botDifficultyCombo.setCellFactory(lv -> {
                keepComboPopupWidth(botDifficultyCombo, lv);
                return new ListCell<>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item);
                    }
                };
            });
        }

        updateRoundModeButtonLabel();
        updateNormalModeVisibility();
    }

    /**
     * Keeps the dropdown list aligned with the visible combo box width.
     *
     * @author sagarip
     */
    private void keepComboPopupWidth(ComboBox<String> comboBox, ListView<String> listView) {
        double fallbackWidth = comboBox.getPrefWidth() > 0 ? comboBox.getPrefWidth() : 320.0;

        listView.setMinWidth(fallbackWidth);
        listView.setPrefWidth(fallbackWidth);
        listView.setMaxWidth(fallbackWidth);
        listView.minWidthProperty().bind(comboBox.widthProperty());
        listView.prefWidthProperty().bind(comboBox.widthProperty());
        listView.maxWidthProperty().bind(comboBox.widthProperty());
    }

    /**
     * Initializes the host and bot player slot rows with default values and
     * sets their visibility based on whether a lobby already exists.
     *
     * @author juliappl
     */
    private void setupPlayerSlots() {
        if (hostNameLabel != null) {
            hostNameLabel.setText("You");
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

    /**
     * Shows or hides all three bot slot rows.
     *
     * @param visible {@code true} to show the slots, {@code false} to hide them
     * @author juliappl
     */
    private void setPlayerSlotsVisible(boolean visible) {
        for (HBox slot : new HBox[] { botSlot1Row, botSlot2Row, botSlot3Row }) {
            if (slot != null) {
                slot.setVisible(visible);
                slot.setManaged(visible);
            }
        }
    }

    /**
     * Wires hover animations and click sounds onto all lobby buttons.
     *
     * @author juliappl
     */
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
        if (roundModeButton != null)
            UiAnimations.setupButtonHoverAnimation(roundModeButton);
        UiAnimations.clickButtonSound(roundModeButton);
    }

    /**
     * Adds the initial system welcome message to the lobby chat box.
     *
     * @author juliappl
     */
    private void setupChat() {
        if (chatMessagesBox != null) {
            Label sysMsg = new Label("System: Welcome to the lobby");
            sysMsg.getStyleClass().add("chat-message");
            sysMsg.setWrapText(true);
            sysMsg.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            chatMessagesBox.getChildren().add(sysMsg);
        }
    }

    /**
     * Plays a fade-in and slide-up entry animation on the main content pane.
     *
     * @author juliappl
     */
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

    /**
     * Reads the selected game mode, adjusts the maximum player count, updates
     * slot availability, and notifies the server if the current user is the host.
     *
     * @author juliappl
     */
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

    /**
     * Enables or disables each bot slot based on the current {@code maxPlayers} value.
     *
     * @author juliappl
     */
    private void updateSlotAvailability() {
        setSlotEnabled(botSlot1Row, bot1NameLabel, bot1MetaLabel, bot1AvatarImage, 2);
        setSlotEnabled(botSlot2Row, bot2NameLabel, bot2MetaLabel, bot2AvatarImage, 3);
        setSlotEnabled(botSlot3Row, bot3NameLabel, bot3MetaLabel, bot3AvatarImage, 4);
    }

    /**
     * Enables or disables a bot slot row based on whether its player index is within
     * the allowed player count for the current mode.
     *
     * @param slotBox      the HBox container for the slot
     * @param nameLabel    the name label in the slot
     * @param statusLabel  the status label in the slot
     * @param avatarImage  the avatar image view in the slot
     * @param playerIndex  1-based player index (2–4)
     * @author juliappl
     */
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

    /**
     * Loads an avatar image by filename and sets it on the given ImageView.
     * Clears the image if {@code avatarName} is {@code null} or empty.
     *
     * @param view       the target ImageView
     * @param avatarName the avatar filename, or {@code null} to clear
     * @author juliappl
     */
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

    /**
     * Resets a bot slot row to its default empty state ("Empty Slot / Click to add").
     *
     * @param nameLabel    the name label to reset
     * @param statusLabel  the status label to reset
     * @param avatarImage  the avatar image view to clear
     * @author juliappl
     */
    private void resetBotSlot(Label nameLabel, Label statusLabel, ImageView avatarImage) {
        if (nameLabel != null)
            nameLabel.setText("Empty Slot");
        if (statusLabel != null)
            statusLabel.setText("Click to add");
        setAvatar(avatarImage, null);
    }

    /**
     * Opens the round-setup overlay so the host can configure round variants.
     * No-op for non-host players in an active lobby.
     *
     * @param event the action event from the button
     * @author juliappl
     */
    @FXML
    private void onRoundModeButtonClicked(ActionEvent event) {
        String lobbyId = SessionStore.getCurrentLobbyId();
        boolean lobbyExists = lobbyId != null && !lobbyId.isBlank();
        if (lobbyExists && !currentUserIsHost) {
            return;
        }
        List<String> seed = new ArrayList<>(roundVariants);
        if (seed.isEmpty()) {
            seed.add("Classic");
            seed.add("Classic");
        }
        new RoundSetupOverlay().show(rootPane, seed, currentPlayerCount, selected -> {
            roundVariants.clear();
            if (selected != null) {
                roundVariants.addAll(selected);
            }
            updateRoundModeButtonLabel();
            updateNormalModeVisibility();
            updateRoundBasedSlots();
            syncRoundSettingsToServer();
        });
    }

    /**
     * Sends the current round variant list to the server in a background thread.
     * No-op if the current user is not the host or no lobby exists.
     *
     * @author juliappl
     */
    private void syncRoundSettingsToServer() {
        if (!currentUserIsHost)
            return;
        String lobbyId = SessionStore.getCurrentLobbyId();
        if (lobbyId == null || lobbyId.isBlank())
            return;

        List<String> variants = new ArrayList<>(roundVariants);
        new Thread(() -> {
            try {
                new AuthService().updateRoundVariants(lobbyId, variants);
            } catch (Exception e) {
                System.err.println("Could not sync round settings: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Adjusts the maximum player count and slot availability based on the first
     * round variant when round-based mode is active. Two-player variants (Junior,
     * Duo) lock slots 3 and 4 to "Unavailable"; all other variants restore the
     * full four-player capacity.
     *
     * @author juliappl
     */
    private void updateRoundBasedSlots() {
        if (isRoundModeEnabled() && !roundVariants.isEmpty() && isTwoPlayerMode(roundVariants.get(0))) {
            maxPlayers = 2;
        } else if (isRoundModeEnabled()) {
            maxPlayers = 4;
        }
        updateSlotAvailability();
        updatePlayerCount();
    }

    /**
     * Re-evaluates which combo box items are selectable based on the current player
     * count, and forces the cell factory to re-render all items.
     *
     * @author juliappl
     */
    private void refreshModeComboAvailability() {
        if (modeCombo == null) return;
        String selected = modeCombo.getSelectionModel().getSelectedItem();
        if (currentPlayerCount > 2 && isTwoPlayerMode(selected)) {
            modeCombo.getSelectionModel().select("Classic");
        }
        javafx.util.Callback<javafx.scene.control.ListView<String>, javafx.scene.control.ListCell<String>> factory =
                modeCombo.getCellFactory();
        modeCombo.setCellFactory(null);
        modeCombo.setCellFactory(factory);
    }

    /**
     * Updates the round-mode button label to reflect how many rounds are configured,
     * or shows the default label if no rounds are set.
     *
     * @author juliappl
     */
    private void updateRoundModeButtonLabel() {
        if (roundModeButton == null)
            return;
        if (roundVariants.isEmpty()) {
            roundModeButton.setText("Round-Based Mode");
        } else {
            roundModeButton.setText("Round-Based Mode (" + roundVariants.size() + ")");
        }
    }

    /**
     * Shows the normal-mode options box when round mode is disabled,
     * and hides it when round mode is active.
     *
     * @author juliappl
     */
    private void updateNormalModeVisibility() {
        boolean enabled = isRoundModeEnabled();
        if (normalModeBox != null) {
            normalModeBox.setVisible(!enabled);
            normalModeBox.setManaged(!enabled);
        }
    }

    /**
     * Returns {@code true} if at least one round variant has been configured.
     *
     * @return {@code true} when round mode is active
     * @author juliappl
     */
    private boolean isRoundModeEnabled() {
        return !roundVariants.isEmpty();
    }

    /**
     * Returns a defensive copy of the current round variant list.
     *
     * @return a new {@link List} containing the configured round variants
     * @author juliappl
     */
    private List<String> buildVariantList() {
        return new ArrayList<>(roundVariants);
    }

    /**
     * FXML handler for bot slot 1 click; toggles the bot in that slot.
     *
     * @param event the mouse event
     * @author juliappl
     */
    @FXML
    private void onBotSlot1Clicked(MouseEvent event) {
        toggleBotSlot(bot1NameLabel, bot1MetaLabel, bot1AvatarImage);
    }

    /**
     * FXML handler for bot slot 2 click; toggles the bot in that slot.
     *
     * @param event the mouse event
     * @author juliappl
     */
    @FXML
    private void onBotSlot2Clicked(MouseEvent event) {
        toggleBotSlot(bot2NameLabel, bot2MetaLabel, bot2AvatarImage);
    }

    /**
     * FXML handler for bot slot 3 click; toggles the bot in that slot.
     *
     * @param event the mouse event
     * @author juliappl
     */
    @FXML
    private void onBotSlot3Clicked(MouseEvent event) {
        toggleBotSlot(bot3NameLabel, bot3MetaLabel, bot3AvatarImage);
    }

    /**
     * Adds or removes a bot in the given slot: if the slot shows a bot name it is
     * removed from the server lobby; if it shows "Empty Slot" a new bot is added.
     * No-op for non-host players or disabled slots.
     *
     * @param nameLabel   the slot name label
     * @param statusLabel the slot status label
     * @param avatarImage the slot avatar image view
     * @author sestreit
     */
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

    /**
     * Returns {@code true} if the given slot label indicates an occupied slot
     * (contains a bot or human player name, not "Empty Slot" or "Unavailable").
     *
     * @param nameLabel the name label of the slot to check
     * @return {@code true} if the slot is occupied
     * @author juliappl
     */
    private boolean isOccupied(Label nameLabel) {
        return nameLabel != null && (nameLabel.getText().startsWith("Bot")
                || (!nameLabel.getText().equals("Empty Slot") && !nameLabel.getText().equals("Unavailable")));
    }

    /**
     * Recounts occupied player slots, updates the player-count labels and subtitle,
     * and refreshes the mode combo availability.
     *
     * @author juliappl
     */
    private void updatePlayerCount() {
        int count = 1;
        if (isOccupied(bot1NameLabel) && 2 <= maxPlayers)
            count++;
        if (isOccupied(bot2NameLabel) && 3 <= maxPlayers)
            count++;
        if (isOccupied(bot3NameLabel) && 4 <= maxPlayers)
            count++;

        currentPlayerCount = count;
        refreshModeComboAvailability();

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

    /**
     * Handles the back button: leaves the current lobby on the server, clears
     * the game context, and navigates back to the home screen with an exit animation.
     *
     * @param event the action event from the button
     * @author juliappl
     */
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

    /**
     * Handles the create/start button: creates a new lobby if none exists, or
     * starts the game and transitions to the appropriate game screen.
     *
     * @param event the action event from the button
     * @author juliappl
     */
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

            if (isRoundModeEnabled()) {
                List<String> firstVariantList = buildVariantList();
                if (!firstVariantList.isEmpty()) {
                    String firstVariant = firstVariantList.get(0);
                    try {
                        authService.updateLobbyMode(SessionStore.getCurrentLobbyId(), firstVariant);
                    } catch (Exception ignored) {
                    }
                }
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
                        SessionStore.setCurrentGameMode(RoundSession.currentVariantName().toUpperCase());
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

    /**
     * Sends the chat input field content to the server and refreshes the message list.
     *
     * @param event the action event from the button
     * @author juliappl
     */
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

    /**
     * Opens the settings overlay.
     *
     * @param event the action event from the button
     * @author juliappl
     */
    @FXML
    private void onSettingsClicked(ActionEvent event) {
        try {
            de.blokus.gui.SettingsOverlay.getInstance().show(rootPane);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Toggles the lobby privacy state and updates the lock icon accordingly.
     *
     * @param event the action event from the button
     * @author juliappl
     */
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

    /**
     * Reads the current lobby ID from {@link SessionStore} and displays it
     * in the lobby ID label.
     *
     * @author juliappl
     */
    private void loadAndDisplayLobbyId() {
        String currentLobbyId = SessionStore.getCurrentLobbyId();
        if (currentLobbyId != null && !currentLobbyId.isEmpty() && lobbyIdLabel != null) {
            lobbyIdLabel.setText("#" + currentLobbyId);
            System.out.println("Displayed Lobby ID: " + currentLobbyId);
        }
    }

    /**
     * Plays a horizontal shake animation on the given node to signal invalid input.
     *
     * @param node the node to shake; no-op if {@code null}
     * @author juliappl
     */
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

    /**
     * Plays a zoom-out and fade-out exit animation on the main content pane,
     * then runs the given callback.
     *
     * @param onFinished callback to execute after the animation completes
     * @author juliappl
     */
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

    /**
     * Starts the background particle animation that spawns falling Blokus pieces
     * at a fixed interval, and pre-spawns three pieces on startup.
     *
     * @author juliappl
     */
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

    /**
     * Spawns a single randomly shaped and colored Blokus piece that falls and
     * tumbles across the particle layer before fading out and removing itself.
     *
     * @author juliappl
     */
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

    /**
     * Called for non-host players when the server lobby status changes to RUNNING.
     * Stops the refresh timeline, stores game state in {@link SessionStore}, and
     * transitions to the appropriate game screen.
     *
     * @param lobby the lobby response containing the started game's data
     * @author juliappl
     */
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
                    SessionStore.setCurrentGameMode(RoundSession.currentVariantName().toUpperCase());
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
    // Finds the first bot number that is not already shown in the lobby.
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
    // Marks an existing bot label as used so duplicate bot names are avoided.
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
