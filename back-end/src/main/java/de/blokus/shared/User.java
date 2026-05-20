package de.blokus.shared;

/**
 * Represents a registered user with their credentials and preferences.
 *
 * @author sdyulger
 */
public class User {
    private int playerID;
    private String username;
    private String passwordHash;
    private int avatarIndex;
    private int themeIndex;
    private int allTimeWins;

    /**
     * @author sdyulger
     */
    public User() {}

    /**
     * Creates a fully populated user from a database record.
     *
     * @author sdyulger
     */
    public User(int playerID, String username, String passwordHash,
                int avatarIndex, int themeIndex, int allTimeWins) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.avatarIndex = avatarIndex;
        this.themeIndex = themeIndex;
        this.allTimeWins = allTimeWins;
        this.playerID = playerID;
    }

    /**
     * Creates a new user with default avatar, theme and win values.
     *
     * @author sdyulger
     */
    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.avatarIndex = 1;
        this.themeIndex = 1;
        this.allTimeWins = 0;
        this.playerID = -1;
    }

    /**
     * @author sdyulger
     */
    public String getUsername() {
        return username;
    }

    /**
     * @author sdyulger
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @author sdyulger
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * @author sdyulger
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * @author sdyulger
     */
    public int getAvatarIndex() {
        return avatarIndex;
    }

    /**
     * @author sdyulger
     */
    public void setAvatarIndex(int avatarIndex) {
        this.avatarIndex = avatarIndex;
    }

    /**
     * @author sdyulger
     */
    public int getThemeIndex() {
        return themeIndex;
    }

    /**
     * @author sdyulger
     */
    public void setThemeIndex(int themeIndex) {
        this.themeIndex = themeIndex;
    }

    /**
     * @author sdyulger
     */
    public int getAllTimeWins() {
        return allTimeWins;
    }

    /**
     * @author sdyulger
     */
    public void setAllTimeWins(int allTimeWins) {
        this.allTimeWins = allTimeWins;
    }

    /**
     * @author sdyulger
     */
    public int getPlayerID() {
        return playerID;
    }

    /**
     * @author sdyulger
     */
    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }
}