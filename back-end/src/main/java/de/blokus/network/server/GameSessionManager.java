package de.blokus.network.server;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import de.blokus.modes.BlokusMode;

public class GameSessionManager {
    private static final GameSessionManager ADMIN = new GameSessionManager();

    private final Map<String, Lobby> lobbies;
    private final Map<String, GameSession> gameSessions;

    // @author sagarip
    // Creates the shared maps that hold all active lobbies and game sessions.
    private GameSessionManager() {
        this.lobbies = new ConcurrentHashMap<>();
        this.gameSessions = new ConcurrentHashMap<>();
    }
    // @author sagarip
    // Returns the single manager that stores all lobbies and games.
    public static GameSessionManager getAdmin() {
        return ADMIN;
    }
    // @author sagarip
    // Returns a snapshot list of all current lobbies.
    public List<Lobby> getAllLobbies() {
        return new ArrayList<>(lobbies.values());
    }
    // @author sagarip
    // Creates a new lobby, stores it by id and returns it to the caller.
    public Lobby createLobby(String hostUsername, String lobbyName, BlokusMode gameMode) {
        Lobby lobby = new Lobby(lobbyName, hostUsername, gameMode);
        lobbies.put(lobby.getLobbyId(), lobby);
        return lobby;
    }
    // @author sagarip
    // Returns the lobby with the given id, if it still exists.
    public Lobby getLobby(String lobbyId) {
        return lobbies.get(lobbyId);
    }
    // @author sagarip
    // Adds a player to a waiting lobby. If the lobby is full but still has a bot,
    // the new player takes that bot slot instead of being rejected.
    public Lobby joinLobby(String lobbyId, String username) {
        if(lobbyId == null || username == null){
            return null;
        }
        Lobby lobby = lobbies.get(lobbyId.toUpperCase());
        if(lobby == null){
            return null;
        }

        if ("RUNNING".equals(lobby.getStatus())) {
            return null;
        }

        int maxPlayers = getMaxPlayersForMode(lobby.getGameMode());

        if(!lobby.getPlayers().contains(username)){
            if(lobby.getPlayers().size() >= maxPlayers){
                int botIndex = firstBotIndex(lobby.getPlayers());
                if (botIndex < 0) {
                    return null;
                }
                lobby.getPlayers().set(botIndex, username);
            } else {
                lobby.getPlayers().add(username);
            }
        }
        if(lobby.getPlayers().size() >= maxPlayers){
            lobby.setStatus("FULL");
        } else {
            lobby.setStatus("WAITING");
        }
        return lobby;
    }

    // @author sagarip
    // Finds the first bot slot in the lobby list so a real player can replace it.
    private int firstBotIndex(List<String> players) {
        for (int i = 0; i < players.size(); i++) {
            String player = players.get(i);
            if (player != null && player.startsWith("Bot")) {
                return i;
            }
        }

        return -1;
    }
    

    
    // @author sagarip
    // Starts a fresh game session for a lobby and fills missing player slots with bots first.
    public GameSession startGame(String lobbyId) {
    Lobby lobby = lobbies.get(lobbyId);

    if (lobby == null) {
        return null;
    }
    GameSession existingSession = getGameSessionByLobbyId(lobbyId);
    if (existingSession != null) {
        gameSessions.remove(existingSession.getGameId());
    }

        List<String> playersForGame = lobby.CopyOfPlayersList();
        fillMissingPlayersWithBots(playersForGame, getMaxPlayersForMode(lobby.getGameMode()));

        GameSession gameSession = new GameSession(
                lobby.getLobbyId(),
                lobby.getGameMode(),
                playersForGame
        );

        lobby.setStatus("RUNNING");
        gameSessions.put(gameSession.getGameId(), gameSession);

        return gameSession;
    }

    // @author sagarip
    // Adds bots until the player list reaches the size required by the selected mode.
    private void fillMissingPlayersWithBots(List<String> players, int maxPlayers) {
        int botNumber = 1;

        while (players.size() < maxPlayers) {
            String botName = "Bot " + botNumber;

            // checks if there are players in the session whose name pattern is "bot .."
            while (players.contains(botName)) {
                botNumber++;
                botName = "Bot " + botNumber;
            }

            players.add(botName);
            botNumber++;
        }
    }

    // @author sagarip
    // Returns the maximum number of players allowed for the selected game mode.
    private int getMaxPlayersForMode(BlokusMode mode) {
        if (mode == null) {
            return 4;
        }

        switch (mode) {
            case DUO:
                return 2;
            case JUNIOR:
                return 2;
            case CLASSIC:
                return 4;
            default:
                return 4;
        }
    }
    // @author sagarip
    // Removes a player from a lobby, chooses a new host when needed and updates the lobby status.
    public Lobby leaveLobby(String lobbyId, String username) {
        if (lobbyId == null || username == null) {
            return null;
        }

        Lobby lobby = lobbies.get(lobbyId.trim().toUpperCase());

        if (lobby == null) {
            return null;
        }

        lobby.removePlayer(username);

        if (lobby.isEmpty()) {
            lobbies.remove(lobby.getLobbyId());
            return null;
        }

        lobby.assignNewHost();

        int maxPlayers = getMaxPlayersForMode(lobby.getGameMode());
        if (lobby.getPlayers().size() >= maxPlayers) {
            lobby.setStatus("FULL");
        } else {
            lobby.setStatus("WAITING");
        }

        return lobby;
    }

    // @author sagarip
    // Returns the active game session with the given game id.
    public GameSession getGameSession(String gameId) {
        return gameSessions.get(gameId);
    }

    // @author sagarip
    // Finds the active game session that belongs to the given lobby id.
    public GameSession getGameSessionByLobbyId(String lobbyId) {
        for (GameSession session : gameSessions.values()) {
            if (session.getLobbyId().equals(lobbyId)) {
                return session;
            }
        }

        return null;
    }

    // @author sagarip
    // Returns a snapshot list of all current game sessions.
    public List<GameSession> getAllGameSessions() {
        return new ArrayList<>(gameSessions.values());
    }

    /**
     * Adds a bot player with the given name to the lobby. Only the lobby host
     * may add bots; returns null if the call is invalid or unauthorized.
     * @author sestreit
     */
    public Lobby addBotToLobby(String lobbyId, String username, String botName) {
        if (lobbyId == null || username == null || botName == null) {
            return null;
        }

        Lobby lobby = lobbies.get(lobbyId.trim().toUpperCase());

        if (lobby == null) {
            return null;
        }

        if (!username.equals(lobby.getHostUsername())) {
            return null;
        }

        int maxPlayers = getMaxPlayersForMode(lobby.getGameMode());

        if (lobby.getPlayers().size() >= maxPlayers) {
            return null;
        }

        lobby.getPlayers().add(botName);

        if (lobby.getPlayers().size() >= maxPlayers) {
            lobby.setStatus("FULL");
        } else {
            lobby.setStatus("WAITING");
        }

        return lobby;
    }

    /**
     * Removes the named bot from the lobby. Only the lobby host may remove
     * bots; returns null if the call is invalid or unauthorized.
     * @author sestreit
     */
    public Lobby removeBotFromLobby(String lobbyId, String username, String botName) {
        if (lobbyId == null || username == null || botName == null) {
            return null;
        }

        Lobby lobby = lobbies.get(lobbyId.trim().toUpperCase());

        if (lobby == null) {
            return null;
        }

        if (!username.equals(lobby.getHostUsername())) {
            return null;
        }
    
        if (botName.startsWith("Bot")) {
            lobby.getPlayers().remove(botName);
        }
    

        lobby.setStatus("WAITING");
        return lobby;
    }   

}
