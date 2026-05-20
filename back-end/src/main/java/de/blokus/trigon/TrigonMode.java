/**
 * @author sestreit
 */
package de.blokus.trigon;

import java.util.Map;

import de.blokus.ai.EasyBot;
import de.blokus.game.GameController;
import de.blokus.game.Shape;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;

public class TrigonMode {

    public static final int NUMBER_OF_TRIGON_PIECES = 22;

    private TrigonBoard board;
    private Player[] players;
    private GameController trigonController;

    /**
     * This constructor initializes the board and the players and gives the players their pieces
     * @author sestreit
     */
    public TrigonMode(String namePlayer1, boolean playerBot1,
                      String namePlayer2, boolean playerBot2,
                      String namePlayer3, boolean playerBot3,
                      String namePlayer4, boolean playerBot4){

        this.board = new TrigonBoard();
        this.players = new Player[4];
        this.players[0] = new Player(namePlayer1, PlayerColor.BLUE, playerBot1);
        this.players[1] = new Player(namePlayer2, PlayerColor.YELLOW, playerBot2);
        this.players[2] = new Player(namePlayer3, PlayerColor.RED, playerBot3);
        this.players[3] = new Player(namePlayer4, PlayerColor.GREEN, playerBot4);

        Map<Integer, Shape> shapeMap = TrigonPiece.createTrigonShapeMap();

        for(int i = 0;i < 4;i++){
            this.players[i].setNumberOfRemainingPieces(NUMBER_OF_TRIGON_PIECES);
            for(int j = 101;j <= 100 + NUMBER_OF_TRIGON_PIECES;j++){
                TrigonPiece piece = new TrigonPiece(shapeMap.get(j), this.players[i].getColor());
                this.players[i].addPieces(piece);
            }
        }

        trigonController = new GameController(this.board, this.players);
        for (Player player : this.players) {
            if (player.isBot()) {
                player.setBotStrategy(new EasyBot());
            }
        }
    }

    public Player[] getPlayers(){
        return players;
    }

    public TrigonBoard getBoard(){
        return board;
    }

    public GameController getTrigonController(){
        return trigonController;
    }
}
