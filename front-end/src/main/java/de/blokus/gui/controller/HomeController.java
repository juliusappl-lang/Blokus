package de.blokus.gui.controller;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.blokus.UiAnimations;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.SceneManager;
import de.blokus.gui.service.AuthService;
import de.blokus.gui.service.SessionStore;
import de.blokus.network.server.NetworkManager;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class HomeController {

	private static final Logger LOG = Logger.getLogger(HomeController.class.getName());

	private static final double BASE_WIDTH = 1024.0;
	private static final double BASE_HEIGHT = 768.0;

	@FXML private StackPane rootPane;
	@FXML private StackPane uiScalePane;
	@FXML private ImageView backgroundImage;
	@FXML private Pane vignetteLayer;
	@FXML private Pane particleLayer;
	@FXML private VBox contentCard;
	@FXML private ImageView homeLogo;
	@FXML private Button settingsButton;
	@FXML private Button createGameButton;
	@FXML private Button joinGameButton;
	@FXML private Button logoutButton;
	@FXML private Button profileButton;
	@FXML private ImageView profileAvatarImage;
	@FXML private VBox floatingProfileBox;
	@FXML private VBox highscoreVBox;
	@FXML private ImageView profileAvatarRing;
	

	/**
	 * Initializes the home view, sets up bindings, animations and loads user preferences.
	 *
	 * @author lohuber
	 */
	@FXML
	private void initialize() {
		if (backgroundImage != null && rootPane != null) {
			backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
			backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
			backgroundImage.setPreserveRatio(false);
			backgroundImage.setEffect(new GaussianBlur(8));
			backgroundImage.setPickOnBounds(false);
		}

		if (rootPane != null && uiScalePane != null) {
			Runnable updateScale = () -> {
				double width = rootPane.getWidth();
				double height = rootPane.getHeight();
				if (width <= 0 || height <= 0) {
					return;
				}
				double scale = Math.min(width / BASE_WIDTH, height / BASE_HEIGHT);
				uiScalePane.setScaleX(scale);
				uiScalePane.setScaleY(scale);
			};
			rootPane.widthProperty().addListener((obs, oldVal, newVal) -> updateScale.run());
			rootPane.heightProperty().addListener((obs, oldVal, newVal) -> updateScale.run());
			updateScale.run();
		}

		if (vignetteLayer != null && rootPane != null) {
			vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
			vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());
		}

		if (homeLogo.getImage() == null) {
			homeLogo.setImage(new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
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

		UiAnimations.setupButtonHoverAnimation(settingsButton);
		UiAnimations.clickButtonSound(settingsButton);
		UiAnimations.setupButtonHoverAnimation(createGameButton);
		UiAnimations.fancyButtonSound(createGameButton);
		UiAnimations.setupButtonHoverAnimation(joinGameButton);
		UiAnimations.clickButtonSound(joinGameButton);

		UiAnimations.animateFromBottom(createGameButton);
		UiAnimations.animateFromBottom(joinGameButton);
		UiAnimations.clickButtonSound(joinGameButton);
		UiAnimations.animateFromBottom(settingsButton);
		UiAnimations.clickButtonSound(settingsButton);
		UiAnimations.animateFromBottom(logoutButton);
		UiAnimations.clickButtonSound(logoutButton);
		UiAnimations.animateFromBottom(profileButton);
		UiAnimations.clickButtonSound(profileButton);
		UiAnimations.animateFromBottom(floatingProfileBox);
		UiAnimations.animateFromBottom(highscoreVBox);
		UiAnimations.animateFromBottom(homeLogo);
		UiAnimations.animateFromBottom(contentCard);
		UiAnimations.animateFromBottom(profileAvatarImage);
		UiAnimations.animateFromBottom(profileAvatarRing);
		UiAnimations.animateFromBottom(uiScalePane);

		animateLogo();

		if (logoutButton != null) {
			UiAnimations.setupButtonHoverAnimation(logoutButton);
        UiAnimations.clickButtonSound(logoutButton);
		}

		if (profileButton != null) {
			UiAnimations.setupButtonHoverAnimation(profileButton);
        UiAnimations.clickButtonSound(profileButton);
		}

		if (floatingProfileBox != null) {
			StackPane.setAlignment(floatingProfileBox, Pos.BOTTOM_LEFT);
			StackPane.setMargin(floatingProfileBox, new Insets(22, 0, 22, 22));
			floatingProfileBox.setPickOnBounds(false);
		}

		if (SessionStore.isLoggedIn()) {
			int currentAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
			updateProfileAvatarImage(currentAvatarIndex);

			new Thread(() -> {
				try {
					Integer userId = SessionStore.getCurrentUserId();
					if (userId == null) return;
					String authHeader = "Basic " + java.util.Base64.getEncoder()
					.encodeToString((SessionStore.getCurrentUsername() + ":"
                           + SessionStore.getCurrentPassword()).getBytes());

					HttpClient client = HttpClient.newHttpClient();
					String url = NetworkManager.getBaseUrl() + "/users/preferences/" + userId;

					HttpRequest req = HttpRequest.newBuilder()
						.uri(URI.create(url))
						.header("Authorization", authHeader)
						.GET()
						.build();

					HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
					if (resp.statusCode() == 200) {
						ObjectMapper mapper = new ObjectMapper();
						try {
							de.blokus.shared.User user = mapper.readValue(resp.body(), de.blokus.shared.User.class);
							int avatarIndex = user.getAvatarIndex();
							int themeIndex = user.getThemeIndex();

							javafx.application.Platform.runLater(() -> {
								AvatarSelectOverlay.setCurrentSelectedAvatarIndex(avatarIndex);
								updateProfileAvatarImage(avatarIndex);
								SessionStore.setCurrentThemeIndex(themeIndex);
								String themeName = indexToThemeName(themeIndex);
								de.blokus.gui.ThemeManager.apply(themeName);
								LOG.log(Level.FINE,
										"Loaded from database: avatarIndex={0}, themeIndex={1}",
										new Object[] {avatarIndex, themeIndex});
							});
						} catch (Exception e) {
							LOG.log(Level.WARNING, "Failed to parse preferences JSON", e);
						}
					}
					 HttpRequest lbReq = HttpRequest.newBuilder()
            .uri(URI.create(NetworkManager.getBaseUrl() + "/users/leaderboard"))
            .header("Authorization", authHeader)
            .GET()
            .build();

        HttpResponse<String> lbResp = client.send(lbReq, HttpResponse.BodyHandlers.ofString());
        if (lbResp.statusCode() == 200) {
            ObjectMapper mapper = new ObjectMapper();
            List<de.blokus.shared.User> leaderboard = mapper.readValue(
                lbResp.body(),
                mapper.getTypeFactory().constructCollectionType(List.class, de.blokus.shared.User.class)
            );

            List<Object[]> playerData = new ArrayList<>();
            for (de.blokus.shared.User u : leaderboard) {
                playerData.add(new Object[]{
                    u.getUsername(),
                    u.getAllTimeWins(),
                    u.getAvatarIndex()
                });
            }

            de.blokus.shared.User selfUser = null;
            try {
                ObjectMapper selfMapper = new ObjectMapper();
                selfUser = selfMapper.readValue(resp.body(), de.blokus.shared.User.class);
            } catch (Exception ignore) {
                // Self-user fetch is optional; UI continues without the prefetched user object.
            }
            final de.blokus.shared.User selfFinal = selfUser;
            javafx.application.Platform.runLater(() -> {
                updateHighscoreList(playerData);
                String currentUsername = SessionStore.getCurrentUsername();
                if (selfFinal != null) {
                    addPersonalStatsHeader(
                            selfFinal.getUsername() != null ? selfFinal.getUsername() : currentUsername,
                            selfFinal.getAllTimeWins(),
                            selfFinal.getAvatarIndex());
                } else {
                    for (de.blokus.shared.User u : leaderboard) {
                        if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(currentUsername)) {
                            addPersonalStatsHeader(u.getUsername(), u.getAllTimeWins(), u.getAvatarIndex());
                            break;
                        }
                    }
                }
            });
        } else {
            LOG.log(Level.WARNING, "Leaderboard fetch failed with status {0}", lbResp.statusCode());
        }

		} catch (Exception e) {
			LOG.log(Level.WARNING, "Error fetching user preferences", e);
		}
			}).start();
		} else {
			int savedAvatarIndex = AvatarSelectOverlay.getCurrentSelectedAvatarIndex();
			updateProfileAvatarImage(savedAvatarIndex);
		}
	

		if (particleLayer != null) BackgroundAnimations.startFallingPieces(particleLayer, rootPane);

	}
	
	/**
	 * Maps a theme index to its corresponding theme name.
	 *
	 * @author lohuber
	 */
	private static String indexToThemeName(int index){
		return switch(index){
			case 2 -> "retro";
			case 3 -> "future";
			default -> "classic";
		};
	}

	/**
	 * Opens the settings overlay.
	 *
	 * @author lohuber
	 */
	@FXML
	private void onSettingsClicked() {
		de.blokus.gui.SettingsOverlay.getInstance().show(rootPane);
	}

	/**
	 * Navigates to the lobby view to create a new game.
	 *
	 * @author lohuber
	 */
	@FXML
	private void onCreateGameClicked() {
		try {
			SessionStore.clearGameContext();
			Stage stage = (Stage) rootPane.getScene().getWindow();
			SceneManager.switchTo(stage, "LobbyView.fxml");
		} catch (Exception ex) {
			LOG.log(Level.WARNING, "Failed to navigate to LobbyView", ex);
		}
	}

	/**
	 * Navigates to the join game view.
	 *
	 * @author lohuber
	 */
	@FXML
	private void onJoinGameClicked() {
		Stage stage = (Stage) rootPane.getScene().getWindow();
		try {
			de.blokus.gui.SceneManager.switchTo(stage, "JoinGameView.fxml");
		} catch (java.io.IOException e) {
			LOG.log(Level.WARNING, "Failed to navigate to JoinGameView", e);
		}
	}

	/**
	 * Handles the logout button click, clears the session and returns to the welcome view.
	 *
	 * @author lohuber
	 */
	@FXML
	private void onLogoutClicked() {
		try {
			AuthService authService = new AuthService();
			authService.logout();
			SessionStore.clear();
			Stage stage = SceneManager.getStage(profileButton);
			SceneManager.switchTo(stage, "WelcomeView.fxml");
		} catch (IOException | InterruptedException e) {
			if (e instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			LOG.log(Level.WARNING, "Logout failed", e);
		}
	}


	/**
	 * Navigates to the profile view.
	 *
	 * @author lohuber
	 */
	@FXML
	private void onProfileClicked() {
		try {
			Stage stage = SceneManager.getStage(profileButton);
			SceneManager.switchTo(stage, "ProfileView.fxml");
		} catch (IOException e) {
			LOG.log(Level.WARNING, "Failed to navigate to ProfileView", e);
		}
	}

	/**
	 * Update profile avatar image display.
	 *
	 * @author lohuber
	 */
	private void updateProfileAvatarImage(int avatarIndex) {
		try {
			if (profileAvatarImage != null) {
				String avatarFile = AvatarSelectOverlay.getAvatarFilename(avatarIndex);
				AvatarSelectOverlay.setAvatarImage(profileAvatarImage, avatarFile, 133.0);
			}
		} catch (Exception e) {
			LOG.log(Level.WARNING, "Error loading avatar with index: " + avatarIndex, e);
		}
	}

	/**
	 * Starts the falling background pieces animation.
	 *
	 * @author lohuber
	 */
	public void startFallingPieces() {
		Timeline spawner = new Timeline(
				new KeyFrame(Duration.millis(1400), e -> BackgroundAnimations.spawnFallingPiece(particleLayer, rootPane))
		);
		spawner.setCycleCount(Animation.INDEFINITE);
		spawner.play();
		for (int i = 0; i < 3; i++) BackgroundAnimations.spawnFallingPiece(particleLayer, rootPane);
	}

	/**
	 * Creates a single highscore row for a player and adds it to the highscore list.
	 *
	 * @author lohuber
	 */
	public void addHighscorePlayer(int place, String name, int wins, int avatarIndex) {
		HBox hbox = new HBox();
		hbox.setAlignment(Pos.CENTER_LEFT);
		hbox.setPrefHeight(30.0);
		hbox.setPrefWidth(610.0);
		hbox.setSpacing(0);
		hbox.getStyleClass().add("highscore-item");

		StackPane rankSlot = new StackPane();
		rankSlot.setAlignment(Pos.CENTER);
		rankSlot.setPrefSize(96.0, 62.0);
		rankSlot.setMinSize(96.0, 62.0);
		rankSlot.setMaxSize(96.0, 62.0);

		if (place <= 3) {
			ImageView placeImageView = new ImageView();
			placeImageView.setFitHeight(62.0);
			placeImageView.setFitWidth(96.0);
			placeImageView.setPickOnBounds(true);
			placeImageView.setPreserveRatio(true);

			String placeImagePath = switch (place) {
				case 1 -> "/de/blokus/images/FirstPlace-logo.png";
				case 2 -> "/de/blokus/images/SecondPlace-logo.png";
				case 3 -> "/de/blokus/images/ThirdPlace-logo.png";
				default -> "";
			};

			try {
				placeImageView.setImage(new Image(getClass().getResource(placeImagePath).toExternalForm()));
			} catch (Exception e) {
				LOG.log(Level.WARNING, "Error loading place image: " + placeImagePath, e);
			}

			rankSlot.getChildren().add(placeImageView);
		} else {
			Label placeLabel = new Label(String.valueOf(place));
			placeLabel.getStyleClass().add("highscore-rank");
			placeLabel.setAlignment(Pos.CENTER);
			placeLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
			placeLabel.setWrapText(false);
			rankSlot.getChildren().add(placeLabel);
		}

		hbox.getChildren().add(rankSlot);

		StackPane avatarStackPane = new StackPane();
		avatarStackPane.setPrefHeight(62.0);
		avatarStackPane.setPrefWidth(52.0);
		avatarStackPane.setAlignment(Pos.CENTER);
		avatarStackPane.setPickOnBounds(false);

		ImageView avatarImageView = new ImageView();
		avatarImageView.setPickOnBounds(true);
		AvatarSelectOverlay.fitAvatarIntoRing(avatarImageView, 55.0);

		try {
			String avatarFilename = AvatarSelectOverlay.getAvatarFilename(avatarIndex);
			if (!AvatarSelectOverlay.setAvatarImage(avatarImageView, avatarFilename, 55.0)) {
				LOG.log(Level.WARNING, "Avatar image not found for index: {0}", avatarIndex);
			}
		} catch (Exception e) {
			LOG.log(Level.WARNING, "Error loading avatar image for index: " + avatarIndex, e);
		}

		ImageView ringImageView = new ImageView();
		ringImageView.setFitHeight(55.0);
		ringImageView.setFitWidth(52.0);
		ringImageView.setPickOnBounds(true);
		ringImageView.setPreserveRatio(true);

		try {
			ringImageView.setImage(new Image(getClass().getResource("/de/blokus/images/Ring-Avatar.png").toExternalForm()));
		} catch (Exception e) {
			LOG.log(Level.WARNING, "Error loading ring image", e);
		}

		avatarStackPane.getChildren().addAll(avatarImageView, ringImageView);

		Label nameLabel = new Label(name);
		nameLabel.getStyleClass().add("highscore-name");
		HBox.setMargin(nameLabel, new Insets(0, 0, 0, 28.0));

		Label winsLabel = new Label(wins + " WINS");
		winsLabel.getStyleClass().add("highscore-score");

		hbox.getChildren().addAll(avatarStackPane, nameLabel, winsLabel);

		highscoreVBox.getChildren().add(hbox);
	}

	/**
	 * Populates the highscore list with players sorted by points.
	 *
	 * @author lohuber
	 */
	public void updateHighscoreList(List<?> playerDataList) {
		highscoreVBox.getChildren().clear();

		if (playerDataList == null || playerDataList.isEmpty()) {
			return;
		}

		List<Object[]> playerDataArrays = new ArrayList<>();

		for (Object item : playerDataList) {
			Object[] data = null;

			if (item instanceof Object[]) {
				data = (Object[]) item;
			} else {
				try {
					String name = (String) item.getClass().getMethod("getName").invoke(item);
					Integer score = (Integer) item.getClass().getMethod("getScore").invoke(item);
					int avatarIndex = 1;
					data = new Object[]{name, score, avatarIndex};
				} catch (Exception e) {
					LOG.log(Level.WARNING, "Error processing player object", e);
					continue;
				}
			}

			if (data != null && data.length >= 2) {
				playerDataArrays.add(data);
			}
		}

		playerDataArrays.sort((a, b) -> {
			Integer pointsA = ((Number) a[1]).intValue();
			Integer pointsB = ((Number) b[1]).intValue();
			return Integer.compare(pointsB, pointsA);
		});

		for (int i = 0; i < playerDataArrays.size(); i++) {
			Object[] data = playerDataArrays.get(i);
			String name = (String) data[0];
			int points = ((Number) data[1]).intValue();
			int avatarIndex = data.length > 2 ? ((Number) data[2]).intValue() : 1;

			addHighscorePlayer(i + 1, name, points, avatarIndex);
		}
	}
	/**
	 * Animates the home logo with a breathing scale, floating motion and a pulsing glow.
	 *
	 * @author lohuber
	 */
	private void animateLogo() {

		if (homeLogo.getImage() == null) {
			homeLogo.setImage(new javafx.scene.image.Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
		}

		DropShadow logoGlow = new DropShadow();
		logoGlow.setColor(Color.web("#ffffff", 0.40));
		logoGlow.setRadius(24);
		logoGlow.setSpread(0.12);
		homeLogo.setEffect(logoGlow);

		ScaleTransition breathe = new ScaleTransition(Duration.millis(4000), homeLogo);
		breathe.setFromX(1.0);
		breathe.setFromY(1.0);
		breathe.setToX(1.03);
		breathe.setToY(1.03);
		breathe.setAutoReverse(true);
		breathe.setCycleCount(Animation.INDEFINITE);
		breathe.setInterpolator(Interpolator.EASE_BOTH);
		breathe.play();

		TranslateTransition floatUp = new TranslateTransition(Duration.millis(3500), homeLogo);
		floatUp.setFromY(0);
		floatUp.setToY(-8);
		floatUp.setAutoReverse(true);
		floatUp.setCycleCount(Animation.INDEFINITE);
		floatUp.setInterpolator(Interpolator.EASE_BOTH);
		floatUp.play();

		Timeline glowPulse = new Timeline(
				new KeyFrame(Duration.ZERO, new KeyValue(logoGlow.radiusProperty(), 20)),
				new KeyFrame(Duration.millis(2000), new KeyValue(logoGlow.radiusProperty(), 34, Interpolator.EASE_BOTH)),
				new KeyFrame(Duration.millis(4000), new KeyValue(logoGlow.radiusProperty(), 20, Interpolator.EASE_BOTH))
		);
		glowPulse.setCycleCount(Animation.INDEFINITE);
		glowPulse.play();
	}

	//@author sdyulger
	private void addPersonalStatsHeader(String username, int wins, int avatarIndex) {
		Label yourStatsLabel = new Label("YOUR STATS");
		yourStatsLabel.getStyleClass().add("highscore-name");
		yourStatsLabel.setMaxWidth(Double.MAX_VALUE);
		yourStatsLabel.setAlignment(Pos.CENTER);

		HBox hbox = new HBox();
		hbox.setAlignment(Pos.CENTER_LEFT);
		hbox.setPrefHeight(30.0);
		hbox.setPrefWidth(610.0);
		hbox.setSpacing(0);
		hbox.getStyleClass().addAll("highscore-item", "endgame-row-you");


		StackPane avatarStackPane = new StackPane();
		avatarStackPane.setPrefHeight(62.0);
		avatarStackPane.setPrefWidth(96.0);
		avatarStackPane.setAlignment(Pos.CENTER);
		avatarStackPane.setPickOnBounds(false);

		ImageView avatarImageView = new ImageView();
		avatarImageView.setPickOnBounds(true);
		AvatarSelectOverlay.fitAvatarIntoRing(avatarImageView, 55.0);
		try {
			String avatarFilename = AvatarSelectOverlay.getAvatarFilename(avatarIndex);
			if (!AvatarSelectOverlay.setAvatarImage(avatarImageView, avatarFilename, 55.0)) {
				LOG.log(Level.WARNING, "Personal avatar image not found for index: {0}", avatarIndex);
			}
		} catch (Exception e) {
			LOG.log(Level.WARNING, "Error loading personal avatar for index: " + avatarIndex, e);
		}

		ImageView ringImageView = new ImageView();
		ringImageView.setFitHeight(55.0);
		ringImageView.setFitWidth(52.0);
		ringImageView.setPickOnBounds(true);
		ringImageView.setPreserveRatio(true);
		try {
			ringImageView.setImage(new Image(
				getClass().getResource("/de/blokus/images/Ring-Avatar.png").toExternalForm()));
		} catch (Exception e) {
			LOG.log(Level.WARNING, "Error loading ring image", e);
		}

		avatarStackPane.getChildren().addAll(avatarImageView, ringImageView);

		Label nameLabel = new Label(username);
		nameLabel.getStyleClass().add("highscore-name");
		HBox.setMargin(nameLabel, new Insets(0, 0, 0, 28.0));

		Label winsLabel = new Label(wins + " WINS");
		winsLabel.getStyleClass().add("highscore-score");

		hbox.getChildren().addAll(avatarStackPane, nameLabel, winsLabel);

		// Divider
		Label divider = new Label("─────────────── TOP PLAYERS ───────────────");
		divider.getStyleClass().add("highscore-name");
		divider.setMaxWidth(Double.MAX_VALUE);
		divider.setAlignment(Pos.CENTER);
		divider.setStyle("-fx-font-size: 10px; -fx-opacity: 0.5;");

		highscoreVBox.getChildren().add(0, divider);
		highscoreVBox.getChildren().add(0, hbox);
		highscoreVBox.getChildren().add(0, yourStatsLabel);
	}

}
