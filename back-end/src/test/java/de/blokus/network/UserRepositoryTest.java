package de.blokus.network;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import de.blokus.shared.User;
import de.blokus.network.utils.SecurityUtils;
import java.util.List;
import de.blokus.network.server.UserRepository;

/**
 * Tests the UserRepository CRUD operations and preference updates
 * against the live Turso database.
 *
 * @author sdyulger
 */
class UserRepositoryTest {

    private final UserRepository repository = UserRepository.getDatabaseInstance();

    private static final String TEST_USERNAME = "test_repo_junit";
    private static final String TEST_PASSWORD_HASH = SecurityUtils.hashPassword("testPassword123");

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
     * Verifies that a new user can be added and is subsequently found by username.
     */
    @Test
    void testAddUser_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);

        boolean result = repository.addUser(user);

        assertTrue(result);
        assertNotNull(repository.findByUsername(TEST_USERNAME));
    }

    /**
     * Verifies that adding a duplicate username returns false.
     */
    @Test
    void testAddUser_duplicate() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);

        boolean result = repository.addUser(user);

        assertFalse(result);
    }

    /**
     * Verifies that findByUsername returns null for a username that does not exist.
     */
    @Test
    void testFindByUsername_notFound() throws Exception {
        User result = repository.findByUsername("nonexistent_user_xyz_junit");

        assertNull(result);
    }

    /**
     * Verifies that a user can be deleted and is no longer found afterwards.
     */
    @Test
    void testDeleteUser_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
        int userId = repository.findByUsername(TEST_USERNAME).getPlayerID();

        boolean deleted = repository.deleteUser(userId);

        assertTrue(deleted);
        assertNull(repository.findByUsername(TEST_USERNAME));
    }

    /**
     * Verifies that findByUsername returns a user with the correct username and password hash.
     */
    @Test
    void testFindByUsername_returnsCorrectData() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);

        User found = repository.findByUsername(TEST_USERNAME);

        assertNotNull(found);
        assertEquals(TEST_USERNAME, found.getUsername());
        assertEquals(TEST_PASSWORD_HASH, found.getPasswordHash());
    }

    /**
     * Verifies that incrementWins increases the all-time win count by exactly one.
     */
    @Test
    void testIncrementWins_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
        int userId = repository.findByUsername(TEST_USERNAME).getPlayerID();
        int winsBefore = repository.getUserPreferencesById(userId).getAllTimeWins();

        repository.incrementWins(userId);

        int winsAfter = repository.getUserPreferencesById(userId).getAllTimeWins();
        assertEquals(winsBefore + 1, winsAfter);
    }

    /**
     * Verifies that updateAvatarIndex stores the new avatar index in the database.
     */
    @Test
    void testUpdateAvatarIndex_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
        int userId = repository.findByUsername(TEST_USERNAME).getPlayerID();

        boolean result = repository.updateAvatarIndex(userId, 3);

        assertTrue(result);
        assertEquals(3, repository.getUserPreferencesById(userId).getAvatarIndex());
    }

    /**
     * Verifies that updateThemeIndex stores the new theme index in the database.
     */
    @Test
    void testUpdateThemeIndex_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
        int userId = repository.findByUsername(TEST_USERNAME).getPlayerID();

        boolean result = repository.updateThemeIndex(userId, 2);

        assertTrue(result);
        assertEquals(2, repository.getUserPreferencesById(userId).getThemeIndex());
    }

    /**
     * Verifies that getLeaderboard returns a non-null list with at most the requested limit.
     */
    @Test
    void testGetLeaderboard_returnsNonEmptyList() throws Exception {
        List<User> leaderboard = repository.getLeaderboard(5);
        assertNotNull(leaderboard);
        assertTrue(leaderboard.size() <= 5);
    }
}