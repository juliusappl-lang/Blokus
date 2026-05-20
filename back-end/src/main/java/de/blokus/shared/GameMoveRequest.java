package de.blokus.shared;

import java.util.ArrayList;
import java.util.List;

// @author sagarip
// Carries one move request from the frontend to the backend game session.
public class GameMoveRequest {
    private String username;
    private String pieceId;
    private int row;
    private int col;
    private int anchorRow;
    private int anchorCol;
    private List<PlacedCell> cells = new ArrayList<>();
    private int rotation;
    private boolean mirrored;

    // @author sagarip
    // Empty constructor required so incoming move JSON can be deserialized.
    public GameMoveRequest() {
    }

    public String getUsername() {
        return username;
    }

    public String getPieceId() {
        return pieceId;
    }

    public int getAnchorRow() {
        return anchorRow;
    }

    public int getAnchorCol() {
        return anchorCol;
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

    public boolean isMirrored() {
        return mirrored;
    }

    public List<PlacedCell> getCells() {
        return cells;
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

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    public void setMirrored(boolean mirrored) {
        this.mirrored = mirrored;
    }

    public void setAnchorRow(int anchorRow) {
        this.anchorRow = anchorRow;
    }

    public void setAnchorCol(int anchorCol) {
        this.anchorCol = anchorCol;
    }

    public void setCells(List<PlacedCell> cells) {
        this.cells = cells;
    }
}
