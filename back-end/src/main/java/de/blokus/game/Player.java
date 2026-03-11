//@author sagarip
//Player (name, color, score, bot or not), number of remaining stones -> for the score!!!
public class Player {

    private String name;
    private int score; 
    private PlayerColor color;
    private boolean isBot;
    private int stones; 
    private boolean firstMove; 

    public Player(String name, PlayerColor color, boolean isBot){
        this.name = name; 
        this.color = color; 
        this.score  = 0; 
        this.stones = 0; 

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
     public void setStones(int stones) {
        this.stones = stones;
    }

     public int getStones() {
        return stones;
    }
    public boolean isFirstMove() {
        return firstMove;
    }

    public void setFirstMove(boolean firstMove) {
        this.firstMove = firstMove;
    }

    
}
