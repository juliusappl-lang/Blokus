// @author sdyulger, sagarip
package de.blokus.gui.service;

import de.blokus.gui.exception.AuthenticationException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import de.blokus.network.server.NetworkManager;
import java.util.Base64;

//@author sagarip
public class AuthService {
    
    private final HttpClient httpClient;

    public AuthService() {
        this.httpClient = HttpClient.newHttpClient();
    }

    // @author sagarip
    // Helps to sucessfully login a player
    public void login(String username, String password)
            throws IOException, InterruptedException, AuthenticationException {

        String dynamicUrl = NetworkManager.getBaseUrl() + "/users/login";

        String auth = username + ":" + password;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(dynamicUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + encodedAuth) // The "ID Badge"
                .POST(HttpRequest.BodyPublishers.ofString("{}")) // Body can be empty if using Basic Auth
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        // just for testing
        System.out.println("Login response status: " + response.statusCode());
        System.out.println("Login response body: " + response.body());

        if (response.statusCode() == 200) {
            SessionStore.setCurrentUsername(username);
            return;
        }

        if (response.statusCode() == 401) {
            throw new AuthenticationException("User name or password is wrong.");
        }

        throw new IOException("Unexpected server response during login: " + response.statusCode());
    }

    // @author sagarip
    // Helps to sucessfully register a new player
    // HttpReponse/Request as communication tool between Front and Backend
    public void register(String username, String password)
            throws IOException, InterruptedException, AuthenticationException {

        String url = NetworkManager.getBaseUrl() + "/users/register";
        String json = buildAuthJson(username, password);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        // just for testing
        System.out.println("Register at: " + url);
        System.out.println("Register response status: " + response.statusCode());

        if (response.statusCode() == 201) {
            return;
        }

        if (response.statusCode() == 409) {
            throw new AuthenticationException("User name already exists.");
        }

        throw new IOException("Unexpected server response during registration : " + response.statusCode());
    }

    // @author sagarip
    // Builds json
    private String buildAuthJson(String username, String password) {
        return "{"
                + "\"username\":\"" + escapeJson(username) + "\","
                + "\"passwordHash\":\"" + escapeJson(password) + "\""
                + "}";
    }

    // @author sagarip
    // For invalid symbols
    private String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}
