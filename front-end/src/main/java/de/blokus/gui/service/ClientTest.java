package de.blokus.gui.service;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manual smoke test for {@link AuthService}.
 *
 * <p>Not a JUnit test — runs through register/login against a live backend.
 * @author sdyulger
 */
public class ClientTest {

    private static final Logger LOG = Logger.getLogger(ClientTest.class.getName());

    public static void main(String[] args) {
        AuthService auth = new AuthService();
        try {
            LOG.info("Attempting to register 'Mannheimermorgen'...");
            auth.register("Mannheimermorgen", "securePass123");
            LOG.info("Registration successful.");

            LOG.info("Attempting to login...");
            auth.login("MannheimUser", "securePass123");
            LOG.info("Login successful, session stored.");

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Smoke test failed", e);
        }
    }
}
