package de.blokus.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import de.blokus.network.server.DatabaseManager;

/**
 * Tests that a live connection to the Turso database can be established.
 *
 * @author sdyulger
 */
class DatabaseManagerTest {

    /**
     * Verifies that getConnection returns a non-null connection and that a
     * lightweight query executes successfully against the live database.
     */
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