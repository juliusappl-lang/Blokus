package de.blokus.shared;

// @author sagarip
// Carries the data required to join a lobby from a JSON request.
public class JoinLobbyRequest {
    private String username;
    private String lobbyId;
    private String botName;

    // @author sagarip
    // Empty constructor required so join-lobby JSON can be deserialized.
    public JoinLobbyRequest() {
    }

    public String getUsername() {
        return username;
    }

    public String getLobbyId() {
        return lobbyId;
    }

    /**
     * @author sestreit
     */
    public String getBotName() {
        return botName;
    }

    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @author sestreit
     */
    public void setBotName(String botName) {
        this.botName = botName;
    }
}
