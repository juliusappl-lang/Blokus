package de.blokus.exceptions;

/**
 * Signals that a color is not allowed in the current game mode.
 *
 * @author sagarip
 */
public class IllegalColorException extends RuntimeException {

    /**
     * Creates an exception for invalid player color input.
     *
     * @author sagarip
     */
    public IllegalColorException(String message) {
        super(message);
    }
}