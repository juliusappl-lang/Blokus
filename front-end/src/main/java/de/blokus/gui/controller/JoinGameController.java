package de.blokus.gui.controller;
 
// @author lohuber

import java.io.IOException;
import java.util.List;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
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

    // Initialize controller: bind background sizes, setup UI animations and test data
    @FXML
    private void initialize() {
        setupBackground();
        setupLogo();
        setupContentEntry();
        setupButtons();
        startFallingPieces();
        populateTestLobbies();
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
        if (backToMainMenuButton != null) {
            UiAnimations.setupButtonHoverAnimation(backToMainMenuButton);
        }
        if (refreshButton != null) {
            UiAnimations.setupButtonHoverAnimation(refreshButton);
        }
    }

    // Handle the JOIN NOW button click: join lobby by ID
    @FXML
    private void onJoinClicked() {
        String lobbyId = ipField != null ? ipField.getText() : null;
        if (lobbyId == null || lobbyId.trim().isEmpty()) {
            System.out.println("No Lobby ID entered.");
            return;
        }

        try {
            AuthService authService = new AuthService();
            authService.joinLobby(lobbyId.trim());

            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "LobbyView.fxml");
        } catch (Exception e) {
            System.err.println("Failed to join lobby: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Navigate back to the Home view when the back button is clicked
    @FXML
    private void onBackToMainMenuClicked() {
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
        String ip = ipField.getText();

        if (ip == null || ip.trim().isEmpty()) {
            System.out.println("Please enter an IP to refresh.");
        return;
        }

        de.blokus.network.server.NetworkManager.setRemoteHost(ip.trim());

        clearLobbyList(); 
        try {
            AuthService authService = new AuthService(); 
            
            List<String[]> lobbies = authService.getLobbyList(); 

            for (String[] lobby : lobbies) {
                addLobbyEntry(
                    lobby[0], // Lobby ID
                    lobby[1], // Lobby Name
                    lobby[2], // Mode
                    lobby[3], // Host Name
                    lobby[4], // Status
                    lobby[5], // Players
                    Integer.parseInt(lobby[6])  // Avatar Index
                );
            }
            System.out.println("Refresh successful!");

        } catch (Exception e) {
            System.err.println("Failed to fetch lobbies: " + e.getMessage());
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
            System.out.println("No lobby id found.");
            return;
        }

        try {
            AuthService authService = new AuthService();
            authService.joinLobby(lobbyId);

            Stage stage = SceneManager.getStage(rootpane);
            SceneManager.switchTo(stage, "LobbyView.fxml");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Could not join lobby: " + e.getMessage());
        }
    }
}
