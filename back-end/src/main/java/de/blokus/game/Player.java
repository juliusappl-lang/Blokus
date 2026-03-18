package de.blokus.game;
//@author sagarip

import java.util.List;
import java.util.ArrayList;

public class Player {
    private String name;
    private int score; 
    private PlayerColor color;
    private boolean isBot;
    private boolean firstMove;
    private int remainingPieces;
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

    public void setScore(int score) {
        this.score = score;
    }

    public PlayerColor getColor() {
        return color;
    }

     public boolean isBot() {
        return isBot;
    }
    
    public boolean isFirstMove() {
        return firstMove;
    }

    public void setFirstMove(boolean firstMove) {
        this.firstMove = firstMove;
    }
    public void setNumberOfRemainingPieces(int number){
        this.remainingPieces = number; 
    }
    public int getNumberOfRemainingPieces() {
        return remainingPieces;
    }
    public void addPieces(Piece piece) {
        playerPieceList.add(piece); 
    }

    public List<Piece> getPlayerPieceList() {
        return playerPieceList;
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
    
}


