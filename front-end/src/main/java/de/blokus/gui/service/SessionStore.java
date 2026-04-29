package de.blokus.gui.service;

//@author sagarip, sdyulger
//This class helps to store the current user and is important for different functions
// for example showing the name during the lobby, game, join screen
// All the methods function as their name states
public final class SessionStore {
    private static String currentUsername;
    private static String sessionToken;

    private SessionStore() {
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static void setCurrentUsername(String username) {
        currentUsername = username;
        System.out.println("Logged in as : " + username);
    }
    public static void setSessionToken(String token) {
        sessionToken = token;
    }

    public static String getSessionToken() {
        return sessionToken;
    }

    public static void clear() {
        currentUsername = null;
        sessionToken = null;
    }
    public static boolean isLoggedIn() {
        return currentUsername != null;
    }

}
