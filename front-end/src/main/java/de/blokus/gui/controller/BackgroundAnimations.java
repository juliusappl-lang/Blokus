package de.blokus.gui.controller;

import java.util.Random;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public final class BackgroundAnimations {

    private static final Random random = new Random();

    /**
     * Returns the current theme's player colours used for the falling background pieces.
     *
     * @author lohuber
     */
    private static Color[] COLORS() { return de.blokus.gui.ThemeManager.getPlayerColors(); }

    private static final int[][][] PIECE_SHAPES = {
        {{0,0},{1,0},{2,0},{3,0}},
        {{0,0},{1,0},{0,1},{1,1}},
        {{0,0},{1,0},{2,0},{2,1}},
        {{0,0},{1,0},{2,0},{1,1}},
        {{0,0},{1,0},{1,1},{2,1}},
        {{0,0},{1,0},{2,0},{0,1},{0,2}}
    };

    /**
     * Public no-arg constructor; the class is used only through its static helpers.
     *
     * @author lohuber
     */
    public BackgroundAnimations() {
    }

    /**
     * Starts continuous spawning of falling animated pieces in the background.
     *
     * @author lohuber
     */
    public static void startFallingPieces(Pane particleLayer, Pane rootPane) {
        Timeline spawner = new Timeline(
            new KeyFrame(Duration.millis(1400),
                e -> spawnFallingPiece(particleLayer, rootPane))
        );
        spawner.setCycleCount(Animation.INDEFINITE);
        spawner.play();

        for (int i = 0; i < 3; i++) {
            spawnFallingPiece(particleLayer, rootPane);
        }
    }

    /**
     * Creates and animates a single falling piece with rotation, drift, and fade effects.
     *
     * @author lohuber
     */
    public static void spawnFallingPiece(Pane particleLayer, Pane rootPane) {
       int[][] shape = PIECE_SHAPES[random.nextInt(PIECE_SHAPES.length)];
		Color[] colors = COLORS();
		Color color = colors[random.nextInt(colors.length)];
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

