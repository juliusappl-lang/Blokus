package de.blokus.network.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.logging.Level;
import java.util.logging.Logger;
/**
 * Deletes all active login entries from the database.
 *
 * @author sagarip
 */
public class ClearActiveLoginsTool {

    private static final Logger LOG = Logger.getLogger(ClearActiveLoginsTool.class.getName());

    /**
     * Clears all active login entries from the database for maintenance or testing.
     *
     * @author sagarip
     */
    public static void main(String[] args) {
        String sql = "DELETE FROM active_logins";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.execute();
            LOG.info("Active logins cleared.");

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Failed to clear active logins", e);
        }
    }
}