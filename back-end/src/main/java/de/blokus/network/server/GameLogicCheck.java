package de.blokus.network.server;

import de.blokus.game.AbstractBoard;
import de.blokus.game.GameController;
import de.blokus.game.Player;

/**
 * Utility class for checking game logic conditions such as move availability.
 *
 * @author sdyulger
 */
public class GameLogicCheck {

    /**
     * Returns true if the current player has at least one valid move available.
     * Returns false if the controller is null or the game is already over.
     *
     * @author sdyulger
     */
    public static boolean currentPlayerHasMoves(GameController controller) {
        if (controller == null || controller.isGameOver()) return false;
        Player current = controller.getCurrentPlayer();
        if (!(controller.getBoard() instanceof AbstractBoard)) return false;
        return controller.getBoard().hasValidMovesLeft(current);
    }

    /**
     * Returns true if no player has any valid moves left, signalling the game
     * should end. Returns true when the controller is null.
     *
     * @author sdyulger
     */
    public static boolean noPlayerHasMoves(GameController controller) {
        if (controller == null) return true;
        for (Player player : controller.getPlayers()) {
            if (controller.getBoard().hasValidMovesLeft(player)) return false;
        }
        return true;
    }
}