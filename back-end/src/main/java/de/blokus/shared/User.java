//@author sdyulger
package de.blokus.shared;


public class User {
    private int playerID;
    private String username;
    private String passwordHash;
    private int avatarIndex;
    private int themeIndex;
    private int allTimeWins;

     
    public User() {}

    //new user with a hashed password
    public User(int playerID, String username, String passwordHash, int avatarIndex, int themeIndex, int allTimeWins) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.avatarIndex = avatarIndex;
        this.themeIndex = themeIndex;
        this.allTimeWins = allTimeWins;
        this.playerID = playerID;
    }

    // Keep your existing one, but add this one too:
    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.avatarIndex = 1; // Default
        this.themeIndex = 1;  // Default
        this.allTimeWins = 0; // Default
        this.playerID = -1;   // Temporary placeholder
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public int getAvatarIndex() {
        return avatarIndex;
    }

    public void setAvatarIndex(int avatarIndex) {
        this.avatarIndex = avatarIndex;
    }

    public int getThemeIndex() {
        return themeIndex;
    }

    public void setThemeIndex(int themeIndex) {
        this.themeIndex = themeIndex;
    }

    public int getAllTimeWins() {
        return allTimeWins;
    }

    public void setAllTimeWins(int allTimeWins) {
        this.allTimeWins = allTimeWins;
    }

    public int getPlayerID() {
        return playerID;
    }

    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }
}
