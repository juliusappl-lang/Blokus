// @author lohuber

package de.blokus.gui.controller;

import java.util.Random;

import javafx.animation.Animation;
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
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class HomeController {

	@FXML private StackPane rootPane;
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
	@FXML private VBox floatingProfileBox;
	
	private final Random random = new Random();

	private static final Color BLUE   = Color.web("#339dff");
	private static final Color YELLOW = Color.web("#f0d000");
	private static final Color RED    = Color.web("#e8304a");
	private static final Color GREEN  = Color.web("#2ae88a");
	private static final Color[] COLORS = { BLUE, YELLOW, RED, GREEN };

	private static final int[][][] PIECE_SHAPES = {
			{{0,0},{1,0},{2,0},{3,0}},
			{{0,0},{1,0},{0,1},{1,1}},
			{{0,0},{1,0},{2,0},{2,1}},
			{{0,0},{1,0},{2,0},{1,1}},
			{{0,0},{1,0},{1,1},{2,1}},
			{{0,0},{1,0},{2,0},{0,1},{0,2}},
	};

	@FXML
	private void initialize() {
		// Responsive background
		if (backgroundImage != null && rootPane != null) {
			backgroundImage.fitWidthProperty().bind(rootPane.widthProperty());
			backgroundImage.fitHeightProperty().bind(rootPane.heightProperty());
			backgroundImage.setPreserveRatio(false);
			backgroundImage.setEffect(new GaussianBlur(8));
			// ensure the background image does not block clicks in transparent areas
			backgroundImage.setPickOnBounds(false);
		}

	
		if (vignetteLayer != null && rootPane != null) {
			vignetteLayer.prefWidthProperty().bind(rootPane.widthProperty());
			vignetteLayer.prefHeightProperty().bind(rootPane.heightProperty());
		}

		// Ensure logo is set
		if (homeLogo.getImage() == null) {
			homeLogo.setImage(new Image(getClass().getResource("/de/blokus/images/Logo.png").toExternalForm()));
		}

		// Entrance animation for card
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
		setupButtonHover(createGameButton, createGameButton.getStyle(),
				"-fx-background-color: linear-gradient(to bottom, #fdf0c8 0%, #efcc79 46%, #d9a94e 100%); -fx-text-fill: #1a2b3d; -fx-font-weight: bold; -fx-background-radius: 24; -fx-border-radius: 24; -fx-cursor: hand;");
		setupButtonHover(joinGameButton, joinGameButton.getStyle(),
				"-fx-background-color: linear-gradient(to bottom, rgba(245,252,255,0.28) 0%, rgba(194,218,239,0.22) 100%); -fx-text-fill: rgba(232,242,252,0.98); -fx-font-weight: bold; -fx-background-radius: 24; -fx-border-radius: 24; -fx-cursor: hand;");
		setupButtonHover(logoutButton, logoutButton.getStyle(),
				"-fx-background-color: #ff1e1e; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-background-radius: 24; -fx-border-radius: 24; -fx-cursor: hand;");

		// Settings gear fade-in + hover
		if (settingsButton != null) {
			settingsButton.setOpacity(0);
			FadeTransition gearFade = new FadeTransition(Duration.millis(900), settingsButton);
			gearFade.setToValue(1);
			gearFade.setDelay(Duration.millis(600));
			gearFade.play();
			setupGearHover();
		}

        if (profileButton != null) {
    String profileNormal = profileButton.getStyle();
	if (profileNormal == null || profileNormal.isBlank()) {
		profileNormal = "-fx-background-color: transparent; -fx-text-fill: #ffffffcc; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 6 12; -fx-background-radius: 8; -fx-border-radius: 8;";
	}
	String profileHover = "-fx-background-color: rgba(255,255,255,0.09); -fx-text-fill: #ffffff; -fx-font-size: 12px; -fx-cursor: hand; -fx-padding: 6 12; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: rgba(255,255,255,0.14); -fx-border-width: 1;";
    setupButtonHover(profileButton, profileNormal, profileHover);
   }
		// Ensure floating profile box is anchored bottom-left
		if (floatingProfileBox != null) {
			StackPane.setAlignment(floatingProfileBox, Pos.BOTTOM_LEFT);
			StackPane.setMargin(floatingProfileBox, new Insets(22, 0, 22, 22));
			// avoid the box intercepting clicks in transparent areas
			floatingProfileBox.setPickOnBounds(false);
		}
		// Ambient particles
		if (particleLayer != null) startFallingPieces();
	}

	@FXML
	private void onSettingsClicked(ActionEvent event) {
		de.blokus.gui.SettingsOverlay.getInstance().show(rootPane);
	}

	@FXML
         
	private void onCreateGameClicked(ActionEvent event) {
		// placeholder
		System.out.println("Create Game clicked");
	}

	@FXML
	private void onJoinGameClicked(ActionEvent event) {
		// placeholder
		System.out.println("Join Game clicked");
	}

	@FXML
	private void onLogoutClicked(ActionEvent event) {
		System.out.println("Logout clicked");
	}

	private void setupButtonHover(Button btn, String normalStyle, String hoverStyle) {
		ScaleTransition scaleUp = new ScaleTransition(Duration.millis(160), btn);
		scaleUp.setToX(1.03);
		scaleUp.setToY(1.03);
		scaleUp.setInterpolator(Interpolator.EASE_OUT);

		ScaleTransition scaleDown = new ScaleTransition(Duration.millis(160), btn);
		scaleDown.setToX(1.0);
		scaleDown.setToY(1.0);
		scaleDown.setInterpolator(Interpolator.EASE_OUT);

		// Only animate scale on hover — avoid applying inline styles which override CSS classes.
		btn.setOnMouseEntered(e -> scaleUp.playFromStart());
		btn.setOnMouseExited(e -> scaleDown.playFromStart());
	}

	private void setupGearHover() {
		RotateTransition spin = new RotateTransition(Duration.millis(560), settingsButton);
		spin.setByAngle(90);
		spin.setInterpolator(Interpolator.EASE_BOTH);

		String saved = settingsButton.getStyle();
		settingsButton.setOnMouseEntered(e -> {
			settingsButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #ffffffcc; -fx-font-size: 32px; -fx-cursor: hand; -fx-padding: 8;");
			spin.playFromStart();
		});
		settingsButton.setOnMouseExited(e -> settingsButton.setStyle(saved));
	}

	private void startFallingPieces() {
		Timeline spawner = new Timeline(
				new KeyFrame(Duration.millis(1400), e -> spawnFallingPiece())
		);
		spawner.setCycleCount(Animation.INDEFINITE);
		spawner.play();
		for (int i = 0; i < 3; i++) spawnFallingPiece();
	}

	private void spawnFallingPiece() {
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

