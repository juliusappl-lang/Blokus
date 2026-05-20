package de.blokus.network.server;

import de.blokus.modes.BlokusMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// @author sdyulger, sagarip
// Holds the lobby data while players gather before a game starts.
public class Lobby {
    private final String lobbyId;
    private String lobbyName;
    private String hostUsername;
    private BlokusMode gameMode;
    private String status;
    private final List<String> players;
    private final List<String> roundVariants = new ArrayList<>();
    private final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    // @author sagarip
    // Creates a waiting lobby, assigns a random lobby id and adds the host as first player.
    public Lobby(String lobbyName, String hostUsername, BlokusMode gameMode) {
        this.lobbyId = generateRandomLobbyId();
        this.lobbyName = lobbyName;
        this.hostUsername = hostUsername;
        this.gameMode = gameMode;
        this.status = "WAITING";
        this.players = new ArrayList<>();
        this.players.add(hostUsername);
    }

    // @author sagarip
    // Creates a random four letter uppercase id for a new lobby.
    private static String generateRandomLobbyId() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        StringBuilder id = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            id.append(letters.charAt(random.nextInt(letters.length())));
        }
        return id.toString();
    }

    // @author sagarip
    // Returns the short code that identifies this lobby.
    public String getLobbyId() {
        return lobbyId;
    }

    // @author sagarip
    // Returns the lobby name chosen by the host.
    public String getLobbyName() {
        return lobbyName;
    }

    // @author sagarip
    // Returns the username of the current lobby host.
    public String getHostUsername() {
        return hostUsername;
    }

    // @author sagarip
    // Returns the selected game mode for this lobby.
    public BlokusMode getGameMode() {
        return gameMode;
    }

    // @author sagarip
    // Returns whether the lobby is waiting, full or already running.
    public String getStatus() {
        return status;
    }

    // @author sagarip
    // Updates the lobby status shown to other players.
    public void setStatus(String status) {
        this.status = status;
    }

    // @author sagarip
    // Returns the mutable list of player names in this lobby.
    public List<String> getPlayers() {
        return players;
    }

    // @author sagarip
    // Returns how many players are currently in the lobby.
    public int getPlayerSize() {
        return players.size();
    }

    // @author sagarip
    // Returns a copy so callers can use the player list without changing the lobby directly.
    public List<String> CopyOfPlayersList() {
        return new ArrayList<>(players);
    }

    // @author sagarip
    // Changes the host username stored for this lobby.
    public void setHostUsername(String hostUsername) {
        this.hostUsername = hostUsername;
    }

    // @author sagarip
    // Removes the given player name from the lobby list.
    public boolean removePlayer(String username) {
        return players.remove(username);
    }

    // @author sagarip
    // Tells whether no players are left in the lobby.
    public boolean isEmpty() {
        return players.isEmpty();
    }

    // @author sagarip
    // Stores a new chat message in the lobby message list.
    public void addMessage(String message) {
        messages.add(message);
    }

    // @author sagarip
    // Returns a copy of the chat messages so outside code cannot change the stored list.
    public List<String> getMessages() {
        return new ArrayList<>(messages);
    }

    // @author sagarip
    // Assigns a new host when the old host is no longer part of the lobby.
    public void assignNewHost() {
        if (players.isEmpty()) {
            hostUsername = null;
            return;
        }

        if (hostUsername == null || !players.contains(hostUsername)) {
            hostUsername = players.get(0);
        }
    }

    // @author sagarip
    // Returns the selected round variants for round based play.
    public List<String> getRoundVariants() {
        return roundVariants;
    }

    // @author sagarip
    // Replaces the round variant list with the latest selection from the lobby setup.
    public void setRoundVariants(List<String> variants) {
        this.roundVariants.clear();
        if (variants != null) {
            this.roundVariants.addAll(variants);
        }
    }

    // @author sagarip
    // Updates the game mode that will be used when this lobby starts.
    public void setGameMode(BlokusMode gameMode) {
        this.gameMode = gameMode;
    }

}
