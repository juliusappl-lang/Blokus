package de.blokus.game;

import de.blokus.ai.BlokusBot;
import de.blokus.ai.Move;
import de.blokus.trigon.TrigonBoard;
import java.util.ArrayList;
import java.util.List;

// @author sagarip
// Coordinates one Blokus game board, its players and the turn order.
public class GameController {

    private Board board;
    private Player[] players;
    private int currentPlayer; // Index of current player.
    private boolean finished; // Flag if game is over.
    private int round = 0;

    // @author sagarip
    // Creates a controller that coordinates one board with its participating players.
    public GameController(Board board, Player[] players) {
        this.board = board;
        this.players = players;
    }

    // @author sagarip
    // Returns the board that the current game uses.
    public Board getBoard() {
        return board;
    }

    // @author sagarip
    // Returns all players that are part of this game.
    public Player[] getPlayers() {
        return players;
    }

    // @author sagarip
    // Returns the player whose turn it currently is.
    public Player getCurrentPlayer() {
        return players[currentPlayer];
    }

    // @author sagarip
    // Tells whether the game has already finished.
    public boolean isGameOver() {
        return finished;
    }

    // @author sagarip
    // Returns the current round number.
    public int getRound() {
        return round;
    }

    // @author sagarip
    // Prepares the board and resets every player to the starting state of a new game.
    public void startGame() {
        board.initialize();
        currentPlayer = 0;
        finished = false;
        round = 1;
        for (Player player : players) {
            player.setScore(remainingValueOfPieces(player));
            player.setFirstMove(true); // First move is not done yet.
            player.setLastPiecePlaced(null);
            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
        }
    }

    // @author sagarip
    // Ends the game once no player has a valid move left.
    private void checkGameOver() {
        for (Player player : players) {
            if (board.hasValidMovesLeft(player)) {
                return;
            }
        }

        finished = true;
    }

    // @author sagarip
    // Resets the board and restores all player data so the same players can start again.
    public void resetGame() {
        board.reset();
        currentPlayer = 0;
        finished = false;
        round = 1;

        for (Player player : players) { // Important if the players stay the same.
            player.setScore(0);
            player.setFirstMove(true);
            player.setLastPiecePlaced(null);

            for (Piece piece : player.getPlayerPieceList()) {
                piece.setPlaced(false);
            }

            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
        }
    }

    // @author sagarip
    // Validates one move, places the piece when it is legal and updates the game state.
    public boolean makeMove(Piece piece, int x, int y) {
        if (finished) {
            return false;
        }

        Player player = getCurrentPlayer();

        
        if (piece == null || piece.isPlaced()) {
            return false;
        }

        if (piece.getPlayerColor() != player.getColor()) {
            return false;
        }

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

    // @author sagarip
    // Moves the turn to the next player who still has a valid move.
    // If no player can continue, it finishes the game and calculates the final score.
    private void nextPlayer() {
        int startPlayer = currentPlayer; // The player's turn.
        int followingPlayer = currentPlayer; // The following player.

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

    // @author sagarip
    // Skips the current player only when that player has no valid move left.
    public void skipPlayer() {
        if (!board.hasValidMovesLeft(getCurrentPlayer())) {
            nextPlayer();
        }
    }

    // @author sagarip
    // Adds the values of all pieces that a player has not placed yet.
    public int remainingValueOfPieces(Player player) {
        int sum = 0;
        for (Piece piece : player.getUnplacedPlayerPieceList()) {
            sum += piece.getShape().getValue();
        }
        return sum;
    }

    // @author sagarip
    // Refreshes each player's remaining piece count and score from the current board state.
    // Trigon mode uses bonus rules, while other modes keep the remaining piece value as score.
    public void updateScores() {
        for (Player player : players) {
            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());

            if (board instanceof TrigonBoard) {
                int score = -remainingValueOfPieces(player);

                if (player.getNumberOfRemainingPieces() == 0) {
                    score += 15;

                    if (player.getLastPiecePlaced() != null
                            && player.getLastPiecePlaced().getShape().getValue() == 1) {
                        score += 5;
                    }
                }
                player.setScore(score);
            } else {
                player.setScore(remainingValueOfPieces(player));
            }
        }
    }

    // @author sagarip
    // Recalculates scores after the game has finished.
    public void finalScore() {
        updateScores();

    }

    // @author sagarip
    // Returns the winning player after the game is finished.
    // Lower scores win in normal modes, while higher scores win in Trigon mode.
    public Player getWinner() {
        Player winner = null;
        if (!finished) {
            return winner;
        } else {
            winner = players[0];

            boolean isTrigon = board instanceof TrigonBoard;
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

    // @author sagarip
    // Returns the players sorted in leaderboard order for the active game mode.
    public List<Player> getLeaderboard() {
        List<Player> leaderboard = new ArrayList<>();

        for (Player player : players) {
            leaderboard.add(player);
        }

        if (board instanceof TrigonBoard) {
            leaderboard.sort((p1, p2) -> Integer.compare(p2.getScore(), p1.getScore()));
        } else {
            leaderboard.sort(null);
        }

        return leaderboard;
    }

    // @author sestreit
    // Applies the bot strategy to the current player if it is a bot.
    public void executeBotTurn() {
        Player player = getCurrentPlayer();
        if (!player.isBot() || isGameOver()) {
            return;
        }

        BlokusBot strategy = player.getBotStrategy();
        if (strategy == null) {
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

    // @author sdyulger
    public void setCurrentPlayerIndex(int index) {
        if (index >= 0 && index < players.length) {
            this.currentPlayer = index;
        }
    }
}
