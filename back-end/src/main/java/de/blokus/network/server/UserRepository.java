//@author sdyulger
package de.blokus.network.server;

import de.blokus.shared.User;
import java.sql.*;
import de.blokus.network.server.DatabaseManager;
import java.util.List;
import java.util.ArrayList;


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
        String sql = "INSERT INTO users(username, passwordHash, avatarIndex, themeIndex, allTimeWins) VALUES(?,?,?,?,?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setInt(3, user.getAvatarIndex());
            pstmt.setInt(4, user.getThemeIndex());
            pstmt.setInt(5, user.getAllTimeWins());
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error: " + e.getMessage());
            return false; 
        }
    }

    // Fetches a user and all their stats from SQL
    public User findByUsername(String username) throws Exception{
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

    //get highscores from the DB
    public List<User> getHighScores(int ranking) throws Exception{
        String sql = "SELECT * FROM users ORDER BY allTimeWins DESC LIMIT ?";
        List<User> highscores = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
            PreparedStatement pstmt = con.prepareStatement(sql)){
                pstmt.setInt(1, ranking);
                ResultSet rs = pstmt.executeQuery();
                while(rs.next()){
                    highscores.add(new User(
                        rs.getInt("playerID"),
                        rs.getString("username"),
                        rs.getString("passwordHash"),
                        rs.getInt("avatarIndex"),
                        rs.getInt("themeIndex"),
                        rs.getInt("allTimeWins")
                    ));
                }
            } catch (SQLException e){
                e.printStackTrace();
            }
            return highscores;

        }
    
}