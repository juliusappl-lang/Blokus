package de.blokus.network.server;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ClearActiveLoginsTool {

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
