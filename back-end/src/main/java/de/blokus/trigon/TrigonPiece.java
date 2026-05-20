package de.blokus.trigon;

import de.blokus.game.Piece;
import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a single Trigon piece and provides the full shape map for the Trigon mode.
 *
 * @author sestreit
 */
public class TrigonPiece extends Piece {

    /**
     * @author sestreit
     */
    public TrigonPiece(Shape shape, PlayerColor color) {
        super(shape, color);
    }

    /**
     * Builds the full Trigon shape map (ids 101-122) so the Trigon mode can hand
     * every player a complete set of triangle pieces.
     *
     * @author sestreit
     */
    public static Map<Integer, Shape> createTrigonShapeMap() {
        Map<Integer, Shape> shapeMap = new HashMap<>();

        shapeMap.put(101, TrigonShape.createShape1());
        shapeMap.put(102, TrigonShape.createShape2());
        shapeMap.put(103, TrigonShape.createShape3());
        shapeMap.put(104, TrigonShape.createShape4());
        shapeMap.put(105, TrigonShape.createShape5());
        shapeMap.put(106, TrigonShape.createShape6());
        shapeMap.put(107, TrigonShape.createShape7());
        shapeMap.put(108, TrigonShape.createShape8());
        shapeMap.put(109, TrigonShape.createShape9());
        shapeMap.put(110, TrigonShape.createShape10());
        shapeMap.put(111, TrigonShape.createShape11());
        shapeMap.put(112, TrigonShape.createShape12());
        shapeMap.put(113, TrigonShape.createShape13());
        shapeMap.put(114, TrigonShape.createShape14());
        shapeMap.put(115, TrigonShape.createShape15());
        shapeMap.put(116, TrigonShape.createShape16());
        shapeMap.put(117, TrigonShape.createShape17());
        shapeMap.put(118, TrigonShape.createShape18());
        shapeMap.put(119, TrigonShape.createShape19());
        shapeMap.put(120, TrigonShape.createShape20());
        shapeMap.put(121, TrigonShape.createShape21());
        shapeMap.put(122, TrigonShape.createShape22());

        return shapeMap;
    }
}