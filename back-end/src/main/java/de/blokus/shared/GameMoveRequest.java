package de.blokus.shared;

import java.util.ArrayList;
import java.util.List;

/**
 * Carries one move request from the frontend to the backend game session.
 *
 * @author sagarip
 */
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

    /**
     * @author sagarip
     */
    public GameMoveRequest() {
    }

    /**
     * @author sagarip
     */
    public String getUsername() {
        return username;
    }

    /**
     * @author sagarip
     */
    public String getPieceId() {
        return pieceId;
    }

    /**
     * @author sagarip
     */
    public int getAnchorRow() {
        return anchorRow;
    }

    /**
     * @author sagarip
     */
    public int getAnchorCol() {
        return anchorCol;
    }

    /**
     * @author sagarip
     */
    public int getRow() {
        return row;
    }

    /**
     * @author sagarip
     */
    public int getCol() {
        return col;
    }

    /**
     * @author sagarip
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * @author sagarip
     */
    public boolean isMirrored() {
        return mirrored;
    }

    /**
     * @author sagarip
     */
    public List<PlacedCell> getCells() {
        return cells;
    }

    /**
     * @author sagarip
     */
    public void setPieceId(String pieceId) {
        this.pieceId = pieceId;
    }

    /**
     * @author sagarip
     */
    public void setRow(int row) {
        this.row = row;
    }

    /**
     * @author sagarip
     */
    public void setCol(int col) {
        this.col = col;
    }

    /**
     * @author sagarip
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @author sagarip
     */
    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    /**
     * @author sagarip
     */
    public void setMirrored(boolean mirrored) {
        this.mirrored = mirrored;
    }

    /**
     * @author sagarip
     */
    public void setAnchorRow(int anchorRow) {
        this.anchorRow = anchorRow;
    }

    /**
     * @author sagarip
     */
    public void setAnchorCol(int anchorCol) {
        this.anchorCol = anchorCol;
    }

    /**
     * @author sagarip
     */
    public void setCells(List<PlacedCell> cells) {
        this.cells = cells;
    }
}