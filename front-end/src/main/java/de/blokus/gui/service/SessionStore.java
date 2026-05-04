package de.blokus.gui.service;

//@author sagarip, sdyulger
//This class helps to store the current user and is important for different functions
// for example showing the name during the lobby, game, join screen
// All the methods function as their name states
public final class SessionStore {
    private static String currentUsername;
    private static Integer currentUserId;
    private static String sessionToken;
    private static String currentLobbyId;
    private static String currentGameId;
    private static String currentPassword;
    private static Integer currentThemeIndex;
    
    public static String getCurrentLobbyId() {
        return currentLobbyId;
    }

    public static void setCurrentLobbyId(String lobbyId) {
        currentLobbyId = lobbyId;
    }

    public static String getCurrentGameId() {
        return currentGameId;
    }

    public static void setCurrentGameId(String gameId) {
        currentGameId = gameId;
    }

    private SessionStore() {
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

    public static void setCurrentPassword(String password) {
        currentPassword = password;
    }
    public static void setCurrentUserId(Integer userId) {
        currentUserId = userId;
    }

    public static void setCurrentUsername(String username) {
        currentUsername = username;
        System.out.println("Logged in as : " + username);
    }

    public static void setCurrentThemeIndex(Integer themeIndex) {
        currentThemeIndex = themeIndex;
    }

    public static Integer getCurrentThemeIndex() {
        return currentThemeIndex;
    }

    public static void setSessionToken(String token) {
        sessionToken = token;
    }

    public static String getSessionToken() {
        return sessionToken;
    }

    //@author sagarip
    public static void clear() {
        currentUsername = null;
        currentUserId = null;
        sessionToken = null;
        currentLobbyId = null;
        currentGameId = null;
        currentPassword = null; 
    }
    public static boolean isLoggedIn() {
        return currentUsername != null;
    }

}
