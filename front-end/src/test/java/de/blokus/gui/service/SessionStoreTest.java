package de.blokus.gui.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SessionStoreTest {

    /**
     * Resets the static session state before every test.
     *
     * @author lohuber
     */
    @BeforeEach
    void setUp() {
        SessionStore.clear();
    }

    /**
     * Verifies that a freshly cleared session is reported as not logged in.
     *
     * @author lohuber
     */
    @Test
    void isLoggedIn_freshSession_returnsFalse() {
        assertFalse(SessionStore.isLoggedIn());
    }

    /**
     * Verifies that setting a username flips the logged-in flag to true.
     *
     * @author lohuber
     */
    @Test
    void isLoggedIn_afterSettingUsername_returnsTrue() {
        SessionStore.setCurrentUsername("alice");

        assertTrue(SessionStore.isLoggedIn());
    }

    /**
     * Verifies that the username setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentUsername_storesValue() {
        SessionStore.setCurrentUsername("bob");

        assertEquals("bob", SessionStore.getCurrentUsername());
    }

    /**
     * Verifies that the user id setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentUserId_storesValue() {
        SessionStore.setCurrentUserId(42);

        assertEquals(42, SessionStore.getCurrentUserId());
    }

    /**
     * Verifies that the session token setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setSessionToken_storesValue() {
        SessionStore.setSessionToken("token-xyz");

        assertEquals("token-xyz", SessionStore.getSessionToken());
    }

    /**
     * Verifies that the lobby id setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentLobbyId_storesValue() {
        SessionStore.setCurrentLobbyId("LOBBY-1");

        assertEquals("LOBBY-1", SessionStore.getCurrentLobbyId());
    }

    /**
     * Verifies that the game id setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentGameId_storesValue() {
        SessionStore.setCurrentGameId("GAME-9");

        assertEquals("GAME-9", SessionStore.getCurrentGameId());
    }

    /**
     * Verifies that the theme index setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentThemeIndex_storesValue() {
        SessionStore.setCurrentThemeIndex(2);

        assertEquals(2, SessionStore.getCurrentThemeIndex());
    }

    /**
     * Verifies that the player count setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setPlayerCount_storesValue() {
        SessionStore.setPlayerCount(4);

        assertEquals(4, SessionStore.getPlayerCount());
    }

    /**
     * Verifies that the player names setter stores the provided array reference.
     *
     * @author lohuber
     */
    @Test
    void setPlayerNames_storesProvidedArray() {
        String[] names = {"a", "b", "c", "d"};

        SessionStore.setPlayerNames(names);

        assertSame(names, SessionStore.getPlayerNames());
    }

    /**
     * Verifies that the player avatars setter stores the provided array reference.
     *
     * @author lohuber
     */
    @Test
    void setPlayerAvatars_storesProvidedArray() {
        int[] avatars = {1, 2, 3, 4};

        SessionStore.setPlayerAvatars(avatars);

        assertSame(avatars, SessionStore.getPlayerAvatars());
    }

    /**
     * Verifies that the active slots setter stores the provided array reference.
     *
     * @author lohuber
     */
    @Test
    void setActiveSlots_storesProvidedArray() {
        boolean[] slots = {true, false, true, false};

        SessionStore.setActiveSlots(slots);

        assertSame(slots, SessionStore.getActiveSlots());
    }

    /**
     * Verifies that the game mode setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setCurrentGameMode_storesValue() {
        SessionStore.setCurrentGameMode("Junior");

        assertEquals("Junior", SessionStore.getCurrentGameMode());
    }

    /**
     * Verifies that the host username setter stores the provided value.
     *
     * @author lohuber
     */
    @Test
    void setHostUsername_storesValue() {
        SessionStore.setHostUsername("host-alice");

        assertEquals("host-alice", SessionStore.getHostUsername());
    }

    /**
     * Verifies that clearGameContext resets game-related fields but keeps user identity.
     *
     * @author lohuber
     */
    @Test
    void clearGameContext_resetsGameFieldsButKeepsUser() {
        SessionStore.setCurrentUsername("alice");
        SessionStore.setCurrentUserId(7);
        SessionStore.setCurrentLobbyId("LOBBY-1");
        SessionStore.setCurrentGameId("GAME-9");
        SessionStore.setPlayerCount(4);
        SessionStore.setCurrentGameMode("Classic");
        SessionStore.setPlayerNames(new String[]{"a", "b"});

        SessionStore.clearGameContext();

        assertEquals("alice", SessionStore.getCurrentUsername());
        assertEquals(7, SessionStore.getCurrentUserId());
        assertNull(SessionStore.getCurrentLobbyId());
        assertNull(SessionStore.getCurrentGameId());
        assertEquals(0, SessionStore.getPlayerCount());
        assertNull(SessionStore.getCurrentGameMode());
        assertNull(SessionStore.getPlayerNames());
    }

    /**
     * Verifies that clear resets all session fields and reports not logged in afterwards.
     *
     * @author lohuber
     */
    @Test
    void clear_resetsEverythingAndLoggedInIsFalse() {
        SessionStore.setCurrentUsername("alice");
        SessionStore.setCurrentUserId(7);
        SessionStore.setSessionToken("token");
        SessionStore.setCurrentPassword("pw");
        SessionStore.setCurrentThemeIndex(3);
        SessionStore.setCurrentLobbyId("LOBBY-1");

        SessionStore.clear();

        assertNull(SessionStore.getCurrentUsername());
        assertNull(SessionStore.getCurrentUserId());
        assertNull(SessionStore.getSessionToken());
        assertNull(SessionStore.getCurrentPassword());
        assertNull(SessionStore.getCurrentThemeIndex());
        assertNull(SessionStore.getCurrentLobbyId());
        assertFalse(SessionStore.isLoggedIn());
    }

    /**
     * Verifies that setting the username to null clears it and reports not logged in.
     *
     * @author lohuber
     */
    @Test
    void setCurrentUsername_acceptsNull() {
        SessionStore.setCurrentUsername("alice");

        SessionStore.setCurrentUsername(null);

        assertNull(SessionStore.getCurrentUsername());
        assertFalse(SessionStore.isLoggedIn());
    }
}
