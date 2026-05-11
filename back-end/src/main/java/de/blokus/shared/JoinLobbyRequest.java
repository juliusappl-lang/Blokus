package de.blokus.shared;
//@author sagarip
//sagarip author of the whole class
//Join request class , all information have to be manually setted  
public class JoinLobbyRequest {
    private String username;
    private String lobbyId;
    private String botName;

    public JoinLobbyRequest() {
    }

    public String getUsername() {
        return username;
    }

    public String getLobbyId() {
        return lobbyId;
    }

    //@author sestreit
    public String getBotName() {
        return botName;
    }

    public void setLobbyId(String lobbyId) {
        this.lobbyId = lobbyId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    //@author sestreit
    public void setBotName(String botName) {
        this.botName = botName;
    }
}
