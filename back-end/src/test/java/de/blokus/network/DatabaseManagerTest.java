//@author sdyulger
package de.blokus.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import de.blokus.network.server.DatabaseManager;

class DatabaseManagerTest {

    @Test
    void testGetConnection_success() throws Exception {
        Connection conn = DatabaseManager.getConnection();

        assertNotNull(conn);

        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT 1");
            assertTrue(rs.next());
        }

        conn.close();
    }
}