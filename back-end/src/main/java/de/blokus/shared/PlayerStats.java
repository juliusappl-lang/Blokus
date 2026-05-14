//@author sdyulger
package de.blokus.shared;

import java.sql.*;
import de.blokus.network.server.DatabaseManager;

public class PlayerStats {
   
    private static PlayerStats ps;

    public static PlayerStats getInstance(){
        if (ps == null){
            ps = new PlayerStats();
        }
        return ps;
    }

    public int getAllTimeWins(String username) throws Exception{
        String sql = "SELECT allTimeWins FROM users WHERE username = ?";
        try (Connection con = DatabaseManager.getConnection();
        PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()){
                return rs.getInt("allTimeWins");
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        return -1;
    }

    public boolean incrementWins(String username) throws Exception{
        if (username == null || username.isBlank()) return false;
        String sql = "UPDATE users SET allTimeWins = COALESCE(allTimeWins, 0) + 1 WHERE username = ?";
        try (Connection con = DatabaseManager.getConnection();
        PreparedStatement pstmt  = con.prepareStatement(sql)){
            pstmt.setString(1, username);
            pstmt.execute();
            return true;
        } catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }
}
