package de.blokus.network;

import de.blokus.network.utils.SecurityUtils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the password hashing and verification logic of SecurityUtils.
 *
 * @author sdyulger
 */
class SecurityUtilsTest {

    /**
     * Verifies that hashing a password produces a non-null, non-blank string
     * that differs from the original plaintext.
     */
    @Test
    void testHashPassword_producesNonNullHash() {
        String hash = SecurityUtils.hashPassword("mySecurePassword123");

        assertNotNull(hash);
        assertFalse(hash.isBlank());
        assertNotEquals("mySecurePassword123", hash);
    }

    /**
     * Verifies that a correct password matches its stored hash.
     */
    @Test
    void testVerifyPassword_correctPassword_returnsTrue() {
        String hash = SecurityUtils.hashPassword("correctPassword");

        assertTrue(SecurityUtils.verifyPassword("correctPassword", hash));
    }

    /**
     * Verifies that a wrong password does not match the stored hash.
     */
    @Test
    void testVerifyPassword_wrongPassword_returnsFalse() {
        String hash = SecurityUtils.hashPassword("correctPassword");

        assertFalse(SecurityUtils.verifyPassword("wrongPassword", hash));
    }
}