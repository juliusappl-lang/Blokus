package de.blokus.gui.exception;

// @author sagarip
// Signals failed login or registration attempts.
public class AuthenticationException extends Exception {
    // @author sagarip
    // Creates an exception with the error message returned during authentication.
    public AuthenticationException(String message) {
        super(message);
    }
}
