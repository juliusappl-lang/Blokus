//@author sagarip
package de.blokus.game;

import de.blokus.ai.*;
import java.util.ArrayList;
import java.util.List;

public class GameController {

    private Board board;
    private Player[] players;
    private int currentPlayer;//index of current player
    private boolean finished; //flag if game is over 
    private int round = 0; 

    public GameController(Board board, Player[] players) {
        this.board = board; 
        this.players = players; 
    }

    //@author sagarip
    public Board getBoard() {
        return board;
    }

    //@author sagarip
    public Player[] getPlayers() {
        return players;
    }

    //@author sagarip
    public Player getCurrentPlayer() {
        return players[currentPlayer];
    }

    //@author sagarip
    public boolean isGameOver() {
        return finished; 
    }

    //@author sagarip
    public int getRound() {
        return round;
    }
    //author @sagarip
    //initialize board and sets the game up
    public void startGame() {
        board.initialize();
        currentPlayer = 0;
        finished = false;
        round = 1; 
        for(Player player : players) {
            player.setScore(remainingValueOfPieces(player));
            player.setFirstMove(true); //first move is not done yet
            player.setLastPiecePlaced(null);
            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
        }
    }
    //author @sagarip
    //checks if the game is over and sets the flag 
    private void checkGameOver() {
        for (Player player : players) {
            if (board.hasValidMovesLeft(player)) {
                return;
            }
        }

        finished = true;
    }
    
    //@author sagarip
    public void resetGame() {
        board.reset();
        currentPlayer = 0;
        finished = false;
        round = 1;

        for (Player player : players) { //important if the players stay the same
            player.setScore(0);
            player.setFirstMove(true);
            player.setLastPiecePlaced(null);

            for (Piece piece : player.getPlayerPieceList()) {
                piece.setPlaced(false);
            }

            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
        }
    }
    //author @sagarip
    /* places the piece if possible, returns a boolean that affirms the move
    and updates the score */
    public boolean makeMove(Piece piece, int x, int y) {
        if (finished) {
            return false;
        }

        Player player = getCurrentPlayer();

        //@author sestreit
        if (piece == null || piece.isPlaced()) {
            return false;
        }
        //@author sestreit
        if (piece.getPlayerColor() != player.getColor()) {
            return false;
        }
        //@author sestreit
        if (!player.getPlayerPieceList().contains(piece)) {
            return false;
        }

        if (!board.isValidMove(piece, x, y, player)) {
            return false;
        }

        board.placePiece(piece, x, y, player);
        player.setFirstMove(false);
        player.setLastPiecePlaced(piece);
        player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
        updateScores();
        checkGameOver();

        if (finished) {
            finalScore();
        } else {
            nextPlayer();
        }

        return true;
    }
    //author @sagarip
    /* game logic : sets the currentPlayer atribute after his turn
    to the next player with valid moves
     -> checks for valid moves and updates the score if game is finished.
    Is used to skip one player in skipPlayer() method
    */
    private void nextPlayer() {
        int startPlayer = currentPlayer; //the player's turn 
        int followingPlayer = currentPlayer; // the following player

        do {
            followingPlayer = (followingPlayer + 1) % players.length;

            if (followingPlayer == 0) {
                round++;
            }

            if (board.hasValidMovesLeft(players[followingPlayer])) { 
                currentPlayer = followingPlayer;
                return;
            }
        } while (followingPlayer != startPlayer);

        finished = true;
        finalScore();
    }
    //author @sagarip
    public void skipPlayer() {
        if (!board.hasValidMovesLeft(getCurrentPlayer())) {
            nextPlayer();
        }
    }
    //author @sagarip
    //gives back the valeu of the unplaced pieces using the
    // unplaced piece list in the player class
    public int remainingValueOfPieces(Player player) {
        int sum = 0; 
        for(Piece piece : player.getUnplacedPlayerPieceList()) {
            sum += piece.getShape().getValue();
        }
        return sum; 
    }
    //author @sagarip
    /*updates the score by counting remaining piece value (squares) and 
    decreases the remaining piece counter in the player class  */
    public void updateScores() {
        for (Player player : players) {
            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
            
            if (board instanceof de.blokus.trigon.TrigonBoard) {
                int score = -remainingValueOfPieces(player);
                
                if (player.getNumberOfRemainingPieces() == 0) {
                    score += 15;
                    
                    if (player.getLastPiecePlaced() != null && 
                        player.getLastPiecePlaced().getShape().getValue() == 1) {
                        score += 5;
                    }
                }
                player.setScore(score);
            } else {
                player.setScore(remainingValueOfPieces(player));
            }
        }
    }

    //@author sagarip
    public void finalScore() {
        updateScores();

    }
    //@author sagarip
    // just one winner -> tie not includes 
    public Player getWinner() { 
        Player winner = null; 
        if (!finished) {
        return winner;
        } else {
            winner = players[0];

            boolean isTrigon = board instanceof de.blokus.trigon.TrigonBoard;
            for (int i = 1; i < players.length; i++) {
                if (isTrigon) {
                    if (players[i].getScore() > winner.getScore()) {
                        winner = players[i];
                    }
                } else {
                    if (players[i].getScore() < winner.getScore()) {
                        winner = players[i];
                    }
                }
            }
        }
        return winner;
    }
    //@author sagarip
    //returns a player list by using a comparator (Player.class)
    public List<Player> getLeaderboard() {
        List<Player> leaderboard = new ArrayList<>();

        for (Player player : players) {
            leaderboard.add(player);
        }

        if (board instanceof de.blokus.trigon.TrigonBoard) {
            leaderboard.sort((p1, p2) -> Integer.compare(p2.getScore(), p1.getScore()));
        } else {
            leaderboard.sort(null);
        }
        
        return leaderboard;
    }
    
    //@author sestreit
    //This Method applies the bot strategy to the current player if it is a bot
    public void executeBotTurn(){
        Player player = getCurrentPlayer();
        if(!player.isBot() || isGameOver()){
            return;
        }

        BlokusBot strategy = player.getBotStrategy();
        if(strategy == null){
            return;
        }

        if (!(board instanceof AbstractBoard abstractBoard)) {
            return;
        }

        Move decision = strategy.findNextMove(player, abstractBoard);
        if (decision == null) {
            skipPlayer();
            return;
        }

        Piece piece = decision.getPiece();

        if (piece == null
                || piece.isPlaced()
                || !player.getPlayerPieceList().contains(piece)
                || piece.getPlayerColor() != player.getColor()) {
            skipPlayer();
            return;
        }

        if (decision.getShape() != null) {
            piece.setShape(decision.getShape());
        }

        boolean moved = makeMove(piece, decision.getX(), decision.getY());
        if (!moved) {
            nextPlayer();
        }
    }

    //@author sdyulger
    public void setCurrentPlayerIndex(int index){
        if (index >= 0 && index < players.length){
            this.currentPlayer = index;
        }
    }
}
