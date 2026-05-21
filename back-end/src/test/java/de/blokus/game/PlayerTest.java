package de.blokus.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.blokus.ai.EasyBot;
import de.blokus.exceptions.IllegalIdException;

/**
 * Tests the Player construction, piece management, score tracking and identity logic.
 *
 * @author sestreit
 */
class PlayerTest {

    private Player player;
    private Piece piece1;
    private Piece piece2;

    /**
     * Creates a human blue player and two pieces before each test.
     */
    @BeforeEach
    void setUp() {
        player = new Player("Alice", PlayerColor.BLUE, false);
        piece1 = new Piece(Shape.createOnePieceSquare(), PlayerColor.BLUE);
        piece2 = new Piece(Shape.createTwoPieceLine(), PlayerColor.BLUE);
    }

    /**
     * Verifies that the constructor sets all default field values correctly.
     */
    @Test
    void testConstructorInitializesDefaults() {
        assertEquals("Alice", player.getName());
        assertEquals(PlayerColor.BLUE, player.getColor());
        assertFalse(player.isBot());
        assertTrue(player.isFirstMove());
        assertEquals(0, player.getScore());
        assertEquals(0, player.getNumberOfRemainingPieces());
        assertTrue(player.getPlayerPieceList().isEmpty());
        assertNull(player.getLastPiecePlaced());
        assertNull(player.getBotStrategy());
        assertNull(player.getPlayerId());
    }

    /**
     * Verifies that addPieces appends pieces to the player's piece list in order.
     */
    @Test
    void testAddPiecesAppendsToPieceList() {
        player.addPieces(piece1);
        player.addPieces(piece2);

        assertEquals(2, player.getPlayerPieceList().size());
        assertSame(piece1, player.getPlayerPieceList().get(0));
        assertSame(piece2, player.getPlayerPieceList().get(1));
    }

    /**
     * Verifies that getUnplacedPlayerPieceList excludes already-placed pieces.
     */
    @Test
    void testGetUnplacedPlayerPieceListFiltersPlacedPieces() {
        player.addPieces(piece1);
        player.addPieces(piece2);
        piece1.setPlaced(true);

        assertEquals(1, player.getUnplacedPlayerPieceList().size());
        assertSame(piece2, player.getUnplacedPlayerPieceList().get(0));
    }

    /**
     * Verifies that setScore and addScore update the score correctly.
     */
    @Test
    void testSetAndAddScore() {
        player.setScore(10);
        assertEquals(10, player.getScore());

        player.addScore(5);
        assertEquals(15, player.getScore());
    }

    /**
     * Verifies that setFirstMove updates the first-move flag.
     */
    @Test
    void testSetFirstMoveUpdatesFlag() {
        player.setFirstMove(false);
        assertFalse(player.isFirstMove());
    }

    /**
     * Verifies that setLastPiecePlaced stores the correct piece reference.
     */
    @Test
    void testSetLastPiecePlaced() {
        player.setLastPiecePlaced(piece1);
        assertSame(piece1, player.getLastPiecePlaced());
    }

    /**
     * Verifies that setBotStrategy stores the correct strategy reference.
     */
    @Test
    void testSetBotStrategy() {
        EasyBot bot = new EasyBot();
        player.setBotStrategy(bot);

        assertSame(bot, player.getBotStrategy());
    }

    /**
     * Verifies that compareTo orders players by score ascending.
     */
    @Test
    void testCompareToOrdersByScoreAscending() {
        Player low = new Player("Low", PlayerColor.BLUE, false);
        Player high = new Player("High", PlayerColor.RED, false);
        low.setScore(2);
        high.setScore(8);

        assertTrue(low.compareTo(high) < 0);
        assertTrue(high.compareTo(low) > 0);
        assertEquals(0, low.compareTo(low));
    }

    /**
     * Verifies that setPlayerId stores the id when called for the first time.
     */
    @Test
    void testSetPlayerIdOnceWorks() {
        player.setPlayerId(42);

        assertEquals(42, player.getPlayerId());
    }

    /**
     * Verifies that calling setPlayerId a second time throws IllegalIdException.
     */
    @Test
    void testSetPlayerIdTwiceThrows() {
        player.setPlayerId(42);

        assertThrows(IllegalIdException.class,
                () -> player.setPlayerId(43));
    }

    /**
     * Verifies that addWin correctly accumulates win counts across multiple calls.
     */
    @Test
    void testAddWinIncrements() {
        player.addWin(1);
        player.addWin(2);

        assertEquals(3, player.getWins());
    }

    /**
     * Verifies that setName and setBot update the player's name and bot flag.
     */
    @Test
    void testSetNameAndSetBot() {
        player.setName("Bob");
        player.setBot(true);

        assertEquals("Bob", player.getName());
        assertTrue(player.isBot());
    }

    /**
     * Verifies that setAvatarIndex and setThemeIndex store the correct values.
     */
    @Test
    void testSetAvatarAndThemeIndex() {
        player.setAvatarIndex(5);
        player.setThemeIndex(2);

        assertEquals(5, player.getAvatarIndex());
        assertEquals(2, player.getThemeIndex());
    }
}