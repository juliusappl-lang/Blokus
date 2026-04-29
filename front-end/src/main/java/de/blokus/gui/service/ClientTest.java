
package de.blokus.gui.service;

public class ClientTest {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        try {
            
            //input username and passto test functionality of authservice
            System.out.println("Attempting to register 'Mannheimermorgen'...");
            auth.register("Mannheimermorgen", "securePass123");
            System.out.println("Registration Successful! Check users.json.");
            
            System.out.println("Attempting to login...");
            auth.login("MannheimUser", "securePass123");
            System.out.println("Login Successful! Session stored.");
            
        } catch (Exception e) {
            System.err.println("Test Failed: " + e.getMessage());
        }
            
    }
        
}