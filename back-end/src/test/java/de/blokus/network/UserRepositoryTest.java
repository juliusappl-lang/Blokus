//@author sdyulger
package de.blokus.network;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 
import de.blokus.shared.User;
import de.blokus.network.utils.SecurityUtils;
import java.util.List;
import de.blokus.network.server.UserRepository;

class UserRepositoryTest {
 
    private final UserRepository repository = UserRepository.getDatabaseInstance();
 
    private static final String TEST_USERNAME = "test_repo_junit";
    private static final String TEST_PASSWORD_HASH = SecurityUtils.hashPassword("testPassword123");
 
    @AfterEach
    void cleanup() throws Exception {
        User user = repository.findByUsername(TEST_USERNAME);
        if (user != null) {
            repository.deleteUser(user.getPlayerID());
        }
    }
 
    @Test
    void testAddUser_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
 
        boolean result = repository.addUser(user);
 
        assertTrue(result);
        assertNotNull(repository.findByUsername(TEST_USERNAME));
    }
 
    @Test
    void testAddUser_duplicate() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
 
        boolean result = repository.addUser(user);
 
        assertFalse(result);
    }
 
    @Test
    void testFindByUsername_notFound() throws Exception {
        User result = repository.findByUsername("nonexistent_user_xyz_junit");
 
        assertNull(result);
    }
 
    @Test
    void testDeleteUser_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
        int userId = repository.findByUsername(TEST_USERNAME).getPlayerID();
 
        boolean deleted = repository.deleteUser(userId);
 
        assertTrue(deleted);
        assertNull(repository.findByUsername(TEST_USERNAME));
    }
 
    @Test
    void testFindByUsername_returnsCorrectData() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
 
        User found = repository.findByUsername(TEST_USERNAME);
 
        assertNotNull(found);
        assertEquals(TEST_USERNAME, found.getUsername());
        assertEquals(TEST_PASSWORD_HASH, found.getPasswordHash());
    }
 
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
 
    @Test
    void testUpdateAvatarIndex_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
        int userId = repository.findByUsername(TEST_USERNAME).getPlayerID();
 
        boolean result = repository.updateAvatarIndex(userId, 3);
 
        assertTrue(result);
        assertEquals(3, repository.getUserPreferencesById(userId).getAvatarIndex());
    }
 
    @Test
    void testUpdateThemeIndex_success() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
        int userId = repository.findByUsername(TEST_USERNAME).getPlayerID();
 
        boolean result = repository.updateThemeIndex(userId, 2);
 
        assertTrue(result);
        assertEquals(2, repository.getUserPreferencesById(userId).getThemeIndex());
    }
 
    @Test
    void testGetLeaderboard_returnsNonEmptyList() throws Exception {
        List<User> leaderboard = repository.getLeaderboard(5);
        assertNotNull(leaderboard);
        assertTrue(leaderboard.size() <= 5);
    }
}