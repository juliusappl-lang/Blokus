package de.blokus.gui.service;

//@author sagarip
//This class helps to store the current user and is important for different functions
// for example showing the name during the lobby, game, join screen
// All the methods function as their name states
public final class SessionStore {
    private static String currentUsername;

    private SessionStore() {
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static void setCurrentUsername(String username) {
        currentUsername = username;
    }

    public static void clear() {
        currentUsername = null;
    }
}
