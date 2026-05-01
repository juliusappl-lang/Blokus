package de.blokus.shared;

//@author sagarip
//sagarip is auhtor of the whole class
public class GameMoveRequest {
    private String pieceId;
    private int row;
    private int col;
    private int rotation;

    public GameMoveRequest() {
    }

    public String getPieceId() {
        return pieceId;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getRotation() {
        return rotation;
    }

    public void setPieceId(String pieceId) {
        this.pieceId = pieceId;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public void setRotation(int rotation) {
        this.rotation = rotation;
    }
}
