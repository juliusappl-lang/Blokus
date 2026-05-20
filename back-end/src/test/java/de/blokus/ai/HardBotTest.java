/**
 * @author sestreit
 */
package de.blokus.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.game.ClassicBoard;
import de.blokus.game.Piece;
import de.blokus.game.Player;
import de.blokus.game.PlayerColor;
import de.blokus.game.Shape;

class HardBotTest {

    private HardBot bot;
    private ClassicBoard board;
    private Player bluePlayer;

    @BeforeEach
    void setUp() {
        bot = new HardBot();
        board = new ClassicBoard();
        board.initialize();

        bluePlayer = new Player("Blue", PlayerColor.BLUE, false);
        bluePlayer.addPieces(new Piece(Shape.createOnePieceSquare(), PlayerColor.BLUE));
        bluePlayer.addPieces(new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE));
        bluePlayer.addPieces(new Piece(Shape.createFourPieceLine(), PlayerColor.BLUE));
        bluePlayer.setFirstMove(true);
    }

    @Test
    void testFindNextMoveReturnsMove() {
        Move move = bot.findNextMove(bluePlayer, board);

        assertNotNull(move);
        assertNotNull(move.getPiece());
        assertNotNull(move.getShape());
    }

    @Test
    void testFindNextMoveIsInsideBoard() {
        Move move = bot.findNextMove(bluePlayer, board);

        assertNotNull(move);
        assertTrue(move.getX() >= 0 && move.getX() < board.getWidth());
        assertTrue(move.getY() >= 0 && move.getY() < board.getHeight());
    }

    @Test
    void testFindNextMoveReturnsNullForEmptyPlayer() {
        Player empty = new Player("Empty", PlayerColor.BLUE, false);
        empty.setFirstMove(true);

        assertNull(bot.findNextMove(empty, board));
    }

    @Test
    void testFindNextMoveFirstMovePicksValidStartingPiece() {
        Move move = bot.findNextMove(bluePlayer, board);

        assertNotNull(move);
        assertTrue(move.getX() == 0 || move.getY() == 0);
        assertTrue(bluePlayer.getUnplacedPlayerPieceList().contains(move.getPiece()));
    }
}
