package de.blokus.game;

import de.blokus.ai.BlokusBot;
import java.util.List;
import java.util.ArrayList;
import de.blokus.exceptions.IllegalIdException;

/**
 * Represents one player in a Blokus game, holding their pieces, score and identity.
 *
 * @author sagarip
 * @author sestreit
 */
public class Player implements Comparable<Player> {
    private String name;
    private int score;
    private PlayerColor color;
    private boolean isBot;
    private boolean firstMove;
    private int remainingPieces;
    private Piece lastPiecePlaced;
    private BlokusBot botStrategy;
    private List<Piece> playerPieceList = new ArrayList<Piece>();
    private int avatarIndex;
    private int themeIndex;
    private int wins;
    private Integer playerId;

    /**
     * Creates a player with a name, color and bot flag, then initializes the default game values.
     *
     * @author sestreit
     * @author sagarip
     */
    public Player(String name, PlayerColor color, boolean isBot) {
        this.name = name;
        this.color = color;
        this.score = 0;
        this.isBot = isBot;
        this.firstMove = true;
        this.remainingPieces = 0;
        this.avatarIndex = 1;
        this.themeIndex = 1;
        this.wins = 0;
        this.playerId = null;
    }

    /**
     * @author sagarip
     */
    public String getName() {
        return name;
    }

    /**
     * @author sagarip
     */
    public int getScore() {
        return score;
    }

    /**
     * @author sagarip
     */
    public PlayerColor getColor() {
        return color;
    }

    /**
     * @author sagarip
     */
    public List<Piece> getPlayerPieceList() {
        return playerPieceList;
    }

    /**
     * @author sagarip
     */
    public int getNumberOfRemainingPieces() {
        return remainingPieces;
    }

    /**
     * @author sagarip
     */
    public Piece getLastPiecePlaced() {
        return lastPiecePlaced;
    }

    /**
     * @author sestreit
     */
    public BlokusBot getBotStrategy() {
        return this.botStrategy;
    }

    /**
     * Builds a new list containing only the pieces that the player has not placed yet.
     *
     * @author sagarip
     */
    public List<Piece> getUnplacedPlayerPieceList() {
        List<Piece> unplacedPieceList = new ArrayList<Piece>();
        for (int i = 0; i < playerPieceList.size(); i++) {
            if (!playerPieceList.get(i).isPlaced()) {
                unplacedPieceList.add(playerPieceList.get(i));
            }
        }
        return unplacedPieceList;
    }

    /**
     * @author sestreit
     */
    public int getAvatarIndex() {
        return avatarIndex;
    }

    /**
     * @author sestreit
     */
    public int getThemeIndex() {
        return themeIndex;
    }

    /**
     * @author sestreit
     */
    public int getWins() {
        return wins;
    }

    /**
     * @author sestreit
     */
    public Integer getPlayerId() {
        return playerId;
    }

    /**
     * @author sagarip
     */
    public boolean isBot() {
        return isBot;
    }

    /**
     * @author sagarip
     */
    public boolean isFirstMove() {
        return firstMove;
    }

    /**
     * @author sagarip
     */
    public void setNumberOfRemainingPieces(int number) {
        this.remainingPieces = number;
    }

    /**
     * Adds one piece to the player's personal piece collection.
     *
     * @author sagarip
     */
    public void addPieces(Piece piece) {
        playerPieceList.add(piece);
    }

    /**
     * @author sagarip
     */
    public void setScore(int score) {
        this.score = score;
    }

    /**
     * Increases the player's current score by the given amount.
     *
     * @author sagarip
     */
    public void addScore(int points) {
        this.score += points;
    }

    /**
     * @author sagarip
     */
    public void setFirstMove(boolean firstMove) {
        this.firstMove = firstMove;
    }

    /**
     * @author sagarip
     */
    public void setLastPiecePlaced(Piece lastPiecePlaced) {
        this.lastPiecePlaced = lastPiecePlaced;
    }

    /**
     * Compares players by score so they can be sorted in natural score order.
     *
     * @author sagarip
     */
    @Override
    public int compareTo(Player o) {
        return Integer.compare(this.score, o.score);
    }

    /**
     * @author sestreit
     */
    public void setBotStrategy(BlokusBot strategy) {
        this.botStrategy = strategy;
    }

    /**
     * @author sestreit
     */
    public void setAvatarIndex(int avatarIndex) {
        this.avatarIndex = avatarIndex;
    }

    /**
     * @author sestreit
     */
    public void setThemeIndex(int themeIndex) {
        this.themeIndex = themeIndex;
    }

    /**
     * @author sestreit
     */
    public void setWins(int wins) {
        this.wins = wins;
    }

    /**
     * Assigns the player id exactly once. Throws IllegalIdException if an id is
     * already set so the player's identity cannot be silently overwritten.
     *
     * @author sestreit
     */
    public void setPlayerId(Integer playerId) {
        if (this.playerId != null) {
            throw new IllegalIdException("PlayerId wurde bereits vergeben!");
        }
        this.playerId = playerId;
    }

    /**
     * Increases the player's win count by the given amount.
     *
     * @author sestreit
     */
    public void addWin(int win) {
        this.wins += win;
    }

    /**
     * @author sagarip
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @author sagarip
     */
    public void setBot(boolean bot) {
        this.isBot = bot;
    }
}