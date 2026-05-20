/**
 * @author sestreit
 */
package de.blokus.modes;

import java.util.Map;

import de.blokus.ai.EasyBot;
import de.blokus.game.ClassicBoard;
import de.blokus.game.GameController;
import de.blokus.game.Piece;
import de.blokus.game.Shape;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

public class ClassicMode {
    private ClassicBoard board;
    private Player[] players;
    private GameController classicController;

    /**
     * This constructor initializes the board and the players and gives the players their pieces
     * @author sestreit
     */
    public ClassicMode(String namePlayer1, boolean player1Bot, 
                       String namePlayer2, boolean player2Bot, 
                       String namePlayer3, boolean player3Bot, 
                       String namePlayer4, boolean player4Bot) {
        this.board = new ClassicBoard(); 
        this.players = new Player[4];
        this.players[0] = new Player(namePlayer1, PlayerColor.BLUE,player1Bot);
        this.players[1] = new Player(namePlayer2, PlayerColor.YELLOW,player2Bot); 
        this.players[2] = new Player(namePlayer3, PlayerColor.RED,player3Bot); 
        this.players[3] = new Player(namePlayer4, PlayerColor.GREEN,player4Bot); 

        Map<Integer,Shape> shapeMap = Piece.createShapeMap(); 
        for (int i = 0; i < 4; i++) {
            this.players[i].setNumberOfRemainingPieces(ClassicBoard.NUMBER_OF_PIECES); 
            for(int j = 1; j<= ClassicBoard.NUMBER_OF_PIECES; j++) {
                Piece piece = new Piece(shapeMap.get(j), this.players[i].getColor()); 
                this.players[i].addPieces(piece); 
            }
        }
        
        classicController = new GameController(this.board, this.players);
        for (Player player : this.players) {
            if (player.isBot()) {
                player.setBotStrategy(new EasyBot());
            }
        }       
    }

    public Player[] getPlayers() {
        return players;
    }

    public ClassicBoard getBoard() {
        return board;
    }

    public GameController getClassicController() {
        return classicController;
    }
}
