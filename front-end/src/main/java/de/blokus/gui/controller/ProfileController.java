// @author lohuber

package de.blokus.gui.controller;


import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

import com.fasterxml.jackson.databind.ObjectMapper;

import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.SessionStore;
import de.blokus.network.server.NetworkManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ProfileController {

    @FXML private StackPane rootPane;
    @FXML private ImageView backgroundImage;
    @FXML private Pane vignetteLayer;
    @FXML private ImageView logoImage;
    @FXML private Pane particleLayer;
    @FXML private VBox contentCard;

    @FXML private ImageView avatarImage;
    @FXML private Button changeAvatarButton;
    @FXML private Button deleteAccountButton;
    @FXML private Button backToMenuButton;

    @FXML private Label accountTitleLabel;
    @FXML private TextField usernameField;
    @FXML private TextField currentPasswordField;
    @FXML private TextField newPasswordField;
    @FXML private TextField confirmPasswordField;
    @FXML private Button saveChangesButton;
    @FXML private Button cancelButton;

    @FXML private ImageView themeClassicImage;
    @FXML private Label themeClassicLabel;
    @FXML private ImageView themeMagicImage;
    @FXML private Label themeMagicLabel;
    @FXML private ImageView themeNeonImage;
    @FXML private Label themeNeonLabel;

	@FXML private StackPane themeClassicCard;
	@FXML private StackPane themeMagicCard;
	@FXML private StackPane themeNeonCard;

	@FXML private Label themeClassicCheckmark;
	@FXML private Label themeMagicCheckmark;
	@FXML private Label themeNeonCheckmark;
    
 

	 // Initialize profile view: bind background sizes, setup animations and load saved avatar
	 @FXML
 	private void initialize() {
		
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

		
  
		if(logoImage.getImage() == null) {
			logoImage.setImage(new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
		}

		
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

		// Button hover behaviours
		 UiAnimations.setupButtonHoverAnimation(changeAvatarButton);
		 changeAvatarButton.setOnAction(e -> onChangeAvatarClicked());
		 UiAnimations.setupButtonHoverAnimation(deleteAccountButton);
		 UiAnimations.setupButtonHoverAnimation(backToMenuButton);
         UiAnimations.setupButtonHoverAnimation(cancelButton);
         UiAnimations.setupButtonHoverAnimation(saveChangesButton);

	if (particleLayer != null && rootPane != null) {
    BackgroundAnimations.startFallingPieces(particleLayer, rootPane);
}

		selectThemeCard("classic");

		
		int savedAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
		updateAvatarImage(savedAvatarIndex);
    }

	// Set selected theme to 'classic' when user clicks the Classic theme card
	@FXML
	private void onThemeClassicClicked() {
		selectThemeCard("classic");
	}

	// Set selected theme to 'magic' when user clicks the Magic theme card
	@FXML
	private void onThemeMagicClicked() {
		selectThemeCard("magic");
	}

	// Set selected theme to 'neon' when user clicks the Neon theme card
	@FXML
	private void onThemeNeonClicked() {
		selectThemeCard("neon");
	}

	// Update theme card visuals and checkmarks based on the provided theme key
	private void selectThemeCard(String themeKey) {
		if (themeClassicCard == null || themeMagicCard == null || themeNeonCard == null) {
			return;
		}

		themeClassicCard.getStyleClass().remove("theme-card-selected");
		themeMagicCard.getStyleClass().remove("theme-card-selected");
		themeNeonCard.getStyleClass().remove("theme-card-selected");

		themeClassicCheckmark.setVisible(false);
		themeClassicCheckmark.setManaged(false);
		themeMagicCheckmark.setVisible(false);
		themeMagicCheckmark.setManaged(false);
		themeNeonCheckmark.setVisible(false);
		themeNeonCheckmark.setManaged(false);

		switch (themeKey) {
			case "magic" -> {
				themeMagicCard.getStyleClass().add("theme-card-selected");
				themeMagicCheckmark.setVisible(true);
				themeMagicCheckmark.setManaged(true);
			}
			case "neon" -> {
				themeNeonCard.getStyleClass().add("theme-card-selected");
				themeNeonCheckmark.setVisible(true);
				themeNeonCheckmark.setManaged(true);
			}
			default -> {
				themeClassicCard.getStyleClass().add("theme-card-selected");
				themeClassicCheckmark.setVisible(true);
				themeClassicCheckmark.setManaged(true);
			}
		}
	}
	
	
	 // Handle change avatar button click.
	
	private void onChangeAvatarClicked() {
		AvatarSelectOverlay.getInstance().show(
				rootPane,
				AvatarSelectOverlay.getCurrentSelectedAvatarIndex(),
				avatarIndex -> updateAvatarImage(avatarIndex)
		);
	}

	
	 // Update avatar image display and save to database.
	 
	private void updateAvatarImage(int avatarIndex) {
		try {
			String avatarFile = AvatarSelectOverlay.getAvatarFilename(avatarIndex);
			Image image = new Image(getClass().getResource("/de/blokus/images/" + avatarFile).toExternalForm());
			avatarImage.setImage(image);
			AvatarSelectOverlay.setCurrentSelectedAvatarIndex(avatarIndex);
        
			// Save to database
			saveAvatarToDatabase(avatarIndex);
		} catch (Exception e) {
			System.err.println("Error loading avatar with index: " + avatarIndex);
		}
	}

	// Save avatar index to database (synchronous)
	private void saveAvatarToDatabase(int avatarIndex) {
		Integer userId = SessionStore.getCurrentUserId();
		if (userId == null) {
			System.err.println("User ID not available");
			return;
		}

		try {
			HttpClient client = HttpClient.newHttpClient();
			String url = NetworkManager.getBaseUrl() + "/users/update-avatar/" + userId;

			de.blokus.shared.User userUpdate = new de.blokus.shared.User();
			userUpdate.setAvatarIndex(avatarIndex);

			ObjectMapper mapper = new ObjectMapper();
			String json = mapper.writeValueAsString(userUpdate);

			String username = SessionStore.getCurrentUsername();
			String password = SessionStore.getCurrentPassword();
			String auth = username + ":" + password;
			String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
			String authHeader = "Basic " + encodedAuth;

			HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.header("Content-Type", "application/json")
				.header("Authorization", authHeader)
				.POST(HttpRequest.BodyPublishers.ofString(json))
				.build();

			HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
			if (resp.statusCode() == 200) {
				System.out.println("✓ Avatar saved to database: avatarIndex=" + avatarIndex);
			} else {
				System.err.println("Failed to save avatar: " + resp.statusCode());
			}
		} catch (Exception e) {
			System.err.println("Error saving avatar to database: " + e.getMessage());
			e.printStackTrace();
		}
	}

	// Navigate back to the Home view when the Back button is clicked
	@FXML
	private void onBackToMenuClicked() {
		try {
			// Ensure the latest avatar change is saved to the database before navigating back
			int currentAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
			saveAvatarToDatabase(currentAvatarIndex);
			
			Stage stage = SceneManager.getStage(rootPane);
			SceneManager.switchTo(stage, "HomeView.fxml");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
