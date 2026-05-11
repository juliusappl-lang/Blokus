package de.blokus.network.server;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
//@author sagarip
//cLass to get the current logged in player/accounts to lock the login 
public final class ActiveUserRegistry {

    private static final Set<String> ACTIVE_USERS = ConcurrentHashMap.newKeySet();

    private ActiveUserRegistry() {
    }

    public static boolean markAsLoggedIn(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }

        return ACTIVE_USERS.add(normalize(username));
    }

    public static void logout(String username) {
        if (username != null) {
            ACTIVE_USERS.remove(normalize(username));
        }
    }

    private static String normalize(String username) {
        return username.trim().toLowerCase();
    }
}
