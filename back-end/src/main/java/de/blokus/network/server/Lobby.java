//@author sdyulger
package de.blokus.network.server;

import de.blokus.modes.BlokusMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

//@author sagarip
public class Lobby {
    private final String lobbyId;
    private String lobbyName;
    private String hostUsername;
    private BlokusMode gameMode;
    private String status;
    private final List<String> players;
    private final List<String> roundVariants = new ArrayList<>();
    private final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    public Lobby(String lobbyName, String hostUsername, BlokusMode gameMode) {
        this.lobbyId = generateRandomLobbyId();
        this.lobbyName = lobbyName;
        this.hostUsername = hostUsername;
        this.gameMode = gameMode;
        this.status = "WAITING";
        this.players = new ArrayList<>();
        this.players.add(hostUsername);
    }

    //@author sagarip
    // Generate a random 4-letter uppercase Lobby ID using Math.random()
    private static String generateRandomLobbyId() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        StringBuilder id = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            id.append(letters.charAt(random.nextInt(letters.length())));
        }
        return id.toString();
    }

    //@author sagarip
    public String getLobbyId() {
        return lobbyId;
    }

    //@author sagarip
    public String getLobbyName() {
        return lobbyName;
    }

    //@author sagarip
    public String getHostUsername() {
        return hostUsername;
    }

    //@author sagarip
    public BlokusMode getGameMode() {
        return gameMode;
    }

    //@author sagarip
    public String getStatus() {
        return status;
    }

    //@author sagarip
    public void setStatus(String status) {
        this.status = status;
    }

    //@author sagarip
    public List<String> getPlayers() {
        return players;
    }

     //@author sagarip   
    public int getPlayerSize() {
        return players.size();
    }

    //@author sagarip
    public List<String> CopyOfPlayersList() {
        return new ArrayList<>(players);
    }

    //@author sagarip
    public void setHostUsername(String hostUsername) {
        this.hostUsername = hostUsername;
    }

    //@author sagarip
    public boolean removePlayer(String username) {
        return players.remove(username);
    }

    //@author sagarip
    public boolean isEmpty() {
        return players.isEmpty();
    }

    //@author sagarip
    public void addMessage(String message) {
        messages.add(message);
    }

    //@author sagarip
    public List<String> getMessages() {
        return new ArrayList<>(messages);
    }
    //@auhtor sagarip
    //If Host leaves the first player in the list becomes host
    public void assignNewHost() {
        if (players.isEmpty()) {
            hostUsername = null;
            return;
        }

        if (hostUsername == null || !players.contains(hostUsername)) {
            hostUsername = players.get(0);
        }
    }

    //@author sagarip
    public List<String> getRoundVariants() {
        return roundVariants;
    }

    //@author sagarip
    public void setRoundVariants(List<String> variants) {
        this.roundVariants.clear();
        if (variants != null) {
            this.roundVariants.addAll(variants);
        }
    }

    //@author sagarip
    public void setGameMode(BlokusMode gameMode) {
        this.gameMode = gameMode;
    }

}