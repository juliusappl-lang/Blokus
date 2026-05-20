package de.blokus.shared;

/**
 * Carries the data required to join a lobby from a JSON request.
 *
 * @author sagarip
 */
public class JoinLobbyRequest {
    private String username;
    private String lobbyId;
    private String botName;

    /**
     * @author sagarip
     */
    public JoinLobbyRequest() {
    }

    /**
     * @author sagarip
     */
    public String getUsername() {
        return username;
    }

    /**
     * @author sagarip
     */
    public String getLobbyId() {
        return lobbyId;
    }

    /**
     * @author sestreit
     */
    public String getBotName() {
        return botName;
    }

    /**
     * @author sagarip
     */
    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    /**
     * @author sagarip
     */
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