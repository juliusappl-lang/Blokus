package de.blokus.exceptions;
// @author sagarip
// Signals that a color is not allowed in the current game mode.
public class IllegalColorException extends RuntimeException {
    // @author sagarip
    // Creates an exception for invalid player color input.
    public IllegalColorException(String message) {
        super(message); 
    }
}
