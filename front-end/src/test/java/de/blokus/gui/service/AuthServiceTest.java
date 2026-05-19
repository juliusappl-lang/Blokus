package de.blokus.gui.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private AuthService authService;

    /**
     * Creates a fresh AuthService instance before every test.
     *
     * @author lohuber
     */
    @BeforeEach
    void setUp() {
        authService = new AuthService();
    }

    /**
     * Verifies that escapeJson leaves a plain text without special characters unchanged.
     *
     * @author lohuber
     */
    @Test
    void escapeJson_plainText_isUnchanged() {
        assertEquals("alice", authService.escapeJson("alice"));
    }

    /**
     * Verifies that escapeJson leaves an empty string unchanged.
     *
     * @author lohuber
     */
    @Test
    void escapeJson_emptyString_returnsEmptyString() {
        assertEquals("", authService.escapeJson(""));
    }

    /**
     * Verifies that escapeJson escapes a double quote with a leading backslash.
     *
     * @author lohuber
     */
    @Test
    void escapeJson_doubleQuote_isEscaped() {
        assertEquals("he said \\\"hi\\\"", authService.escapeJson("he said \"hi\""));
    }

    /**
     * Verifies that escapeJson doubles a single backslash to two backslashes.
     *
     * @author lohuber
     */
    @Test
    void escapeJson_singleBackslash_isDoubled() {
        assertEquals("path\\\\to", authService.escapeJson("path\\to"));
    }

    /**
     * Verifies that a backslash followed by a quote is escaped in the correct order.
     *
     * @author lohuber
     */
    @Test
    void escapeJson_backslashFollowedByQuote_isEscapedCorrectly() {
        assertEquals("\\\\\\\"", authService.escapeJson("\\\""));
    }

    /**
     * Verifies that escapeJson throws a NullPointerException when called with null.
     *
     * @author lohuber
     */
    @Test
    void escapeJson_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> authService.escapeJson(null));
    }

    /**
     * Verifies that buildAuthJson produces the expected JSON structure with both fields.
     *
     * @author lohuber
     */
    @Test
    void buildAuthJson_simpleCredentials_producesExpectedJson() {
        String json = authService.buildAuthJson("alice", "secret");

        assertEquals("{\"username\":\"alice\",\"passwordHash\":\"secret\"}", json);
    }

    /**
     * Verifies that buildAuthJson escapes special characters in both username and password.
     *
     * @author lohuber
     */
    @Test
    void buildAuthJson_specialCharacters_areEscapedInBothFields() {
        String json = authService.buildAuthJson("a\"b", "c\\d");

        assertEquals("{\"username\":\"a\\\"b\",\"passwordHash\":\"c\\\\d\"}", json);
    }

    /**
     * Verifies that buildAuthJson accepts empty strings for both fields.
     *
     * @author lohuber
     */
    @Test
    void buildAuthJson_emptyStrings_producesJsonWithEmptyValues() {
        String json = authService.buildAuthJson("", "");

        assertEquals("{\"username\":\"\",\"passwordHash\":\"\"}", json);
    }

    /**
     * Verifies that buildAuthJson throws a NullPointerException when the username is null.
     *
     * @author lohuber
     */
    @Test
    void buildAuthJson_nullUsername_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> authService.buildAuthJson(null, "secret"));
    }

    /**
     * Verifies that buildAuthJson throws a NullPointerException when the password is null.
     *
     * @author lohuber
     */
    @Test
    void buildAuthJson_nullPassword_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> authService.buildAuthJson("alice", null));
    }
}
