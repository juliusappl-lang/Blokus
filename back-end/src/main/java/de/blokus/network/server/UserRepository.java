package de.blokus.network.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.blokus.shared.User;

/**
 * Provides all database operations for the users table and the active logins table.
 *
 * @author sdyulger
 */
public class UserRepository {

    private static final Logger LOG = Logger.getLogger(UserRepository.class.getName());

    private static UserRepository instance;

    /**
     * @author sdyulger
     */
    public static UserRepository getDatabaseInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    /**
     * Saves a new user record to the users table.
     *
     * @author sdyulger
     */
    public boolean addUser(User user) throws Exception {
        String sql = "INSERT INTO users("
                + "username, passwordHash, avatarIndex, themeIndex, allTimeWins)"
                + " VALUES(?,?,?,?,?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setInt(3, user.getAvatarIndex());
            pstmt.setInt(4, user.getThemeIndex());
            pstmt.setInt(5, user.getAllTimeWins());

            pstmt.execute();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to add user", e);
            return false;
        }
    }

    /**
     * Fetches a user and all their stats from the database by username.
     *
     * @author sdyulger
     */
    public User findByUsername(String username) throws Exception {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                    rs.getInt("playerID"),
                    rs.getString("username"),
                    rs.getString("passwordHash"),
                    rs.getInt("avatarIndex"),
                    rs.getInt("themeIndex"),
                    rs.getInt("allTimeWins")
                );
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to query user by username", e);
        }
        return null;
    }

    /**
     * Fetches only the avatar index, theme index and win count for a user by their player id.
     *
     * @author lohuber
     */
    public User getUserPreferencesById(int userId) throws Exception {
        String sql = "SELECT playerID, username, avatarIndex, themeIndex, allTimeWins "
                + "FROM users WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setPlayerID(rs.getInt("playerID"));
                user.setUsername(rs.getString("username"));
                user.setAvatarIndex(rs.getInt("avatarIndex"));
                user.setThemeIndex(rs.getInt("themeIndex"));
                user.setAllTimeWins(rs.getInt("allTimeWins"));
                return user;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to query user preferences", e);
        }
        return null;
    }

    /**
     * Updates the avatar index for a user.
     *
     * @author lohuber
     */
    public boolean updateAvatarIndex(int userId, int avatarIndex) throws Exception {
        String sql = "UPDATE users SET avatarIndex = ? WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, avatarIndex);
            pstmt.setInt(2, userId);

            pstmt.execute();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update avatar index", e);
            return false;
        }
    }

    /**
     * Updates the theme index for a user.
     *
     * @author lohuber
     */
    public boolean updateThemeIndex(int userId, int themeIndex) throws Exception {
        String sql = "UPDATE users SET themeIndex = ? WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, themeIndex);
            pstmt.setInt(2, userId);

            pstmt.execute();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update theme index", e);
            return false;
        }
    }

    /**
     * Deletes a user record from the database by player id.
     *
     * @author sdyulger
     */
    public boolean deleteUser(int id) throws Exception {
        String sql = "DELETE FROM users WHERE playerID = ?";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.execute();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to delete user", e);
            return false;
        }
    }

    /**
     * Marks a user as active only when no active login already exists for that username.
     *
     * @author sagarip
     */
    public boolean markAsLoggedIn(String username) {
        String normalized = username.trim().toLowerCase();

        String checkSql = "SELECT username FROM active_logins WHERE username = ?";
        String insertSql = "INSERT INTO active_logins(username, loginTime) VALUES(?, ?)";

        try (Connection conn = DatabaseManager.getConnection()) {

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, normalized);

                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    return false;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, normalized);
                insertStmt.setLong(2, System.currentTimeMillis());
                insertStmt.execute();
                return true;
            }

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Failed to mark user as logged in", e);
            return false;
        }
    }

    /**
     * Removes the active login entry so the user can sign in again later.
     *
     * @author sagarip
     */
    public void logout(String username) {
        String sql = "DELETE FROM active_logins WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim().toLowerCase());
            pstmt.execute();

            LOG.log(Level.INFO, "Active login removed for user: {0}", username);

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Failed to remove active login entry", e);
        }
    }

    /**
     * Updates the username for a user.
     *
     * @author sestreit
     */
    public boolean updateUsername(int userId, String newUsername) throws Exception {
        String sql = "UPDATE users SET username = ? WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newUsername);
            pstmt.setInt(2, userId);

            pstmt.execute();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update username", e);
            return false;
        }
    }

    /**
     * Updates the password hash for a user.
     *
     * @author sestreit
     */
    public boolean updatePassword(int userId, String newPasswordHash) throws Exception {
        String sql = "UPDATE users SET passwordHash = ? WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPasswordHash);
            pstmt.setInt(2, userId);

            pstmt.execute();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to update password", e);
            return false;
        }
    }

    /**
     * Returns the top players sorted by all-time wins descending, limited to the given count.
     *
     * @author sdyulger
     */
    public List<User> getLeaderboard(int limit) throws Exception {
        String sql = "SELECT playerID, username, avatarIndex, allTimeWins " +
                    "FROM users ORDER BY allTimeWins DESC LIMIT ?";

        List<User> leaderboard = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setPlayerID(rs.getInt("playerID"));
                user.setUsername(rs.getString("username"));
                user.setAvatarIndex(rs.getInt("avatarIndex"));
                user.setAllTimeWins(rs.getInt("allTimeWins"));
                leaderboard.add(user);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to fetch leaderboard", e);
        }
        return leaderboard;
    }

    /**
     * Increments the all-time win count by one for the given user id.
     *
     * @author sdyulger
     */
    public boolean incrementWins(int userId) throws Exception {
        String sql = "UPDATE users SET allTimeWins = COALESCE(allTimeWins, 0) + 1 "
                + "WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.execute();
            LOG.log(Level.FINE, "incrementWins executed for userId: {0}", userId);
            return true;

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to increment wins for userId " + userId, e);
            return false;
        }
    }
}