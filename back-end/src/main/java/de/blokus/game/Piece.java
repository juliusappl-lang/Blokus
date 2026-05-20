package de.blokus.game;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents one playable piece, including its owner color and placed state.
 *
 * @author sagarip
 */
public class Piece {
    private PlayerColor color;
    private boolean isPlaced;
    private Shape shape;
    private final Shape originalShape;
    private int pieceId;

    /**
     * Creates a piece and uses the shape id as the piece id.
     *
     * @author sagarip
     */
    public Piece(Shape shape, PlayerColor color) {
        this.shape = shape;
        this.originalShape = shape;
        this.color = color;
        this.isPlaced = false;
        this.pieceId = shape.getIdNumber();
    }

    /**
     * @author sagarip
     */
    public Piece(int pieceId, Shape shape, PlayerColor color) {
        this.shape = shape;
        this.originalShape = shape;
        this.color = color;
        this.isPlaced = false;
        this.pieceId = pieceId;
    }

    /**
     * @author sagarip
     */
    public int getPieceId() {
        return pieceId;
    }

    /**
     * @author sagarip
     */
    public PlayerColor getPlayerColor() {
        return color;
    }

    /**
     * @author sagarip
     */
    public Shape getShape() {
        return this.shape;
    }

    /**
     * @author sestreit
     */
    public void setShape(Shape shape) {
        this.shape = shape;
    }

    /**
     * @author sagarip
     */
    public Shape getOriginalShape() {
        return originalShape;
    }

    /**
     * @author sagarip
     */
    public boolean isPlaced() {
        return isPlaced;
    }

    /**
     * @author sagarip
     */
    public void setPlaced(boolean isPlaced) {
        this.isPlaced = isPlaced;
    }

    /**
     * Builds the standard shape map where every piece id points to its matching shape.
     * The game modes use this map to give players the correct set of pieces.
     *
     * @author sagarip
     */
    public static Map<Integer, Shape> createShapeMap() {
        Map<Integer, Shape> shapeMap = new HashMap<Integer, Shape>();
        shapeMap.put(1, Shape.createOnePieceSquare());
        shapeMap.put(2, Shape.createTwoPieceLine());
        shapeMap.put(3, Shape.createThreePieceLine());
        shapeMap.put(4, Shape.createThreePieceL());

        shapeMap.put(5, Shape.createFourPieceLine());
        shapeMap.put(6, Shape.createFourPieceL());
        shapeMap.put(7, Shape.createFourPieceT());
        shapeMap.put(8, Shape.createFourPieceSquare());
        shapeMap.put(9, Shape.createFourPieceZ());

        shapeMap.put(10, Shape.createFivePieceI());
        shapeMap.put(11, Shape.createFivePieceL());
        shapeMap.put(12, Shape.createFivePieceN());
        shapeMap.put(13, Shape.createFivePieceP());
        shapeMap.put(14, Shape.createFivePieceU());
        shapeMap.put(15, Shape.createFivePieceF());
        shapeMap.put(16, Shape.createFivePieceT());
        shapeMap.put(17, Shape.createFivePieceV());
        shapeMap.put(18, Shape.createFivePieceW());
        shapeMap.put(19, Shape.createFivePieceZ());
        shapeMap.put(20, Shape.createFivePieceY());
        shapeMap.put(21, Shape.createX());

        return shapeMap;
    }

    /**
     * Builds the Junior shape map with pairs of every shape so each player
     * receives a doubled set of pieces matching the Junior mode rules.
     *
     * @author sestreit
     */
    public static Map<Integer, Shape> createJuniorShapeMap() {
        Map<Integer, Shape> shapeMap = new HashMap<Integer, Shape>();
        shapeMap.put(1, Shape.createOnePieceSquare());
        shapeMap.put(2, Shape.createOnePieceSquare());
        shapeMap.put(3, Shape.createTwoPieceLine());
        shapeMap.put(4, Shape.createTwoPieceLine());
        shapeMap.put(5, Shape.createThreePieceLine());
        shapeMap.put(6, Shape.createThreePieceLine());
        shapeMap.put(7, Shape.createThreePieceL());
        shapeMap.put(8, Shape.createThreePieceL());
        shapeMap.put(9, Shape.createFourPieceLine());
        shapeMap.put(10, Shape.createFourPieceLine());
        shapeMap.put(11, Shape.createFourPieceT());
        shapeMap.put(12, Shape.createFourPieceT());
        shapeMap.put(13, Shape.createFourPieceL());
        shapeMap.put(14, Shape.createFourPieceL());
        shapeMap.put(15, Shape.createFourPieceSquare());
        shapeMap.put(16, Shape.createFourPieceSquare());
        shapeMap.put(17, Shape.createFourPieceZ());
        shapeMap.put(18, Shape.createFourPieceZ());
        shapeMap.put(19, Shape.createFivePieceL());
        shapeMap.put(20, Shape.createFivePieceL());
        shapeMap.put(21, Shape.createFivePieceN());
        shapeMap.put(22, Shape.createFivePieceN());
        shapeMap.put(23, Shape.createFivePieceP());
        shapeMap.put(24, Shape.createFivePieceP());

        return shapeMap;
    }
}