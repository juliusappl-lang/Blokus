//@author sdyulger
package de.blokus.network.utils;

import org.apache.commons.codec.digest.DigestUtils;

public class SecurityUtils {

    // Converts a plain text password into a SHA256 Hex string.  
    public static String hashPassword(String plainTextPassword) {
        if (plainTextPassword == null) return null;
        // DigestUtils from commons-codec makes this a one-liner
        return DigestUtils.sha256Hex(plainTextPassword);
    }

    //compares the hash of an input pass with the stored hash of the password
    public static boolean verifyPassword(String textPass, String storedHash) {
        String inputHash = hashPassword(textPass);
        return inputHash != null && inputHash.equals(storedHash);
    }
} 