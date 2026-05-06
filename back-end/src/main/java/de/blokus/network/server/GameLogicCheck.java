//@author sdyulger
package de.blokus.network.server;

import de.blokus.game.AbstractBoard;
import de.blokus.game.GameController;
import de.blokus.game.Player;

public class GameLogicCheck {

    public static boolean currentPlayerHasMoves(GameController controller) {
        if (controller == null || controller.isGameOver()) return false;
        Player current = controller.getCurrentPlayer();
        if (!(controller.getBoard() instanceof AbstractBoard)) return false;
        return controller.getBoard().hasValidMovesLeft(current);
    }

    public static boolean noPlayerHasMoves(GameController controller) {
        if (controller == null) return true;
        for (Player player : controller.getPlayers()) {
            if (controller.getBoard().hasValidMovesLeft(player)) return false;
        }
        return true;
    }
}