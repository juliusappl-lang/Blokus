package de.blokus.network.utils;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * Utility class for hashing and verifying passwords using SHA-256.
 *
 * @author sdyulger
 */
public class SecurityUtils {

    /**
     * Converts a plain text password into a SHA-256 hex string.
     *
     * @author sdyulger
     */
    public static String hashPassword(String plainTextPassword) {
        if (plainTextPassword == null) return null;
        return DigestUtils.sha256Hex(plainTextPassword);
    }

    /**
     * Compares the hash of the given plain text password against the stored hash.
     * Returns true only when both hashes match.
     *
     * @author sdyulger
     */
    public static boolean verifyPassword(String textPass, String storedHash) {
        String inputHash = hashPassword(textPass);
        return inputHash != null && inputHash.equals(storedHash);
    }
}