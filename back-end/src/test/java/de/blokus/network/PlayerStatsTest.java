package de.blokus.network;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.network.server.UserRepository;
import de.blokus.network.utils.SecurityUtils;
import de.blokus.shared.PlayerStats;
import de.blokus.shared.User;

/**
 * Tests the win increment and win count retrieval logic of PlayerStats
 * against the live Turso database.
 *
 * @author sdyulger
 */
class PlayerStatsTest {

    private final PlayerStats stats = PlayerStats.getInstance();
    private final UserRepository repository = UserRepository.getDatabaseInstance();

    private static final String TEST_USERNAME = "test_playerstats_junit";
    private static final String TEST_PASSWORD_HASH = SecurityUtils.hashPassword("testPassword123");

    /**
     * Inserts a fresh test user into the database before each test.
     */
    @BeforeEach
    void setup() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
    }

    /**
     * Deletes the test user from the database after each test to keep it clean.
     */
    @AfterEach
    void cleanup() throws Exception {
        User user = repository.findByUsername(TEST_USERNAME);
        if (user != null) {
            repository.deleteUser(user.getPlayerID());
        }
    }

    /**
     * Verifies that incrementWins increases the win count by exactly one.
     */
    @Test
    void testIncrementWins_success() throws Exception {
        int winsBefore = stats.getAllTimeWins(TEST_USERNAME);

        stats.incrementWins(TEST_USERNAME);

        int winsAfter = stats.getAllTimeWins(TEST_USERNAME);
        assertEquals(winsBefore + 1, winsAfter);
    }

    /**
     * Verifies that getAllTimeWins returns -1 for a username that does not exist.
     */
    @Test
    void testGetAllTimeWins_unknownUser() throws Exception {
        int result = stats.getAllTimeWins("nonexistent_user_xyz_junit");

        assertEquals(-1, result);
    }
}