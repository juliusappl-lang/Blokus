package de.blokus.modes;

import java.util.Map;
import de.blokus.ai.EasyBot;
import de.blokus.game.DuoBoard;
import de.blokus.game.GameController;
import de.blokus.game.Piece;
import de.blokus.game.Shape;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

// @author sagarip
// Sets up a two player Duo game with its board, players and controller.
public class DuoMode {
    private DuoBoard board; 
    private Player[] players;
    private GameController duoController; 

    // @author sagarip
    // Creates the two Duo players, gives each one the full piece set and connects them to a game controller.
    public DuoMode(String namePlayer1,boolean player1Bot, 
                   String namePlayer2,boolean player2Bot) {
        this.board = new DuoBoard(); 
        this.players = new Player[2];
        this.players[0] = new Player(namePlayer1, PlayerColor.BLUE,player1Bot);
        this.players[1] = new Player(namePlayer2, PlayerColor.YELLOW,player2Bot); 
        Map<Integer,Shape> shapeMap = Piece.createShapeMap(); 
        for (int i = 0; i < 2; i++) {
            this.players[i].setNumberOfRemainingPieces(DuoBoard.NUMBER_OF_PIECES); 
            for(int j = 1; j<=DuoBoard.NUMBER_OF_PIECES; j++) {
                Piece piece = new Piece(shapeMap.get(j), this.players[i].getColor()); 
                this.players[i].addPieces(piece); 
            }
        }
        
        duoController = new GameController(this.board, this.players);
        for (Player player : this.players) {
            if (player.isBot()) {
                player.setBotStrategy(new EasyBot());
            }
        }    
    }
    
    // @author sagarip
    // Returns the two players that belong to this Duo game.
    public Player[] getPlayers() {
        return players;
    }

    // @author sagarip
    // Returns the board used by this Duo game.
    public DuoBoard getBoard() {
        return board;
    }

    // @author sagarip
    // Returns the controller that runs this Duo game.
    public GameController getDuoController() {
        return duoController;
    }
}
