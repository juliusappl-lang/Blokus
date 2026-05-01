//@author sdyulger


package de.blokus.network.server;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;

public class DatabaseManager {
    
    private static final String URL = "jdbc:sqlite:blokus_game.db";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL);
    }

    public static void initialize() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "playerID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "username TEXT UNIQUE NOT NULL, " +
                     "passwordHash TEXT NOT NULL, " +
                     "avatarIndex INTEGER DEFAULT 1, " +
                     "themeIndex INTEGER DEFAULT 1, " +
                     "allTimeWins INTEGER DEFAULT 0" +
                     ");";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Database initialized successfully.");
        } catch (Exception e) {
            System.err.println("DB Initialization failed: " + e.getMessage());
        }
    }
}
