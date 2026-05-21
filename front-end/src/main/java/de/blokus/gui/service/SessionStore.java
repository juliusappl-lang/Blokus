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

    /**
     * @author sagarip
     */
    public static String getCurrentLobbyId() {
        return currentLobbyId;
    }

    /**
     * @author sagarip
     */
    public static String getCurrentGameId() {
        return currentGameId;
    }

    /**
     * @author sagarip
     */
    public static String getCurrentUsername() {
        return currentUsername;
    }

    /**
     * @author sagarip
     */
    public static Integer getCurrentUserId() {
        return currentUserId;
    }

    /**
     * @author sagarip
     */
    public static String getCurrentPassword() {
        return currentPassword;
    }

    /**
     * @author sagarip
     */
    public static Integer getCurrentThemeIndex() {
        return currentThemeIndex;
    }

    /**
     * @author sagarip
     */
    public static String getSessionToken() {
        return sessionToken;
    }

    /**
     * @author sagarip
     */
    public static String[] getPlayerNames() {
        return playerNames;
    }

    /**
     * @author sagarip
     */
    public static boolean[] getActiveSlots() {
        return activeSlots;
    }

    /**
     * @author sagarip
     */
    public static int getPlayerCount() {
        return playerCount;
    }

    /**
     * @author sagarip
     */
    public static String getCurrentGameMode() {
        return currentGameMode;
    }

    /**
     * @author sagarip
     */
    public static String getHostUsername() {
        return hostUsername;
    }

    /**
     * @author sagarip
     */
    public static void setCurrentLobbyId(String lobbyId) {
        currentLobbyId = lobbyId;
    }

    /**
     * @author sagarip
     */
    public static void setCurrentGameId(String gameId) {
        currentGameId = gameId;
    }

    /**
     * @author sagarip
     */
    public static void setCurrentPassword(String password) {
        currentPassword = password;
    }

    /**
     * @author sagarip
     */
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

    /**
     * @author sagarip
     */
    public static void setCurrentThemeIndex(Integer themeIndex) {
        currentThemeIndex = themeIndex;
    }

    /**
     * @author sagarip
     */
    public static void setSessionToken(String token) {
        sessionToken = token;
    }

    /**
     * @author sagarip
     */
    public static void setPlayerCount(int count) {
        playerCount = count;
    }

    /**
     * @author sagarip
     */
    public static void setCurrentGameMode(String gameMode) {
        currentGameMode = gameMode;
    }

    /**
     * @author sagarip
     */
    public static void setHostUsername(String host) {
        hostUsername = host;
    }

    /**
     * @author sagarip
     */
    public static void setPlayerNames(String[] names) {
        playerNames = names;
    }

    /**
     * @author sagarip
     */
    public static int[] getPlayerAvatars() {
        return playerAvatars;
    }

    /**
     * @author sagarip
     */
    public static void setPlayerAvatars(int[] avatars) {
        playerAvatars = avatars;
    }

    /**
     * @author sagarip
     */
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

    /**
     * Returns true if a user is currently logged in.
     *
     * @author sagarip
     */
    public static boolean isLoggedIn() {
        return currentUsername != null;
    }
}