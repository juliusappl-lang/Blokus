/**
 * @author sestreit
 */
package de.blokus.modes;

import java.util.Map;

import de.blokus.ai.EasyBot;
import de.blokus.game.JuniorBoard;
import de.blokus.game.GameController;
import de.blokus.game.Piece;
import de.blokus.game.Shape;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

public class JuniorMode {
    private JuniorBoard board;
    private Player[] players;
    private GameController juniorController;

    /**
     * This constructor initializes the board and the players and gives the players their pieces
     * @author sestreit
     */
    public JuniorMode(String namePlayer1, boolean player1Bot, 
                      String namePlayer2, boolean player2Bot) {
        this.board = new JuniorBoard(); 
        this.players = new Player[2];
        this.players[0] = new Player(namePlayer1, PlayerColor.BLUE,player1Bot);
        this.players[1] = new Player(namePlayer2, PlayerColor.YELLOW,player2Bot);  

        Map<Integer,Shape> shapeMap = Piece.createJuniorShapeMap(); 
        for (int i = 0; i < 2; i++) {
            this.players[i].setNumberOfRemainingPieces(JuniorBoard.NUMBER_OF_PIECES); 
            for(int j = 1; j<= JuniorBoard.NUMBER_OF_PIECES; j++) {
                Piece piece = new Piece(j, shapeMap.get(j), this.players[i].getColor());
                this.players[i].addPieces(piece);
            }
        }
        
        juniorController = new GameController(this.board, this.players);
        for (Player player : this.players) {
            if (player.isBot()) {
                player.setBotStrategy(new EasyBot());
            }
        }   
    }

    public Player[] getPlayers() {
        return players;
    }

    public JuniorBoard getBoard() {
        return board;
    }

    public GameController getJuniorController() {
        return juniorController;
    }
}