package de.blokus.game;
//@author sagarip
// whole class is by sagarip implemented. 
// Only setter und getter plus one contructor

import de.blokus.ai.BlokusBot;
import java.util.List;
import java.util.ArrayList;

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

    public Player(String name, PlayerColor color, boolean isBot){
        this.name = name; 
        this.color = color; 
        this.score  = 0; 
        this.isBot = isBot; 
        this.firstMove = true;
        this.remainingPieces = 0; 

    }
    
    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public PlayerColor getColor() {
        return color;
    }

    public List<Piece> getPlayerPieceList() {
        return playerPieceList;
    }

    public int getNumberOfRemainingPieces() {
        return remainingPieces;
    }

    public Piece getLastPiecePlaced() {
        return lastPiecePlaced;
    }
    
    public List<Piece> getUnplacedPlayerPieceList() {
        List <Piece> unplacedPieceList = new ArrayList<Piece>();   
        for(int i = 0; i<playerPieceList.size(); i++){
            if(!playerPieceList.get(i).isPlaced()){
                unplacedPieceList.add(playerPieceList.get(i)); 
            }
        }
        return unplacedPieceList;
        
    }

     public boolean isBot() {
        return isBot;
    }
    
    public boolean isFirstMove() {
        return firstMove;
    }

    public void setNumberOfRemainingPieces(int number){
        this.remainingPieces = number; 
    }

    public void addPieces(Piece piece) {
        playerPieceList.add(piece); 
    }

     public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int points) {
        this.score += points;
    }

    public void setFirstMove(boolean firstMove) {
        this.firstMove = firstMove;
    }

    public void setLastPiecePlaced(Piece lastPiecePlaced) {
        this.lastPiecePlaced = lastPiecePlaced;
    }

    @Override
    public int compareTo(Player o) {
        return Integer.compare(this.score, o.score);
    }

    //@author sestreit
    public void setBotStrategy(BlokusBot strategy) {
        this.botStrategy = strategy;
    }

    //@author sestreit
    public BlokusBot getBotStrategy(){
        return this.botStrategy;
    }
}


