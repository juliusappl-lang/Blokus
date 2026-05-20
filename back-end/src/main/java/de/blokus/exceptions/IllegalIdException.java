/**
 * @author sestreit
 */
package de.blokus.exceptions;

public class IllegalIdException extends RuntimeException {
    public IllegalIdException(String message) {
        super(message); 
    }
}