// @author lohuber

package de.blokus.gui.controller;

import java.util.Random;

import de.blokus.UiAnimations;
import de.blokus.gui.SceneManager;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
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
import javafx.stage.Stage;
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
		 UiAnimations.setupButtonHoverAnimation(createGameButton);
		 UiAnimations.setupButtonHoverAnimation(joinGameButton);
		 UiAnimations.setupButtonHoverAnimation(logoutButton);

		// Settings gear fade-in + hover
		if (settingsButton != null) {
			settingsButton.setOpacity(0);
			FadeTransition gearFade = new FadeTransition(Duration.millis(900), settingsButton);
			gearFade.setToValue(1);
			gearFade.setDelay(Duration.millis(600));
			gearFade.play();
			
		}

        if (profileButton != null) {
     UiAnimations.setupButtonHoverAnimation(profileButton);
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
		try {
			Stage stage = (Stage) rootPane.getScene().getWindow();
			SceneManager.switchTo(stage, "CreateGame.fxml");
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@FXML
	private void onJoinGameClicked(ActionEvent event) {
		Stage stage = (Stage) rootPane.getScene().getWindow();
		try {
			de.blokus.gui.SceneManager.switchTo(stage, "JoinGameView.fxml");
		} catch (java.io.IOException e) {
			e.printStackTrace();
		}
	}

	@FXML
	private void onLogoutClicked(ActionEvent event) {
		System.out.println("Logout clicked");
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
