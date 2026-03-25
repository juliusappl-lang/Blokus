package de.blokus.game;

public class GameController {

    private Board board;
    private Player[] players;
    private int currentPlayer;//index of current player
    private boolean finished; //flag if game is over 

    public GameController(Board board, Player[] players) {
        this.board = board; 
        this.players = players; 
    }

    public void startGame() {
        board.initialize();
        currentPlayer = 0;
        finished = false;
    }

    public Board getBoard() {
        return board;
    }

    public Player[] getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        return players[currentPlayer];
    }

    public boolean isGameOver() {
        return finished; 
    }

    private void checkGameOver() {
        for (Player player : players) {
            if (board.hasValidMovesLeft(player)) {
                return;
            }
        }

        finished = true;
    }
    

    public void resetGame() {
        board.initialize();
        currentPlayer = 0;
        finished = false;

        for (Player player : players) {
            player.setFirstMove(true);

            for (Piece piece : player.getPlayerPieceList()) {
                piece.setPlaced(false);
            }
        }
    }

    //public boolean makeMove(Piece piece, int x, int y) {}
    //private void nextPlayer() {}
    
}
