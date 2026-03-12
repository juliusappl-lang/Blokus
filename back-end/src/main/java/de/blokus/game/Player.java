package de.blokus.game;
//@author

public class Player {
    private String name;
    private int score; 
    private PlayerColor color;
    private boolean isBot;
    private boolean firstMove; 

     public Player(String name, PlayerColor color, boolean isBot){
        this.name = name; 
        this.color = color; 
        this.score  = 0; 
        this.firstMove = true; 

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
    
}


