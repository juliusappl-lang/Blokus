package de.blokus.game;

public class Board {
    private final int size;
    private final int[][] board;

    public Board(int size) {
        this.size = size;
        this.board = new int[size][size];
    }

    public int getSize() {
        return size;
    }

    public int getCell(int x, int y) {
        return board[y][x];
    }

    public void setCell(int x, int y, int value) {
        board[y][x] = value;
    }
}
