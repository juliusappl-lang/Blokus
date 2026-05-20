package de.blokus.network.server;

import de.blokus.ai.EasyBot;
import de.blokus.ai.Move;
import de.blokus.game.AbstractBoard;
import de.blokus.game.Board;
import de.blokus.game.GameController;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;
import de.blokus.modes.BlokusMode;
import de.blokus.modes.ClassicMode;
import de.blokus.modes.DuoMode;
import de.blokus.modes.JuniorMode;
import de.blokus.shared.GameMoveRequest;
import de.blokus.shared.PlacedCell;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages one running game session, including turns, timers, bots and leave handling.
 *
 * @author sdyulger
 * @author sagarip
 * @author sestreit
 */
public class GameSession {

    private static final Logger LOG = Logger.getLogger(GameSession.class.getName());

    private static final long TURN_TIMEOUT_SECONDS = 60;

    private final String gameId;
    private final String lobbyId;
    private final BlokusMode gameMode;
    private final List<String> playerNames;
    private String status;
    private final GameController gameController;
    private String forcedWinner;
    private static final long BOT_MOVE_DELAY_MS = 2000;

    private final ScheduledExecutorService timerExecutor =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "turn-timer");
                t.setDaemon(true);
                return t;
            });
    private ScheduledFuture<?> turnTimerFuture;
    private ScheduledFuture<?> botTurnFuture;
    private volatile long turnStartTime = System.currentTimeMillis();

    /**
     * @author sdyulger
     * @author sagarip
     */
    public GameSession(String lobbyId, BlokusMode gameMode, List<String> playerNames) {
        this.gameId = UUID.randomUUID().toString();
        this.lobbyId = lobbyId;
        this.gameMode = gameMode;
        this.playerNames = new ArrayList<>(playerNames);
        this.status = "RUNNING";
        this.gameController = buildGameController(playerNames, gameMode);
        this.gameController.startGame();
        hostStartsFirst();
        scheduleBotTurnsIfNeeded();
    }

    /**
     * Returns the seconds remaining in the current player's turn (0 if not applicable).
     *
     * @author sestreit
     */
    public long getRemainingTurnSeconds() {
        if (!"RUNNING".equals(status) || gameController.isGameOver()) {
            return 0;
        }
        if (gameController.getCurrentPlayer().isBot()) {
            return 0;
        }
        long elapsed = (System.currentTimeMillis() - turnStartTime) / 1000;
        return Math.max(0, TURN_TIMEOUT_SECONDS - elapsed);
    }

    /**
     * Returns the active player's name while the game is running.
     *
     * @author sagarip
     */
    public String getCurrentPlayer() {
        if (gameController.isGameOver()) {
            return null;
        }
        return gameController.getCurrentPlayer().getName();
    }

    /**
     * Reports whether the session has already reached a finished state.
     *
     * @author sagarip
     */
    public boolean isFinished() {
        return "FINISHED".equals(status) || gameController.isGameOver();
    }

    /**
     * Returns the final winner, including a winner that was set after players left the game.
     *
     * @author sagarip
     */
    public String getWinner() {
        if (forcedWinner != null) {
            return forcedWinner;
        }

        Player winner = gameController.getWinner();
        return winner != null ? winner.getName() : null;
    }

    /**
     * Collects every occupied board cell and converts its color into the matching player index.
     *
     * @author sagarip
     */
    public List<PlacedCell> getOccupiedCells() {
        List<PlacedCell> cells = new ArrayList<>();
        Board board = gameController.getBoard();
        Player[] players = gameController.getPlayers();
        for (int x = 0; x < board.getWidth(); x++) {
            for (int y = 0; y < board.getHeight(); y++) {
                PlayerColor occupant = board.getOccupant(x, y);
                if (occupant != null) {
                    cells.add(new PlacedCell(y, x, colorToIndex(occupant, players)));
                }
            }
        }
        return cells;
    }

    /**
     * Finds the player position that belongs to a board color.
     *
     * @author sagarip
     */
    private int colorToIndex(PlayerColor color, Player[] players) {
        for (int i = 0; i < players.length; i++) {
            if (players[i].getColor() == color) {
                return i;
            }
        }
        return 0;
    }

    /**
     * Returns the index of the player whose turn is active right now.
     *
     * @author sagarip
     */
    public int getCurrentPlayerIndex() {
        Player[] players = gameController.getPlayers();
        Player current = gameController.getCurrentPlayer();
        for (int i = 0; i < players.length; i++) {
            if (players[i] == current) {
                return i;
            }
        }
        return 0;
    }

    /**
     * @author sagarip
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * @author sagarip
     */
    public String getLobbyId() {
        return lobbyId;
    }

    /**
     * @author sagarip
     */
    public BlokusMode getGameMode() {
        return gameMode;
    }

    /**
     * @author sagarip
     */
    public List<String> getPlayers() {
        return playerNames;
    }

    /**
     * Returns the current score for each player in turn order.
     *
     * @author sestreit
     */
    public List<Integer> getPlayerScores() {
        Player[] players = gameController.getPlayers();
        List<Integer> scores = new ArrayList<>(players.length);
        for (Player p : players) {
            scores.add(p.getScore());
        }
        return scores;
    }

    /**
     * Returns the list of unplaced piece shape ids per player, indexed by player position.
     *
     * @author lohuber
     */
    public List<List<Integer>> getRemainingPieceIdsPerPlayer() {
        Player[] players = gameController.getPlayers();
        List<List<Integer>> all = new ArrayList<>(players.length);
        for (Player p : players) {
            List<Integer> ids = new ArrayList<>();
            for (de.blokus.game.Piece piece : p.getUnplacedPlayerPieceList()) {
                if (piece != null) {
                    ids.add(piece.getPieceId());
                }
            }
            all.add(ids);
        }
        return all;
    }

    /**
     * @author sagarip
     */
    public String getStatus() {
        return status;
    }

    /**
     * @author sagarip
     */
    public GameController getGameController() {
        return gameController;
    }

    /**
     * Starts the game with the host as the first active player.
     *
     * @author sagarip
     */
    private void hostStartsFirst() {
        gameController.setCurrentPlayerIndex(0);
    }

    /**
     * Instantiates the correct game controller for the given mode and player list,
     * padding with bots if the player count is below the mode maximum.
     *
     * @author sagarip
     */
    private GameController buildGameController(List<String> names, BlokusMode mode) {
        switch (mode) {
            case DUO: {
                boolean p1Bot = names.get(0).startsWith("Bot");
                boolean p2Bot = names.get(1).startsWith("Bot");

                DuoMode duo = new DuoMode(
                    names.get(0), p1Bot,
                    names.get(1), p2Bot
                );

                return duo.getDuoController();
            }

            case JUNIOR: {
                boolean p1Bot = names.get(0).startsWith("Bot");
                boolean p2Bot = names.get(1).startsWith("Bot");

                JuniorMode junior = new JuniorMode(
                    names.get(0), p1Bot,
                    names.get(1), p2Bot
                );

                return junior.getJuniorController();
            }

            case TRIGON: {
                while (names.size() < 4) {
                    names.add("Bot " + names.size());
                }

                boolean p1Bot = names.get(0).startsWith("Bot");
                boolean p2Bot = names.get(1).startsWith("Bot");
                boolean p3Bot = names.get(2).startsWith("Bot");
                boolean p4Bot = names.get(3).startsWith("Bot");

                de.blokus.trigon.TrigonMode trigon = new de.blokus.trigon.TrigonMode(
                    names.get(0), p1Bot,
                    names.get(1), p2Bot,
                    names.get(2), p3Bot,
                    names.get(3), p4Bot
                );

                return trigon.getTrigonController();
            }

            case CLASSIC:
            default: {
                while (names.size() < 4) {
                    names.add("Bot " + names.size());
                }

                boolean p1Bot = names.get(0).startsWith("Bot");
                boolean p2Bot = names.get(1).startsWith("Bot");
                boolean p3Bot = names.get(2).startsWith("Bot");
                boolean p4Bot = names.get(3).startsWith("Bot");

                ClassicMode classic = new ClassicMode(
                    names.get(0), p1Bot,
                    names.get(1), p2Bot,
                    names.get(2), p3Bot,
                    names.get(3), p4Bot
                );

                return classic.getClassicController();
            }
        }
    }

    /**
     * Finds the requested piece for a player if it is still available.
     *
     * @author sagarip
     */
    private Piece findPiece(Player player, String pieceId) {
        if (pieceId == null) {
            return null;
        }

        try {
            int numericId = Integer.parseInt(pieceId);
            int index = gameMode == BlokusMode.TRIGON
                    ? numericId - 101
                    : numericId - 1;
            List<Piece> pieces = player.getPlayerPieceList();

            if (index >= 0 && index < pieces.size()) {
                Piece piece = pieces.get(index);
                return piece.isPlaced() ? null : piece;
            }
        } catch (NumberFormatException e) {
            LOG.log(Level.WARNING, "Invalid pieceId format: {0}", pieceId);
        }

        return null;
    }

    /**
     * Builds a small JSON view of all occupied board fields.
     *
     * @author sagarip
     */
    public String getBoardState() {
        Board board = gameController.getBoard();
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                PlayerColor occupant = board.getOccupant(x, y);
                if (occupant != null) {
                    if (!first) {
                        sb.append(",");
                    }
                    sb.append("{\"row\":").append(y)
                      .append(",\"col\":").append(x)
                      .append(",\"color\":\"").append(occupant.name()).append("\"}");
                    first = false;
                }
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Validates and applies a move from a client request to the current game state.
     * Resolves piece rotation and mirroring before delegating to the game controller.
     *
     * @author sagarip
     */
    public synchronized boolean applyMove(GameMoveRequest move) {
        if (!"RUNNING".equals(status) || move == null) {
            return false;
        }

        Player currentPlayer = gameController.getCurrentPlayer();

        if (!currentPlayer.getName().equals(move.getUsername())) {
            return false;
        }

        Piece piece = findPiece(currentPlayer, move.getPieceId());
        if (piece == null) {
            return false;
        }

        System.out.println(
                "[MOVE DEBUG] Applying move: Piece=" + move.getPieceId()
                        + ", Rot=" + move.getRotation()
                        + ", Mir=" + move.isMirrored());
        Shape transformed = piece.getOriginalShape().resolve(move.getRotation(), move.isMirrored());
        piece.setShape(transformed);

        boolean success = gameController.makeMove(piece, move.getAnchorCol(), move.getAnchorRow());

        if (success) {
            if (gameController.isGameOver()) {
                markFinished();
            }
            scheduleBotTurnsIfNeeded();
        }

        return success;
    }

    /**
     * Called by the turn timer when a human player's 60 seconds have elapsed.
     * Delegates the turn to an EasyBot and then continues the session.
     *
     * @author sestreit
     */
    private synchronized void executeTimeoutMove() {
        if (!"RUNNING".equals(status) || gameController.isGameOver()) {
            return;
        }
        Player current = gameController.getCurrentPlayer();
        if (current.isBot()) {
            return;
        }

        LOG.log(Level.INFO,
                "Turn timeout for player {0} — EasyBot takes over",
                current.getName());

        EasyBot bot = new EasyBot();
        if (!(gameController.getBoard() instanceof AbstractBoard abstractBoard)) {
            return;
        }

        Move decision = bot.findNextMove(current, abstractBoard);
        if (decision != null) {
            Piece piece = decision.getPiece();
            if (piece != null && decision.getShape() != null) {
                piece.setShape(decision.getShape());
            }
            if (piece != null) {
                gameController.makeMove(piece, decision.getX(), decision.getY());
            }
        } else {
            gameController.skipPlayer();
        }

        if (gameController.isGameOver()) {
            markFinished();
        }

        scheduleBotTurnsIfNeeded();
    }

    /**
     * Cancels any running turn timer and starts a fresh 60-second countdown
     * for the current player (only when the current player is human).
     *
     * @author sestreit
     */
    private void resetTurnTimer() {
        turnStartTime = System.currentTimeMillis();
        if (turnTimerFuture != null) {
            turnTimerFuture.cancel(false);
            turnTimerFuture = null;
        }
        if (!"RUNNING".equals(status) || gameController.isGameOver()) {
            return;
        }
        if (gameController.getCurrentPlayer().isBot()) {
            return;
        }
        turnTimerFuture = timerExecutor.schedule(this::executeTimeoutMove,
                TURN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * Handles a leaving player and either replaces them with a bot or ends the game
     * if too few human players remain.
     *
     * @author sagarip
     */
    public boolean leaveGame(String username) {
        if (!"RUNNING".equals(status) || username == null || username.isBlank()) {
            return false;
        }

        Player leavingPlayer = findPlayerByName(username);

        if (leavingPlayer == null || leavingPlayer.isBot()) {
            return false;
        }

        int remainingHumans = countHumanPlayersExcept(username);

        if (remainingHumans >= 2) {
            replacePlayerWithBot(leavingPlayer);
            replacePlayerName(username, leavingPlayer.getName());

            if (gameController.isGameOver()) {
                markFinished();
            }

            scheduleBotTurnsIfNeeded();

            return true;
        }

        Player winner = findOnlyRemainingHuman(username);

        if (winner != null) {
            forcedWinner = winner.getName();
        }

        markFinished();
        cancelTurnTimer();
        return true;
    }

    /**
     * Forces the game to end immediately for debug/skip purposes.
     * Sets status to FINISHED and cancels timers.
     *
     * @author sagarip
     */
    public synchronized void forceEndGame() {
        markFinished();
        cancelTurnTimer();
    }

    /**
     * Cancels any pending turn timer and bot-move task and shuts down the
     * scheduled executor so no callback fires after the game has ended.
     *
     * @author sestreit
     */
    private void cancelTurnTimer() {
        if (turnTimerFuture != null) {
            turnTimerFuture.cancel(false);
            turnTimerFuture = null;
        }
        if (botTurnFuture != null) {
            botTurnFuture.cancel(false);
            botTurnFuture = null;
        }
        timerExecutor.shutdownNow();
    }

    /**
     * Searches the active game players for the one with the given name.
     *
     * @author sagarip
     */
    private Player findPlayerByName(String username) {
        for (Player player : gameController.getPlayers()) {
            if (player.getName().equals(username)) {
                return player;
            }
        }

        return null;
    }

    /**
     * Counts all human players except the player who is currently leaving.
     *
     * @author sagarip
     */
    private int countHumanPlayersExcept(String leavingUsername) {
        int count = 0;

        for (Player player : gameController.getPlayers()) {
            if (!player.isBot() && !player.getName().equals(leavingUsername)) {
                count++;
            }
        }

        return count;
    }

    /**
     * Finds the only human player who would remain after another player leaves.
     *
     * @author sagarip
     */
    private Player findOnlyRemainingHuman(String leavingUsername) {
        for (Player player : gameController.getPlayers()) {
            if (!player.isBot() && !player.getName().equals(leavingUsername)) {
                return player;
            }
        }

        return null;
    }

    /**
     * Changes a human player into a bot and gives that player an automatic move strategy.
     *
     * @author sagarip
     */
    private void replacePlayerWithBot(Player player) {
        String botName = nextBotName();

        player.setName(botName);
        player.setBot(true);
        player.setBotStrategy(new EasyBot());
    }

    /**
     * Creates the next bot name that is not already used in this session.
     *
     * @author sagarip
     */
    private String nextBotName() {
        int number = 1;

        while (playerNames.contains("Bot " + number)) {
            number++;
        }

        return "Bot " + number;
    }

    /**
     * Updates the player name list after a human player has become a bot.
     *
     * @author sagarip
     */
    private void replacePlayerName(String oldName, String newName) {
        for (int i = 0; i < playerNames.size(); i++) {
            if (playerNames.get(i).equals(oldName)) {
                playerNames.set(i, newName);
                return;
            }
        }
    }

    /**
     * Decides whether the next turn belongs to a human or a bot and starts the correct timer.
     *
     * @author sagarip
     */
    private void scheduleBotTurnsIfNeeded() {
        if (!"RUNNING".equals(status) || gameController.isGameOver()) {
            if (gameController.isGameOver()) {
                markFinished();
            }
            return;
        }

        if (!gameController.getCurrentPlayer().isBot()) {
            resetTurnTimer();
            return;
        }

        if (turnTimerFuture != null) {
            turnTimerFuture.cancel(false);
            turnTimerFuture = null;
        }

        if (botTurnFuture != null && !botTurnFuture.isDone()) {
            return;
        }

        botTurnFuture = timerExecutor.schedule(this::executeScheduledBotTurn,
                BOT_MOVE_DELAY_MS, TimeUnit.MILLISECONDS);
    }

    /**
     * Executes one delayed bot turn and then prepares the next turn in the session.
     *
     * @author sagarip
     */
    private synchronized void executeScheduledBotTurn() {
        botTurnFuture = null;

        if (!"RUNNING".equals(status) || gameController.isGameOver()) {
            if (gameController.isGameOver()) {
                markFinished();
            }
            return;
        }

        if (!gameController.getCurrentPlayer().isBot()) {
            resetTurnTimer();
            return;
        }

        gameController.executeBotTurn();

        if (gameController.isGameOver()) {
            markFinished();
            return;
        }

        scheduleBotTurnsIfNeeded();
    }

    /**
     * Sets the session status to FINISHED and returns the lobby to WAITING
     * so the round transition screen does not auto-skip.
     *
     * @author sagarip
     */
    private void markFinished() {
        this.status = "FINISHED";
        if (this.lobbyId != null) {
            Lobby lobby = GameSessionManager.getAdmin().getLobby(this.lobbyId);
            if (lobby != null) {
                lobby.setStatus("WAITING");
            }
        }
    }
}