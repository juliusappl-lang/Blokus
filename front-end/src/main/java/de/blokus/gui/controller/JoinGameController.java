package de.blokus.gui.controller;
 
// @author lohuber

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.LobbyDiscoveryService;
import de.blokus.gui.service.SessionStore;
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
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class JoinGameController {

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


    // Initialize controller: bind background sizes, setup UI animations and test data
    @FXML
    private void initialize() {
        setupBackground();
        setupLogo();
        setupContentEntry();
        setupButtons();
        startFallingPieces();
        startLobbyDiscovery();
    }

    // Configure background and overlay panes, bind their sizes to the root pane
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

    // Load and set the logo image if not already set
    private void setupLogo() {
        if (logoImage != null && logoImage.getImage() == null) {
            Image logo = new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm());
            logoImage.setImage(logo);
        }
    }

    // Animate the content card entering the view with a fade/slide effect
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

    // Apply hover animations to interactive buttons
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

    // Handle the JOIN NOW button click: join lobby by ID
    @FXML
    private void onJoinClicked() {
        String lobbyId = ipField != null ? ipField.getText() : null;

        if (lobbyId == null || lobbyId.trim().isEmpty()) {
            System.out.println("No lobby code entered.");
            return;
        }

        joinLobbyById(lobbyId);
    }


    // Navigate back to the Home view when the back button is clicked
    @FXML
    private void onBackToMainMenuClicked() {
        LobbyDiscoveryService.stopListeningForLobbies();
        try {
            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "HomeView.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Refresh action for the IP input (clears the field)
   @FXML
    private void onRefreshClicked() {
        discoveredLobbyHosts.clear();
        displayedLobbyIds.clear();
        clearLobbyList();

        System.out.println("Searching for local lobbies...");
    }

    private void startLobbyDiscovery() {
        clearLobbyList();
        System.out.println("Searching for local lobbies...");

        LobbyDiscoveryService.startListeningForLobbies((lobbyId, hostIp, port) -> {
            if (!displayedLobbyIds.add(lobbyId)) {
                return;
            }

            new Thread(() -> loadDiscoveredLobby(lobbyId, hostIp), "blokus-load-lobby").start();
        });
    }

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
                    1
            ));

            System.out.println("Discovered lobby " + lobby.getLobbyId() + " on host " + hostIp);
        } catch (Exception e) {
            displayedLobbyIds.remove(lobbyId);
            System.err.println("Could not load discovered lobby: " + e.getMessage());
        }
    }

    // Start background particle animations (falling pieces)
    private void startFallingPieces() {
        if (particleLayer != null && rootpane != null) {
            BackgroundAnimations.startFallingPieces(particleLayer, rootpane);
        }
    }

    /** Adds a lobby entry to the lobby list with avatar display. */
    public void addLobbyEntry(String lobbyId, String lobbyName, String mode, String hostName, String status, String players, int avatarIndex) {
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

        Label statusLabel = new Label(status);
        statusLabel.setPrefWidth(120.0);
        statusLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.76); -fx-font-size: 13px;");

        Label playersLabel = new Label(players);
        playersLabel.setPrefWidth(80.0);
        playersLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.76); -fx-font-size: 13px;");

        boolean isFull = isLobbyFull(players);
        HBox actionBox = new HBox();
        actionBox.setAlignment(Pos.CENTER);
        actionBox.setPrefWidth(200.0);

        if (isFull) {
            Label fullLabel = new Label("Full");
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

    
    // Parse the "current/max" players string and return true if current >= max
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

    
    // Build an HBox containing the host avatar (with ring) and the host name
    private HBox createHostBox(String hostName, int avatarIndex) {
        HBox hostBox = new HBox();
        hostBox.setAlignment(Pos.CENTER_LEFT);
        hostBox.setSpacing(-15.0);
        hostBox.setStyle("-fx-padding: 0;");

        StackPane stackPane = new StackPane();
        stackPane.setAlignment(Pos.CENTER);
        stackPane.setPrefHeight(70.0);
        stackPane.setPrefWidth(70.0);
        stackPane.setPickOnBounds(false);

        ImageView ringView = new ImageView();
        ringView.setFitHeight(55.0);
        ringView.setFitWidth(55.0);
        ringView.setPreserveRatio(true);
        ringView.setStyle("-fx-image: url('de/blokus/images/Ring-Avatar.png');");

        ImageView avatarView = new ImageView();
        avatarView.setFitHeight(110.0);
        avatarView.setFitWidth(110.0);
        avatarView.setPreserveRatio(true);

        String avatarFilename = AvatarSelectOverlay.getAvatarFilename(avatarIndex);
        if (avatarFilename != null) {
            avatarView.setImage(new Image(getClass().getResourceAsStream("/de/blokus/images/" + avatarFilename)));
        }

        Circle clip = new Circle(55.0);
        clip.setCenterX(55.0);
        clip.setCenterY(58.0);
        avatarView.setClip(clip);

        stackPane.getChildren().addAll(ringView, avatarView);

        Label hostLabel = new Label(hostName);
        hostLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.76); -fx-font-size: 13px;");

        hostBox.getChildren().addAll(stackPane, hostLabel);
        return hostBox;
    }

    
    // Populate the lobby list with hardcoded entries used for UI testing
    private void populateTestLobbies() {
        addLobbyEntry("test-lobby-1","LouisGame", "Classic", "Louis", "In Lobby", "2/4", 1);
        addLobbyEntry("test-lobby-2","TeamBattle", "Duo", "Julia", "Open", "1/2", 2);
        addLobbyEntry("test-lobby-3","Trigon Fun", "Trigon", "Sam", "In Lobby", "4/4", 3);
    }

    /** Clears all lobby entries. */
    public void clearLobbyList() {
        if (lobbyListVBox != null) {
            lobbyListVBox.getChildren().clear();
        }
    }


    private void joinLobbyById(String lobbyId) {
        if (lobbyId == null || lobbyId.isBlank()) {
            System.out.println("No lobby code found.");
            return;
        }

        String normalizedLobbyId = lobbyId.trim().toUpperCase();
        String hostIp = discoveredLobbyHosts.getOrDefault(normalizedLobbyId, "localhost");

        try {
            NetworkManager.setRemoteHost(hostIp);

            AuthService authService = new AuthService();
            authService.joinLobby(normalizedLobbyId);
            LobbyDiscoveryService.stopListeningForLobbies();

            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "LobbyView.fxml");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Could not join lobby: " + e.getMessage());
        }
    }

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

    private String getPlayersText(LobbyResponse lobby) {
        int currentPlayers = lobby.getPlayers() != null ? lobby.getPlayers().size() : 0;
        return currentPlayers + "/" + getMaxPlayersForMode(lobby);
    }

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
