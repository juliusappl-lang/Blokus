//@author sdyulger
package de.blokus.network;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.network.server.UserRepository;
import de.blokus.network.utils.SecurityUtils;
import de.blokus.shared.PlayerStats;
import de.blokus.shared.User;

public class PlayerStatsTest {
    
    private final PlayerStats stats = PlayerStats.getInstance();
    private final UserRepository repository = UserRepository.getDatabaseInstance();
 
    private static final String TEST_USERNAME = "test_playerstats_junit";
    private static final String TEST_PASSWORD_HASH = SecurityUtils.hashPassword("testPassword123");
 
    @BeforeEach
    void setup() throws Exception {
        User user = new User(TEST_USERNAME, TEST_PASSWORD_HASH);
        repository.addUser(user);
    }
 
    @AfterEach
    void cleanup() throws Exception {
        User user = repository.findByUsername(TEST_USERNAME);
        if (user != null) {
            repository.deleteUser(user.getPlayerID());
        }
    }
 
    @Test
    void testIncrementWins_success() throws Exception {
        int winsBefore = stats.getAllTimeWins(TEST_USERNAME);
 
        stats.incrementWins(TEST_USERNAME);
 
        int winsAfter = stats.getAllTimeWins(TEST_USERNAME);
        assertEquals(winsBefore + 1, winsAfter);
    }
 
    @Test
    void testGetAllTimeWins_unknownUser() throws Exception {
        int result = stats.getAllTimeWins("nonexistent_user_xyz_junit");
 
        assertEquals(-1, result);
    }
}
