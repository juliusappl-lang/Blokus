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

    private GameSessionManager() {
        this.lobbies = new ConcurrentHashMap<>();
        this.gameSessions = new ConcurrentHashMap<>();
    }

    public static GameSessionManager getAdmin() {
        return ADMIN;
    }

    public List<Lobby> getAllLobbies() {
        return new ArrayList<>(lobbies.values());
    }

    public Lobby createLobby(String hostUsername, String lobbyName, BlokusMode gameMode) {
        Lobby lobby = new Lobby(lobbyName, hostUsername, gameMode);
        lobbies.put(lobby.getLobbyId(), lobby);
        return lobby;
    }

    public Lobby getLobby(String lobbyId) {
        return lobbies.get(lobbyId);
    }

    public Lobby joinLobby(String lobbyId, String username) {
        if(lobbyId == null || username == null){
            return null;
        }
        Lobby lobby = lobbies.get(lobbyId.toUpperCase());
        if(lobby == null){
            return null;
        }
        int maxPlayers = getMaxPlayersForMode(lobby.getGameMode());

        if(!lobby.getPlayers().contains(username)){
            if(lobby.getPlayers().size() >= maxPlayers){
                return null;
            }
            lobby.getPlayers().add(username);
        }
        if(lobby.getPlayers().size() >= maxPlayers){
            lobby.setStatus("FULL");
        } else {
            lobby.setStatus("WAITING");
        }
        return lobby;
    }
    

    
    //@author sagarip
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

        if(playersForGame.size() > 1){
            List<String> nonHosts = new ArrayList<>(playersForGame.subList(1, playersForGame.size()));
            java.util.Collections.shuffle(nonHosts);
            for (int i = 0; i < nonHosts.size(); i++){
                playersForGame.set(i+1, nonHosts.get(i));
            }
        }

        GameSession gameSession = new GameSession(
                lobby.getLobbyId(),
                lobby.getGameMode(),
                playersForGame
        );

        lobby.setStatus("RUNNING");
        gameSessions.put(gameSession.getGameId(), gameSession);

        return gameSession;
    }

        //@author sagarip
    //add bots if needed
    private void fillMissingPlayersWithBots(List<String> players, int maxPlayers) {
        int botNumber = 1;

        while (players.size() < maxPlayers) {
            String botName = "Bot " + botNumber;

            //checks if there are players in the session whose name pattern is "bot .."
            while (players.contains(botName)) {
                botNumber++;
                botName = "Bot " + botNumber;
            }

            players.add(botName);
            botNumber++;
        }
    }

    //@author sagarip
    //returns the maximum amount of players depending on the selected game mode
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
    //@auhthor sagarip
    //If player leaves lobby new host is chosen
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

    public GameSession getGameSession(String gameId) {
        return gameSessions.get(gameId);
    }

    public GameSession getGameSessionByLobbyId(String lobbyId) {
        for (GameSession session : gameSessions.values()) {
            if (session.getLobbyId().equals(lobbyId)) {
                return session;
            }
        }

        return null;
    }

    public List<GameSession> getAllGameSessions() {
        return new ArrayList<>(gameSessions.values());
    }

    //@author sestreit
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

    //@author sestreit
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
