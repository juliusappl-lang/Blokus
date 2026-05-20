package de.blokus.gui.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.blokus.gui.AvatarSelectOverlay;
import de.blokus.gui.ThemeManager;
import de.blokus.gui.exception.AuthenticationException;
import de.blokus.network.server.NetworkManager;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.LobbyResponse;
import de.blokus.shared.PlacedCell;
import de.blokus.shared.User;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles HTTP requests for authentication, lobby, chat and game operations.
 *
 * @author sdyulger
 * @author sagarip
 */
public class AuthService {

    private static final Logger LOG = Logger.getLogger(AuthService.class.getName());

    private final HttpClient httpClient;

    /**
     * @author sagarip
     */
    public AuthService() {
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * Sends the login request and stores the returned session data after a successful response.
     *
     * @author sagarip
     * @author lohuber
     */
    public void login(String username, String password)
        throws IOException, InterruptedException, AuthenticationException {

        String dynamicUrl = NetworkManager.getBaseUrl() + "/users/login";
        String json = buildAuthJson(username, password);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(dynamicUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        LOG.log(Level.FINE, "Login response status: {0}", response.statusCode());
        LOG.log(Level.FINE, "Login response body: {0}", response.body());

        if (response.statusCode() == 200) {
            ObjectMapper mapper = new ObjectMapper();
            User user = mapper.readValue(response.body(), User.class);
            SessionStore.setCurrentUsername(username);
            SessionStore.setCurrentPassword(password);
            SessionStore.setCurrentUserId(user.getPlayerID());
            SessionStore.clearGameContext();
            AvatarSelectOverlay.setCurrentSelectedAvatarIndex(user.getAvatarIndex());
            SessionStore.setCurrentThemeIndex(user.getThemeIndex());
            int themeIndex = user.getThemeIndex();
            ThemeManager.apply(
                switch (themeIndex) {
                    case 2 -> "retro";
                    case 3 -> "future";
                    default -> "classic";
                }
            );

            return;
        }

        if (response.statusCode() == 409) {
            throw new AuthenticationException(
                    "This account is already logged in on another device.");
        }

        if (response.statusCode() == 401) {
            throw new AuthenticationException("User name or password is wrong.");
        }

        throw new IOException("Unexpected server response during login: " + response.statusCode());
    }

    /**
     * Sends a logout request so the server removes the active login for the current user.
     *
     * @author sagarip
     */
    public void logout() throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        if (username == null || username.isBlank()) {
            return;
        }

        String json = "{"
                + "\"username\":\"" + escapeJson(username) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(NetworkManager.getBaseUrl() + "/users/logout"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Sends the registration data to the backend and reports expected registration errors.
     *
     * @author sagarip
     */
    public void register(String username, String password)
            throws IOException, InterruptedException, AuthenticationException {

        String url = NetworkManager.getBaseUrl() + "/users/register";
        String json = buildAuthJson(username, password);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        LOG.log(Level.FINE, "Register at: {0}", url);
        LOG.log(Level.FINE, "Register response status: {0}", response.statusCode());

        if (response.statusCode() == 201) {
            return;
        }

        if (response.statusCode() == 409) {
            throw new AuthenticationException("User name already exists.");
        }

        throw new IOException(
                "Unexpected server response during registration: " + response.statusCode());
    }

    /**
     * Builds the small JSON body used by login and registration requests.
     *
     * @author sagarip
     */
    String buildAuthJson(String username, String password) {
        return "{"
                + "\"username\":\"" + escapeJson(username) + "\","
                + "\"passwordHash\":\"" + escapeJson(password) + "\""
                + "}";
    }

    /**
     * Escapes characters that would otherwise break a manually built JSON string.
     *
     * @author sagarip
     */
    String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    /**
     * Builds the Basic Authorization header from the credentials stored in the session.
     *
     * @author sagarip
     */
    private String getAuthorizationHeader() throws IOException {
        String username = SessionStore.getCurrentUsername();
        String password = SessionStore.getCurrentPassword();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IOException("No login credentials found. Please login first.");
        }

        String auth = username + ":" + password;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

        return "Basic " + encodedAuth;
    }

    /**
     * Parses a JSON lobby list into a flat string array for display in the UI.
     *
     * @author sdyulger
     */
    private List<String[]> parseLobbyJson(String json) {
        ObjectMapper mapper = new ObjectMapper();
        List<String[]> lobbyDisplayList = new ArrayList<>();

        try {
            List<LobbyResponse> responses =
                    mapper.readValue(json, new TypeReference<List<LobbyResponse>>() {});
            for (LobbyResponse lobby : responses) {
                int playerCount = lobby.getPlayers() != null ? lobby.getPlayers().size() : 0;
                String playersFormatted = playerCount + "/4";
                String avatarIndex =
                        lobby.getAvatarIndices() != null && !lobby.getAvatarIndices().isEmpty()
                                ? String.valueOf(lobby.getAvatarIndices().get(0))
                                : "1";

                lobbyDisplayList.add(new String[]{
                    lobby.getLobbyId(),
                    lobby.getLobbyName(),
                    lobby.getGameMode() != null ? lobby.getGameMode().toString() : "Classic",
                    lobby.getHostUsername(),
                    lobby.getStatus(),
                    playersFormatted,
                    avatarIndex
                });
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error parsing Lobby JSON", e);
        }
        return lobbyDisplayList;
    }

    /**
     * Fetches the list of all active lobbies from the backend.
     *
     * @author sdyulger
     */
    public List<String[]> getLobbyList() throws IOException, InterruptedException {
        String url = NetworkManager.getBaseUrl() + "/lobbies";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", getAuthorizationHeader())
                .GET()
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            LOG.log(Level.FINE, "Lobbies found: {0}", response.body());
            return parseLobbyJson(response.body());
        }
        return new ArrayList<>();
    }

    /**
     * Sends a join request for the selected lobby and stores the lobby id after success.
     *
     * @author sagarip
     */
    public void joinLobby(String lobbyId) throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        if (username == null || username.isBlank()) {
            throw new IOException("No user logged in. Cannot join lobby.");
        }

        String json = "{"
                + "\"username\":\"" + escapeJson(username) + "\","
                + "\"lobbyId\":\"" + escapeJson(lobbyId) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(NetworkManager.getBaseUrl() + "/lobbies/join"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not join lobby: " + response.statusCode());
        }
        SessionStore.clearGameContext();
        SessionStore.setCurrentLobbyId(lobbyId);
    }

    /**
     * Loads one lobby from the backend and converts the JSON response into a LobbyResponse object.
     *
     * @author sagarip
     */
    public LobbyResponse getLobby(String lobbyId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(NetworkManager.getBaseUrl() + "/lobbies/" + escapeJson(lobbyId)))
                .header("Authorization", getAuthorizationHeader())
                .GET()
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not load lobby: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), LobbyResponse.class);
    }

    /**
     * Sends the lobby settings to the backend and returns the created lobby data.
     *
     * @author sagarip
     */
    public LobbyResponse createLobby(String lobbyName, String mode)
            throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        if (username == null || username.isBlank()) {
            throw new IOException("No user logged in. Cannot create lobby.");
        }

        String json = "{"
                + "\"hostUsername\":\"" + escapeJson(username) + "\","
                + "\"lobbyName\":\"" + escapeJson(lobbyName) + "\","
                + "\"gameMode\":\"" + escapeJson(mode.toUpperCase()) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(NetworkManager.getBaseUrl() + "/lobbies"))
                        .header("Content-Type", "application/json")
                        .header("Authorization", getAuthorizationHeader())
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 201) {
            throw new IOException("Could not create lobby: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), LobbyResponse.class);
    }

    /**
     * Requests the backend to start the selected lobby game and returns the first game state.
     *
     * @author sagarip
     */
    public GameStateResponse startGame(String lobbyId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(
                                NetworkManager.getBaseUrl()
                                        + "/lobbies/" + escapeJson(lobbyId) + "/start"))
                        .header("Content-Type", "application/json")
                        .header("Authorization", getAuthorizationHeader())
                        .POST(HttpRequest.BodyPublishers.ofString("{"
                            + "\"username\":\""
                            + escapeJson(SessionStore.getCurrentUsername()) + "\","
                            + "\"lobbyId\":\"" + escapeJson(lobbyId) + "\""
                            + "}"))
                        .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not start game: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), GameStateResponse.class);
    }

    /**
     * Loads the latest game state for the given game id from the backend.
     *
     * @author sagarip
     */
    public GameStateResponse getGameState(String gameId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(NetworkManager.getBaseUrl() + "/games/" + escapeJson(gameId)))
                .header("Authorization", getAuthorizationHeader())
                .GET()
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not load game state: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), GameStateResponse.class);
    }

    /**
     * Serializes the selected move and sends it to the backend for validation.
     * The returned game state is used to refresh the frontend after the move.
     *
     * @author sagarip
     */
    public GameStateResponse sendMove(
            String gameId,
            String pieceId,
            int anchorRow,
            int anchorCol,
            int rotation,
            boolean mirrored,
            List<PlacedCell> cells)
            throws IOException, InterruptedException {

        String username = SessionStore.getCurrentUsername();

        StringBuilder cellsJson = new StringBuilder("[");
        for (int i = 0; i < cells.size(); i++) {
            PlacedCell cell = cells.get(i);

            cellsJson.append("{")
                     .append("\"row\":").append(cell.getRow()).append(",")
                     .append("\"col\":").append(cell.getCol()).append(",")
                     .append("\"playerIndex\":").append(cell.getPlayerIndex())
                     .append("}");

            if (i < cells.size() - 1) {
                cellsJson.append(",");
            }
        }
        cellsJson.append("]");

        String json = "{"
                + "\"username\":\"" + escapeJson(username) + "\","
                + "\"pieceId\":\"" + escapeJson(pieceId) + "\","
                + "\"anchorRow\":" + anchorRow + ","
                + "\"anchorCol\":" + anchorCol + ","
                + "\"rotation\":" + rotation + ","
                + "\"mirrored\":" + mirrored + ","
                + "\"cells\":" + cellsJson
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/games/" + escapeJson(gameId) + "/move"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not send move: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), GameStateResponse.class);
    }

    /**
     * Loads a discovered lobby directly from another host by using its IP address.
     *
     * @author sagarip
     */
    public LobbyResponse getLobbyFromHost(String hostIp, String lobbyId)
            throws IOException, InterruptedException {
        String normalizedLobbyId = lobbyId.trim().toUpperCase();
        String url = "http://" + hostIp + ":8080/api/lobbies/" + normalizedLobbyId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", getAuthorizationHeader())
                .GET()
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not load discovered lobby: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), LobbyResponse.class);
    }

    /**
     * Posts a chat message to the given lobby's message list on the server.
     *
     * @author sdyulger
     */
    public void sendLobbyChatMessage(String lobbyId, String sender, String text)
            throws IOException, InterruptedException {
        String message = escapeJson(sender) + ": " + escapeJson(text);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/lobbies/" + escapeJson(lobbyId) + "/messages"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString("\"" + message + "\""))
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Fetches all chat messages stored for the given lobby from the server.
     *
     * @author sdyulger
     */
    public List<String> getLobbyChatMessages(String lobbyId)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/lobbies/" + escapeJson(lobbyId) + "/messages"))
                .header("Authorization", getAuthorizationHeader())
                .GET()
                .build();
        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            return List.of();
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), new TypeReference<List<String>>() {});
    }

    /**
     * Notifies the backend that the current user leaves the given lobby.
     *
     * @author sagarip
     */
    public void leaveLobby(String lobbyId) throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        if (username == null || username.isBlank() || lobbyId == null || lobbyId.isBlank()) {
            return;
        }

        String json = "{"
                + "\"username\":\"" + escapeJson(username) + "\","
                + "\"lobbyId\":\"" + escapeJson(lobbyId) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(NetworkManager.getBaseUrl() + "/lobbies/leave"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Sends a leave-game request and returns the updated game state from the backend.
     *
     * @author sagarip
     */
    public GameStateResponse leaveGame(String gameId) throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        if (username == null || username.isBlank()) {
            throw new IOException("No user logged in.");
        }

        String json = "{"
                + "\"username\":\"" + escapeJson(username) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/games/" + escapeJson(gameId) + "/leave"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not leave game: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), GameStateResponse.class);
    }

    /**
     * Sends a request to the server to add a bot with the given name to the lobby.
     * Returns the updated lobby state on success.
     *
     * @author sestreit
     */
    public LobbyResponse addBotToLobby(String lobbyId, String botName)
            throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        String json = "{"
                + "\"username\":\"" + escapeJson(username) + "\","
                + "\"lobbyId\":\"" + escapeJson(lobbyId) + "\","
                + "\"botName\":\"" + escapeJson(botName) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/lobbies/" + escapeJson(lobbyId) + "/bots/add"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not add bot: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), LobbyResponse.class);
    }

    /**
     * Sends a request to the server to remove the named bot from the lobby.
     * Returns the updated lobby state on success.
     *
     * @author sestreit
     */
    public LobbyResponse removeBotFromLobby(String lobbyId, String botName)
            throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        String json = "{"
                + "\"username\":\"" + escapeJson(username) + "\","
                + "\"lobbyId\":\"" + escapeJson(lobbyId) + "\","
                + "\"botName\":\"" + escapeJson(botName) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/lobbies/" + escapeJson(lobbyId) + "/bots/remove"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not remove bot: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), LobbyResponse.class);
    }

    /**
     * Sends a request to force-end the given game on the server.
     *
     * @author sagarip
     */
    public GameStateResponse endGame(String gameId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/games/" + escapeJson(gameId) + "/end"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not end game: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), GameStateResponse.class);
    }

    /**
     * Sends the updated round variant list for the given lobby to the server.
     *
     * @author sagarip
     */
    public void updateRoundVariants(String lobbyId, List<String> variants)
            throws IOException, InterruptedException {
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(variants);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/lobbies/" + escapeJson(lobbyId) + "/rounds"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Sends a request to the server to change the game mode of the given lobby.
     * Only the lobby host is allowed to call this.
     *
     * @author sestreit
     */
    public LobbyResponse updateLobbyMode(String lobbyId, String mode)
            throws IOException, InterruptedException {
        String username = SessionStore.getCurrentUsername();

        if (username == null || username.isBlank()) {
            throw new IOException("No user logged in. Cannot update lobby mode.");
        }

        String json = "{"
                + "\"hostUsername\":\"" + escapeJson(username) + "\","
                + "\"gameMode\":\"" + escapeJson(mode.toUpperCase()) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        NetworkManager.getBaseUrl()
                                + "/lobbies/" + escapeJson(lobbyId) + "/mode"))
                .header("Content-Type", "application/json")
                .header("Authorization", getAuthorizationHeader())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Could not update lobby mode: " + response.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response.body(), LobbyResponse.class);
    }
}