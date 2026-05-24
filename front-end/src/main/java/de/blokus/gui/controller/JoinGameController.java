package de.blokus.gui.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.LobbyDiscoveryService;
import de.blokus.network.server.NetworkManager;
import de.blokus.shared.LobbyResponse;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class JoinGameController {

    private static final Logger LOG = Logger.getLogger(JoinGameController.class.getName());

    @FXML private StackPane rootpane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private Pane particleLayer;
    @FXML private VBox joinLogoBox;
    @FXML private VBox joinContentCard;
    @FXML private ImageView logoImage;
    @FXML private TextField ipField;
    @FXML private Button joinButton;
    @FXML private Button backToMainMenuButton;
    @FXML private Button refreshButton;
    @FXML private VBox lobbyListVBox;
    private final Map<String, String> discoveredLobbyHosts = new ConcurrentHashMap<>();
    private final Set<String> displayedLobbyIds = ConcurrentHashMap.newKeySet();


    /**
     * Initializes the controller: binds background sizes, sets up UI animations and starts lobby discovery.
     *
     * @author lohuber
     */
    @FXML
    private void initialize() {
        setupBackground();
        setupLogo();
        setupContentEntry();
        setupButtons();
        startFallingPieces();
        startLobbyDiscovery();
    }

    /**
     * Configures background and overlay panes and binds their sizes to the root pane.
     *
     * @author lohuber
     */
    private void setupBackground() {
        if (backgroundImage != null && rootpane != null) {
            backgroundImage.fitWidthProperty().bind(rootpane.widthProperty());
            backgroundImage.fitHeightProperty().bind(rootpane.heightProperty());
            backgroundImage.setPreserveRatio(false);
            backgroundImage.setEffect(new GaussianBlur(8));
            backgroundImage.setPickOnBounds(false);
        }

        if (vignetteLayer != null && rootpane != null) {
            vignetteLayer.prefWidthProperty().bind(rootpane.widthProperty());
            vignetteLayer.prefHeightProperty().bind(rootpane.heightProperty());
        }

        if (particleLayer != null && rootpane != null) {
            particleLayer.prefWidthProperty().bind(rootpane.widthProperty());
            particleLayer.prefHeightProperty().bind(rootpane.heightProperty());
        }
    }

    /**
     * Loads and sets the logo image if it has not already been set.
     *
     * @author lohuber
     */
    private void setupLogo() {
        if (logoImage != null && logoImage.getImage() == null) {
            Image logo = new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm());
            logoImage.setImage(logo);
        }
    }

    /**
     * Animates the content card entering the view with a fade and slide effect.
     *
     * @author lohuber
     */
    private void setupContentEntry() {
        if (joinContentCard == null) {
            return;
        }

        joinContentCard.setOpacity(0);
        joinContentCard.setTranslateY(28);
        new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(joinContentCard.opacityProperty(), 0),
                        new KeyValue(joinContentCard.translateYProperty(), 28)),
                new KeyFrame(Duration.millis(700),
                        new KeyValue(joinContentCard.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(joinContentCard.translateYProperty(), 0, Interpolator.EASE_OUT))
        ).play();
    }

    /**
     * Applies hover animations and click sounds to the interactive buttons.
     *
     * @author lohuber
     */
    private void setupButtons() {
        UiAnimations.setupButtonHoverAnimation(joinButton);
        UiAnimations.clickButtonSound(joinButton);
        if (backToMainMenuButton != null) {
            UiAnimations.setupButtonHoverAnimation(backToMainMenuButton);
        UiAnimations.clickButtonSound(backToMainMenuButton);
        }
        if (refreshButton != null) {
            UiAnimations.setupButtonHoverAnimation(refreshButton);
        UiAnimations.clickButtonSound(refreshButton);
        }
    }

    /**
     * Handles the JOIN NOW button click and joins the lobby by the entered ID.
     *
     * @author lohuber
     */
    @FXML
    private void onJoinClicked() {
        String lobbyId = ipField != null ? ipField.getText() : null;

        if (lobbyId == null || lobbyId.trim().isEmpty()) {
            LOG.fine("No lobby code entered.");
            return;
        }

        joinLobbyById(lobbyId);
    }


    /**
     * Navigates back to the Home view when the back button is clicked.
     *
     * @author lohuber
     */
    @FXML
    private void onBackToMainMenuClicked() {
        LobbyDiscoveryService.stopListeningForLobbies();
        try {
            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "HomeView.fxml");
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to navigate back to HomeView", e);
        }
    }

    /**
     * Refreshes the lobby list by clearing discovered hosts and entries.
     *
     * @author lohuber
     */
   @FXML
    private void onRefreshClicked() {
        discoveredLobbyHosts.clear();
        displayedLobbyIds.clear();
        clearLobbyList();

        LOG.fine("Searching for local lobbies...");
    }

    /**
     * Starts listening for local lobbies and loads each discovered lobby in a background thread.
     *
     * @author lohuber
     */
    private void startLobbyDiscovery() {
        clearLobbyList();
        LOG.fine("Searching for local lobbies...");

        LobbyDiscoveryService.startListeningForLobbies((lobbyId, hostIp, port) -> {
            if (!displayedLobbyIds.add(lobbyId)) {
                return;
            }

            new Thread(() -> loadDiscoveredLobby(lobbyId, hostIp), "blokus-load-lobby").start();
        });
    }

    /**
     * Fetches details for a discovered lobby from its host and adds it to the lobby list.
     *
     * @author lohuber
     */
    private void loadDiscoveredLobby(String lobbyId, String hostIp) {
        try {
            AuthService authService = new AuthService();
            LobbyResponse lobby = authService.getLobbyFromHost(hostIp, lobbyId);

            discoveredLobbyHosts.put(lobby.getLobbyId().toUpperCase(), hostIp);

            Platform.runLater(() -> addLobbyEntry(
                    lobby.getLobbyId(),
                    lobby.getLobbyName(),
                    getDisplayMode(lobby),
                    lobby.getHostUsername(),
                    lobby.getStatus(),
                    getPlayersText(lobby),
                    lobby.getPlayers(),
                    (lobby.getAvatarIndices() != null && !lobby.getAvatarIndices().isEmpty()) ? lobby.getAvatarIndices().get(0) : 1
            ));

            LOG.log(Level.FINE,
                    "Discovered lobby {0} on host {1}",
                    new Object[] {lobby.getLobbyId(), hostIp});
        } catch (Exception e) {
            displayedLobbyIds.remove(lobbyId);
            LOG.log(Level.WARNING, "Could not load discovered lobby", e);
        }
    }

    /**
     * Starts the falling pieces background particle animation.
     *
     * @author lohuber
     */
    private void startFallingPieces() {
        if (particleLayer != null && rootpane != null) {
            BackgroundAnimations.startFallingPieces(particleLayer, rootpane);
        }
    }

    /**
     * Adds a lobby entry to the lobby list with avatar display.
     *
     * @author lohuber
     */
    public void addLobbyEntry(String lobbyId, String lobbyName, String mode, String hostName, String status, String players, List<String> lobbyPlayers, int avatarIndex) {
        if (lobbyListVBox == null) return;

        HBox lobbyRow = new HBox();
        lobbyRow.setAlignment(Pos.CENTER_LEFT);
        lobbyRow.setPrefWidth(870.0);
        lobbyRow.setSpacing(0);
        lobbyRow.setStyle("-fx-background-color: rgba(70,130,180,0.12); -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: rgba(150,180,220,0.25); -fx-border-width: 1; -fx-cursor: hand;");

        Label nameLabel = new Label(lobbyName);
        nameLabel.setPrefWidth(140.0);
        nameLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.88); -fx-font-size: 14px; -fx-padding: 0 14;");

        Label modeLabel = new Label(mode);
        modeLabel.setPrefWidth(80.0);
        modeLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.76); -fx-font-size: 13px;");

        HBox hostBox = createHostBox(hostName, avatarIndex);
        hostBox.setPrefWidth(250.0);

        boolean isRunning = "RUNNING".equalsIgnoreCase(status);
        boolean hasBot = hasBotPlayer(lobbyPlayers);
        boolean realPlayersFull = isLobbyFull(players);
        boolean isFull = realPlayersFull && !hasBot;

        String displayStatus = isRunning ? status : (isFull ? "FULL" : "WAITING");
        Label statusLabel = new Label(displayStatus);
        statusLabel.setPrefWidth(120.0);
        statusLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.76); -fx-font-size: 13px;");

        Label playersLabel = new Label(players);
        playersLabel.setPrefWidth(80.0);
        playersLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.76); -fx-font-size: 13px;");
        HBox actionBox = new HBox();
        actionBox.setAlignment(Pos.CENTER);
        actionBox.setPrefWidth(200.0);

        if (isRunning || isFull) {
            Label fullLabel = new Label(isRunning ? "Running" : "Full");
            fullLabel.setStyle("-fx-text-fill: rgba(255, 0, 0, 0.88); -fx-font-size: 20px; -fx-font-weight: bold;");
            actionBox.getChildren().add(fullLabel);
        } else {
            Button joinButton = new Button("Join");
            joinButton.getStyleClass().add("join-row-button");
            joinButton.setOnAction(e -> {
                joinLobbyById(lobbyId);
            });
            actionBox.getChildren().add(joinButton);

        }

        lobbyRow.getChildren().addAll(nameLabel, modeLabel, hostBox, statusLabel, playersLabel, actionBox);
        lobbyListVBox.getChildren().add(lobbyRow);
    }

    /**
     * Checks whether a full lobby still contains a bot that a real player can replace.
     *
     * @author sagarip
     */
    private boolean hasBotPlayer(List<String> players) {
        if (players == null) {
            return false;
        }

        for (String player : players) {
            if (player != null && player.startsWith("Bot")) {
                return true;
            }
        }

        return false;
    }

    
    /**
     * Parses the "current/max" players string and returns true if current is greater than or equal to max.
     *
     * @author lohuber
     */
    private boolean isLobbyFull(String players) {
        if (players == null || !players.contains("/")) return false;
        try {
            String[] parts = players.split("/");
            int current = Integer.parseInt(parts[0].trim());
            int max = Integer.parseInt(parts[1].trim());
            return current >= max;
        } catch (Exception e) {
            return false;
        }
    }

    
    /**
     * Builds an HBox containing the host avatar with ring and the host name.
     *
     * @author lohuber
     */
    private HBox createHostBox(String hostName, int avatarIndex) {
        HBox hostBox = new HBox();
        hostBox.setAlignment(Pos.CENTER_LEFT);
        hostBox.setSpacing(10.0);
        hostBox.setStyle("-fx-padding: 0;");

        StackPane stackPane = new StackPane();
        stackPane.setAlignment(Pos.CENTER);
        stackPane.setPrefHeight(55.0);
        stackPane.setPrefWidth(55.0);
        stackPane.setMinWidth(55.0);
        stackPane.setMaxWidth(55.0);
        stackPane.setPickOnBounds(false);

        ImageView ringView = new ImageView();
        ringView.setFitHeight(55.0);
        ringView.setFitWidth(55.0);
        ringView.setPreserveRatio(true);
        ringView.setImage(new Image(getClass().getResource("/de/blokus/images/Ring-Avatar.png").toExternalForm()));

        ImageView avatarView = new ImageView();
        avatarView.setPickOnBounds(true);
        AvatarSelectOverlay.fitAvatarIntoRing(avatarView, 55.0);

        String avatarFilename = AvatarSelectOverlay.getAvatarFilename(avatarIndex);
        if (avatarFilename != null) {
            AvatarSelectOverlay.setAvatarImage(avatarView, avatarFilename, 55.0);
        }

        stackPane.getChildren().addAll(ringView, avatarView);

        Label hostLabel = new Label(hostName);
        hostLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.76); -fx-font-size: 13px;");
        hostLabel.setWrapText(false);
        hostLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(hostLabel, javafx.scene.layout.Priority.ALWAYS);

        hostBox.getChildren().addAll(stackPane, hostLabel);
        return hostBox;
    }

    /**
     * Clears all lobby entries.
     *
     * @author lohuber
     */
    public void clearLobbyList() {
        if (lobbyListVBox != null) {
            lobbyListVBox.getChildren().clear();
        }
    }


    /**
     * Joins the lobby with the given ID by switching to the lobby view.
     *
     * @author lohuber
     */
    private void joinLobbyById(String lobbyId) {
        if (lobbyId == null || lobbyId.isBlank()) {
            LOG.fine("No lobby code found.");
            return;
        }

        String normalizedLobbyId = lobbyId.trim().toUpperCase();
        String hostIp = discoveredLobbyHosts.get(normalizedLobbyId);
        if (hostIp != null){
            NetworkManager.setRemoteHost(hostIp);
        }

        try {
            AuthService authService = new AuthService();
            authService.joinLobby(normalizedLobbyId);
            LobbyDiscoveryService.stopListeningForLobbies();

            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "LobbyView.fxml");
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Could not join lobby", e);
        }
    }

    /**
     * Returns a display name for the lobby's game mode.
     *
     * @author lohuber
     */
    private String getDisplayMode(LobbyResponse lobby) {
        if (lobby == null || lobby.getGameMode() == null) return "Classic";
        switch (lobby.getGameMode()) {
            case DUO:
                return "Duo";
            case JUNIOR:
                return "Junior";
            case TRIGON:
                return "Trigon";
            case CLASSIC:
            default: 
                return "Classic";
        }
    }

    /**
     * Builds a "current/max" string describing the player count for the lobby.
     *
     * @author lohuber
     */
    private String getPlayersText(LobbyResponse lobby) {
        long realPlayers = lobby.getPlayers() != null
                ? lobby.getPlayers().stream().filter(p -> p != null && !p.startsWith("Bot")).count()
                : 0;
        return realPlayers + "/" + getMaxPlayersForMode(lobby);
    }

    /**
     * Returns the maximum allowed players for the lobby's game mode.
     *
     * @author lohuber
     */
    private int getMaxPlayersForMode(LobbyResponse lobby) {
        if (lobby == null || lobby.getGameMode() == null) return 4;

        switch (lobby.getGameMode()) {
            case DUO:
                return 2;
            case CLASSIC:
            case JUNIOR:
            case TRIGON:
            default:
                return 4;
        }
    }


}
