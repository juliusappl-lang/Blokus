package de.blokus.game;

import de.blokus.ai.BlokusBot;
import java.util.List;
import java.util.ArrayList;
import de.blokus.exceptions.IllegalIdException;

public class Player implements Comparable<Player> {
    private String name;
    private int score; 
    private PlayerColor color;
    private boolean isBot;
    private boolean firstMove;
    private int remainingPieces;
    private Piece lastPiecePlaced; 
    private BlokusBot botStrategy;
    private List <Piece> playerPieceList = new ArrayList<Piece>();  
    private int avatarIndex; 
    private int themeIndex;
    private int wins;
    private Integer playerId;

    /**
     * Creates a player with a name, color and bot flag, then initializes the default game values.
     * @author sestreit
     * @author sagarip
     */
    public Player(String name, PlayerColor color, boolean isBot){
        this.name = name; 
        this.color = color; 
        this.score  = 0; 
        this.isBot = isBot; 
        this.firstMove = true;
        this.remainingPieces = 0; 
        this.avatarIndex = 1;
        this.themeIndex = 1;  
        this.wins = 0;
        this.playerId = null;
    }
    
    // @author sagarip
    // Returns the name shown for this player.
    public String getName() {
        return name;
    }

    // @author sagarip
    // Returns the player's current score.
    public int getScore() {
        return score;
    }

    // @author sagarip
    // Returns the color assigned to this player.
    public PlayerColor getColor() {
        return color;
    }

    // @author sagarip
    // Returns all pieces that belong to this player.
    public List<Piece> getPlayerPieceList() {
        return playerPieceList;
    }

    // @author sagarip
    // Returns how many pieces this player still has left.
    public int getNumberOfRemainingPieces() {
        return remainingPieces;
    }
    
    // @author sagarip
    // Returns the piece this player placed most recently.
    public Piece getLastPiecePlaced() {
        return lastPiecePlaced;
    }

    /**
     * @author sestreit
     */
    public BlokusBot getBotStrategy(){
        return this.botStrategy;
    }

    // @author sagarip
    // Builds a new list containing only the pieces that the player has not placed yet.
    public List<Piece> getUnplacedPlayerPieceList() {
        List <Piece> unplacedPieceList = new ArrayList<Piece>();   
        for(int i = 0; i<playerPieceList.size(); i++){
            if(!playerPieceList.get(i).isPlaced()){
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

    // @author sagarip
    // Tells whether this player is controlled by a bot.
    public boolean isBot() {
        return isBot;
    }
    
    // @author sagarip
    // Tells whether this player still has their first move open.
    public boolean isFirstMove() {
        return firstMove;
    }

    // @author sagarip
    // Stores how many pieces this player still has left.
    public void setNumberOfRemainingPieces(int number){
        this.remainingPieces = number; 
    }

    // @author sagarip
    // Adds one piece to the player's personal piece collection.
    public void addPieces(Piece piece) {
        playerPieceList.add(piece); 
    }

    // @author sagarip
    // Updates the player's current score.
    public void setScore(int score) {
        this.score = score;
    }

    // @author sagarip
    // Increases the player's current score by the given amount.
    public void addScore(int points) {
        this.score += points;
    }

    // @author sagarip
    // Updates whether the player is still on their first move.
    public void setFirstMove(boolean firstMove) {
        this.firstMove = firstMove;
    }

    // @author sagarip
    // Stores the piece that was placed most recently.
    public void setLastPiecePlaced(Piece lastPiecePlaced) {
        this.lastPiecePlaced = lastPiecePlaced;
    }

    // @author sagarip
    // Compares players by score so they can be sorted in natural score order.
    @Override
    public int compareTo(Player o) {
        return Integer.compare(this.score, o.score);
    }

    // @author sestreit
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

    // @author sestreit
    // Assigns the player id exactly once; throws IllegalIdExeption if an id is
    // already set, so the player's identity cannot be silently overwritten.
    public void setPlayerId(Integer playerId) {
        if(this.playerId != null) {
            throw new IllegalIdException("PlayerId wurde bereits vergeben!");
        }
        this.playerId = playerId;
    }

    /**
     * @author sestreit
     */
    public void addWin(int win) {
        this.wins += win;
    }
    // @author sagarip
    // Updates the display name of this player.
    public void setName(String name) {
        this.name = name;
    }
     // @author sagarip
    // Switches this player between human and bot control.
    public void setBot(boolean bot) {
        this.isBot = bot;
    }

}
