package de.blokus.shared;

import de.blokus.network.server.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Provides player statistics operations such as querying and incrementing all-time wins.
 *
 * @author sdyulger
 */
public class PlayerStats {

    private static final Logger LOG = Logger.getLogger(PlayerStats.class.getName());

    private static PlayerStats ps;

    /**
     * @author sdyulger
     */
    public static PlayerStats getInstance() {
        if (ps == null) {
            ps = new PlayerStats();
        }
        return ps;
    }

    /**
     * Returns the all-time win count for the given username, or -1 if the user is not found.
     *
     * @author sdyulger
     */
    public int getAllTimeWins(String username) throws Exception {
        String sql = "SELECT allTimeWins FROM users WHERE username = ?";
        try (Connection con = DatabaseManager.getConnection();
        PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("allTimeWins");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to query allTimeWins for user " + username, e);
        }
        return -1;
    }

    /**
     * Increments the all-time win count by one for the given username.
     * Returns false if the username is null, blank or the update fails.
     *
     * @author sdyulger
     */
    public boolean incrementWins(String username) throws Exception {
        if (username == null || username.isBlank()) return false;
        String sql = "UPDATE users SET allTimeWins = COALESCE(allTimeWins, 0) + 1 WHERE username = ?";
        try (Connection con = DatabaseManager.getConnection();
        PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.execute();
            return true;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to increment wins for user " + username, e);
            return false;
        }
    }
}