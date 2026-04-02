//@author sdyulger
package de.blokus.shared;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
    private String username;
    private String passwordHash;

     
    public User() {}

    //new user with a hashed password
    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

   //getters und setters for the json keys username and passwordHash
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
