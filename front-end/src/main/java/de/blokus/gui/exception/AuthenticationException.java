package de.blokus.gui.exception;

/**
 * Signals failed login or registration attempts.
 *
 * @author sagarip
 */
public class AuthenticationException extends Exception {
    /**
     * Creates an exception with the error message returned during authentication.
     *
     * @author sagarip
     */
    public AuthenticationException(String message) {
        super(message);
    }
}
