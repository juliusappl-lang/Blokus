package de.blokus.game;

import java.util.Map;

import de.blokus.modes.BlokusMode;

public class DuoBoard implements Board {

    private int sizeX = 14; 
    private int sizeY = 14; 
    private PlayerColor[][] board;
    private Player[] players;
    public static final int NUMBER_OF_PIECES = 21; 

    //@auhtor sagarip
    // Idea : Every board should give the players their pieces, one Map with all the different shapes
    public DuoBoard(String namePlayer1,boolean player1Bot, String namePlayer2,boolean player2Bot) {
        this.board = new PlayerColor[14][14];
        this.players = new Player[2];
        this.players[0] = new Player(namePlayer1, PlayerColor.BLUE,player1Bot);
        this.players[1] = new Player(namePlayer2, PlayerColor.YELLOW,player2Bot); 
        Map<Integer,Shape> pieceMap = Piece.pieceMap(); 
        for (int i = 0; i < 2; i++) {
            this.players[i].setRemainingPieces(NUMBER_OF_PIECES); 
            for(int j = 1; j<=NUMBER_OF_PIECES; j++) {
                Piece piece = new Piece(pieceMap.get(j), players[i].getColor()); 
                this.players[i].addPieces(piece); 
            }
            
        } 
    }

    @Override
    public void initialize() {
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                board[i][j] = null; 
            }
        }
    }
    //@author sagarip
    //checks if the move is valid and places the piece
    public void move(Piece piece, int x, int y, Player player) {
        if(isValidMove(piece, x, y, player)) {
            this.placePiece(piece, x, y, player); 
            player.setRemainingPieces(player.getRemainingPieces() - 1);
        }
    }

    @Override
    //@author sagarip
    /* validates the move depending on placing.
    Checks if the piece is beyond the border of the board, if it's the first move 
    and if the piece is rigthfully placed regarding other placed pieces
    blue player = black player (Rule Book pdf) , yellow = white */

    public boolean isValidMove(Piece piece, int x, int y, Player player) {    
     /*   if(player.isFirstMove()) {
            if (player.getColor() == PlayerColor.BLUE) { 
                return x == 4 &&  y == 4; 
            } else {
                return x == 10 && y == 10;
            }
        }else{
            
        }*/
       return true; 
    }

    public boolean freePlace(int x, int y) {
        return board[x][y] == null && isInsideBounds(x, y); 
    }
    //@author sagarip
    // method places the piece and marks it as placed
    @Override
    public void placePiece(Piece piece, int x, int y, Player player) {
       this.board[x][y] = player.getColor(); 
       piece.setPlaced(true); 

    }


    @Override
    public PlayerColor getOccupant(int x, int y) {
        return board[x][y]; 
    }

    @Override
    public boolean isInsideBounds(int x, int y) {
        return x >= 0 && x < sizeX && y >= 0 && y < sizeY;
    }

    @Override
    public boolean hasValidMovesLeft(Player player) {
        return true; //Placeholder
    }

    @Override
    public BlokusMode getMode() {
        return BlokusMode.Duo; 
    }

    @Override
    public void reset() {
        initialize();
    }

    @Override
    public int getWidth() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getWidth'");
    }

    @Override
    public int getHeight() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getHeight'");
    }
}
