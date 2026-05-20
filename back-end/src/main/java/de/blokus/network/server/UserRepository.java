package de.blokus.network.server;

import de.blokus.shared.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// @author sdyulger
public class UserRepository {
    private static UserRepository instance;

    public static UserRepository getDatabaseInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    // Saves a user to the SQL table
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
            System.err.println("Database Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Fetches a user and all their stats from SQL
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
            e.printStackTrace();
        }
        return null;
    }

    // Fetches only avatar and theme preferences for a user by userId
    // author: lohuber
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
            e.printStackTrace();
        }
        return null;
    }

    // Updates avatar index for a user
    // author: lohuber
    public boolean updateAvatarIndex(int userId, int avatarIndex) throws Exception {
        String sql = "UPDATE users SET avatarIndex = ? WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, avatarIndex);
            pstmt.setInt(2, userId);

            pstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error updating avatar: " + e.getMessage());
            return false;
        }
    }

    // Updates theme index for a user
    // author: lohuber
    public boolean updateThemeIndex(int userId, int themeIndex) throws Exception {
        String sql = "UPDATE users SET themeIndex = ? WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, themeIndex);
            pstmt.setInt(2, userId);

            pstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error updating theme: " + e.getMessage());
            return false;
        }
    }
    
    // @author sdyulger
    public boolean deleteUser(int id) throws Exception {
        String sql = "DELETE FROM users WHERE playerID = ?";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Failed to delete user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    // @author sagarip
    // Marks a user as active only when no active login already exists for that username.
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
            e.printStackTrace();
            return false;
        }
    }

    // @author sagarip
    // Removes the active login entry so the user can sign in again later.
    public void logout(String username) {
        String sql = "DELETE FROM active_logins WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim().toLowerCase());
            pstmt.execute();

            System.out.println("[ACTIVE LOGIN] logged out: " + username);

        } catch (Exception e) {
            System.err.println("[ACTIVE LOGOUT ERROR] " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Updates username for a user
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
            System.err.println("Database Error updating username: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates password for a user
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
            System.err.println("Database Error updating password: " + e.getMessage());
            return false;
        }
    }

    // @author sdyulger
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
            System.err.println("Database Error fetching leaderboard: " + e.getMessage());
            e.printStackTrace();
        }
        return leaderboard;
    }

    public boolean incrementWins(int userId) throws Exception {
        String sql = "UPDATE users SET allTimeWins = COALESCE(allTimeWins, 0) + 1 "
                + "WHERE playerID = ?";

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.execute();
            System.out.println("[WIN-DB] incrementWins userId=" + userId + " executed.");
            return true;

        } catch (SQLException e) {
            System.err.println("[WIN-DB] incrementWins userId=" + userId
                    + " threw SQLException: " + e.getMessage()
                    + " | SQLState=" + e.getSQLState()
                    + " | errorCode=" + e.getErrorCode());
            e.printStackTrace();
            return false;
        }
    }

}
