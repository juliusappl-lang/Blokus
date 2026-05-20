package de.blokus.game;

import de.blokus.ai.BlokusBot;
import de.blokus.ai.Move;
import de.blokus.trigon.TrigonBoard;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates one Blokus game board, its players and the turn order.
 *
 * @author sagarip
 */
public class GameController {

    private Board board;
    private Player[] players;
    private int currentPlayer;
    private boolean finished;
    private int round = 0;

    /**
     * Creates a controller that coordinates one board with its participating players.
     *
     * @author sagarip
     */
    public GameController(Board board, Player[] players) {
        this.board = board;
        this.players = players;
    }

    /**
     * @author sagarip
     */
    public Board getBoard() {
        return board;
    }

    /**
     * @author sagarip
     */
    public Player[] getPlayers() {
        return players;
    }

    /**
     * @author sagarip
     */
    public Player getCurrentPlayer() {
        return players[currentPlayer];
    }

    /**
     * @author sagarip
     */
    public boolean isGameOver() {
        return finished;
    }

    /**
     * @author sagarip
     */
    public int getRound() {
        return round;
    }

    /**
     * Prepares the board and resets every player to the starting state of a new game.
     *
     * @author sagarip
     */
    public void startGame() {
        board.initialize();
        currentPlayer = 0;
        finished = false;
        round = 1;
        for (Player player : players) {
            player.setScore(remainingValueOfPieces(player));
            player.setFirstMove(true);
            player.setLastPiecePlaced(null);
            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
        }
    }

    /**
     * Ends the game once no player has a valid move left.
     *
     * @author sagarip
     */
    private void checkGameOver() {
        for (Player player : players) {
            if (board.hasValidMovesLeft(player)) {
                return;
            }
        }

        finished = true;
    }

    /**
     * Resets the board and restores all player data so the same players can start again.
     *
     * @author sagarip
     */
    public void resetGame() {
        board.reset();
        currentPlayer = 0;
        finished = false;
        round = 1;

        for (Player player : players) {
            player.setScore(0);
            player.setFirstMove(true);
            player.setLastPiecePlaced(null);

            for (Piece piece : player.getPlayerPieceList()) {
                piece.setPlaced(false);
            }

            player.setNumberOfRemainingPieces(player.getUnplacedPlayerPieceList().size());
        }
    }

    /**
     * Validates one move, places the piece when it is legal and updates the game state.
     *
     * @author sagarip
     */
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

    /**
     * Moves the turn to the next player who still has a valid move.
     * If no player can continue, it finishes the game and calculates the final score.
     *
     * @author sagarip
     */
    private void nextPlayer() {
        int startPlayer = currentPlayer;
        int followingPlayer = currentPlayer;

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

    /**
     * Skips the current player only when that player has no valid move left.
     *
     * @author sagarip
     */
    public void skipPlayer() {
        if (!board.hasValidMovesLeft(getCurrentPlayer())) {
            nextPlayer();
        }
    }

    /**
     * Adds the values of all pieces that a player has not placed yet.
     *
     * @author sagarip
     */
    public int remainingValueOfPieces(Player player) {
        int sum = 0;
        for (Piece piece : player.getUnplacedPlayerPieceList()) {
            sum += piece.getShape().getValue();
        }
        return sum;
    }

    /**
     * Refreshes each player's remaining piece count and score from the current board state.
     * Trigon mode uses bonus rules, while other modes keep the remaining piece value as score.
     *
     * @author sagarip
     */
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

    /**
     * Recalculates scores after the game has finished.
     *
     * @author sagarip
     */
    public void finalScore() {
        updateScores();
    }

    /**
     * Returns the winning player after the game is finished.
     * Lower scores win in normal modes, while higher scores win in Trigon mode.
     *
     * @author sagarip
     */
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

    /**
     * Returns the players sorted in leaderboard order for the active game mode.
     *
     * @author sagarip
     */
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

    /**
     * Applies the bot strategy to the current player if it is a bot.
     *
     * @author sestreit
     */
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

    /**
     * @author sdyulger
     */
    public void setCurrentPlayerIndex(int index) {
        if (index >= 0 && index < players.length) {
            this.currentPlayer = index;
        }
    }
}