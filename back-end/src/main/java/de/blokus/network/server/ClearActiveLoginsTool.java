package de.blokus.network.server;

import java.sql.Connection;
import java.sql.PreparedStatement;

// @author sagarip
// Deletes all active login entries from the database.
public class ClearActiveLoginsTool {

    // @author sagarip
    // Clears all active login entries from the database for maintenance or testing.
    public static void main(String[] args) {
        String sql = "DELETE FROM active_logins";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.execute();
            System.out.println("Active logins cleared.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
