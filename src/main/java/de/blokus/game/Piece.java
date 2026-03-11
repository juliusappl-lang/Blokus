package de.blokus.game;
//@author sagarip
public class Piece {
    private int size; 
    private int width, height;  
    private PlayerColor color; 
    private boolean isPlaced; 


    //1x1 Pieces for now 
    public Piece(int width, int height, PlayerColor color){
        this.size = 1; 
        this.width = width; 
        this.height = height; 
        this.color = color;
        this.isPlaced = false; 
         
    }

    public int getWidth() {
        return width;
    }
    public void setWidth(int width) {
        this.width = width;
    }
    public int getHeight() {
        return height;
    }
    public void setHeight(int height) {
        this.height = height;
    }

    public boolean isPlaced() {
        return isPlaced;
    }

    public void setPlaced(boolean isPlaced) {
        this.isPlaced = isPlaced;
    }


}
