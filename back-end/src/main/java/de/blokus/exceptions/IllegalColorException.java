package de.blokus.exceptions;
// @author sagarip
// Signals that a color is not allowed in the current game mode.
public class IllegalColorException extends RuntimeException {
    public IllegalColorException(String message) {
        super(message); 
    }
}
