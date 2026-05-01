package de.blokus.gui.exception;
//@author sagarip
//Exception for failed login/register...
public class AuthenticationException extends Exception{
    public AuthenticationException(String message) {
        super(message);
    }
}
