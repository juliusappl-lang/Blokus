package de.blokus.gui.service;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Stores the current user, lobby and game context shared across frontend screens.
 *
 * @author sagarip
 * @author sdyulger
 */
public final class SessionStore {

    private static final Logger LOG = Logger.getLogger(SessionStore.class.getName());

    private static String currentUsername;
    private static Integer currentUserId;
    private static String sessionToken;
    private static String currentLobbyId;
    private static String currentGameId;
    private static String currentPassword;
    private static Integer currentThemeIndex;
    private static String[] playerNames;
    private static int[] playerAvatars;
    private static boolean[] activeSlots;
    private static int playerCount;
    private static String currentGameMode;
    private static String hostUsername;

    /**
     * Prevents creating SessionStore objects because all session data is stored statically.
     *
     * @author sagarip
     */
    private SessionStore() {
    }

    public static String getCurrentLobbyId() {
        return currentLobbyId;
    }

    public static String getCurrentGameId() {
        return currentGameId;
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static Integer getCurrentUserId() {
        return currentUserId;
    }

    public static String getCurrentPassword() {
        return currentPassword;
    }

    public static Integer getCurrentThemeIndex() {
        return currentThemeIndex;
    }

    public static String getSessionToken() {
        return sessionToken;
    }

    public static String[] getPlayerNames() {
        return playerNames;
    }

    public static boolean[] getActiveSlots() {
        return activeSlots;
    }

    public static int getPlayerCount() {
        return playerCount;
    }

    public static String getCurrentGameMode() {
        return currentGameMode;
    }

    public static String getHostUsername() {
        return hostUsername;
    }

    public static void setCurrentLobbyId(String lobbyId) {
        currentLobbyId = lobbyId;
    }

    public static void setCurrentGameId(String gameId) {
        currentGameId = gameId;
    }

    public static void setCurrentPassword(String password) {
        currentPassword = password;
    }

    public static void setCurrentUserId(Integer userId) {
        currentUserId = userId;
    }

    /**
     * Stores the current username and logs it for debugging after login.
     *
     * @author sagarip
     */
    public static void setCurrentUsername(String username) {
        currentUsername = username;
        LOG.log(Level.FINE, "Logged in as : {0}", username);
    }

    public static void setCurrentThemeIndex(Integer themeIndex) {
        currentThemeIndex = themeIndex;
    }

    public static void setSessionToken(String token) {
        sessionToken = token;
    }

    public static void setPlayerCount(int count) {
        playerCount = count;
    }

    public static void setCurrentGameMode(String gameMode) {
        currentGameMode = gameMode;
    }

    public static void setHostUsername(String host) {
        hostUsername = host;
    }

    public static void setPlayerNames(String[] names) {
        playerNames = names;
    }

    public static int[] getPlayerAvatars() {
        return playerAvatars;
    }

    public static void setPlayerAvatars(int[] avatars) {
        playerAvatars = avatars;
    }

    public static void setActiveSlots(boolean[] slots) {
        activeSlots = slots;
    }


    /**
     * Clears only the current game data while keeping the user session active.
     *
     * @author sagarip
     */
    public static void clearGameContext() {
        currentLobbyId = null;
        currentGameId = null;
        playerNames = null;
        playerAvatars = null;
        activeSlots = null;
        playerCount = 0;
        currentGameMode = null;
    }

    /**
     * Clears the full session state when the user logs out.
     *
     * @author sagarip
     */
    public static void clear() {
        currentUsername = null;
        currentUserId = null;
        sessionToken = null;
        currentPassword = null;
        currentThemeIndex = null;
        clearGameContext();
    }

    public static boolean isLoggedIn() {
        return currentUsername != null;
    }

}
