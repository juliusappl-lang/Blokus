package de.blokus.network.server;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages database connectivity and schema initialization for the Turso database.
 *
 * @author sdyulger
 */
public class DatabaseManager {

    private static final Logger LOG = Logger.getLogger(DatabaseManager.class.getName());

    private static final String URL;
    private static final String TOKEN;

    static {
        try (InputStream input = DatabaseManager.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new RuntimeException("config.properties not found in resources!");
            }

            Properties props = new Properties();
            props.load(input);
            URL   = props.getProperty("turso.url");
            TOKEN = props.getProperty("turso.token");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load DB config: " + e.getMessage(), e);
        }
    }

    /**
     * Opens and returns a new connection to the Turso database using the libSQL driver.
     *
     * @author sdyulger
     */
    public static Connection getConnection() throws Exception {
        Class.forName("com.dbeaver.jdbc.driver.libsql.LibSqlDriver");
        String jdbcUrl = "jdbc:dbeaver:libsql:https://" + URL;
        return DriverManager.getConnection(jdbcUrl, null, TOKEN);
    }

    /**
     * Creates the required database tables and clears login entries from older server runs.
     *
     * @author sagarip
     */
    public static void initialize() {
        String activeLoginsSql = "CREATE TABLE IF NOT EXISTS active_logins (" +
             "username TEXT PRIMARY KEY, " +
             "loginTime INTEGER NOT NULL)";
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "playerID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "username TEXT UNIQUE NOT NULL, " +
                     "passwordHash TEXT NOT NULL, " +
                     "avatarIndex INTEGER DEFAULT 1, " +
                     "themeIndex INTEGER DEFAULT 1, " +
                     "allTimeWins INTEGER DEFAULT 0" +
                     ");";

        long serverStartTime = System.currentTimeMillis();
        String cleanUp = "DELETE FROM active_logins WHERE loginTime < ?";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            stmt.execute(activeLoginsSql);
            LOG.info("Database initialized successfully.");

            try (PreparedStatement pstmt = conn.prepareStatement(cleanUp)) {
                pstmt.setLong(1, serverStartTime);
                pstmt.execute();
                LOG.info("Inactive logins cleared");
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Database initialization failed", e);
        }
    }
}