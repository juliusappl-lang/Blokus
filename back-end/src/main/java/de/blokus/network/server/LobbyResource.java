package de.blokus.network.server;

import de.blokus.shared.CreateLobbyRequest;
import de.blokus.shared.GameStateResponse;
import de.blokus.shared.JoinLobbyRequest;
import de.blokus.shared.LobbyResponse;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * REST resource exposing lobby endpoints under /lobbies.
 *
 * @author sagarip
 */
@Path("/lobbies")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class LobbyResource {

    private final GameSessionManager manager = GameSessionManager.getAdmin();

    /**
     * Creates a lobby from the request data and returns the new lobby state to the client.
     *
     * @author sagarip
     */
    @POST
    public Response createLobby(CreateLobbyRequest request) {
        Lobby lobby = manager.createLobby(
                request.getHostUsername(),
                request.getLobbyName(),
                request.getGameMode()
        );

        return Response.status(Response.Status.CREATED)
                .entity(toResponse(lobby))
                .build();
    }

    /**
     * Validates the request and adds the user to the requested lobby when possible.
     *
     * @author sagarip
     */
    @POST
    @Path("/join")
    public Response joinLobby(JoinLobbyRequest request) {
        String lobbyID = request.getLobbyId();

        if (lobbyID == null || lobbyID.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Lobby code missing\"}")
                    .build();
        }
        Lobby lobby = manager.joinLobby(lobbyID.trim().toUpperCase(), request.getUsername());

        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found or full\"}")
                    .build();
        }
        return Response.ok(toResponse(lobby)).build();
    }

    /**
     * Loads one lobby by its id and returns either its current state or a not found response.
     *
     * @author sagarip
     */
    @GET
    @Path("/{lobbyId}")
    public Response getLobby(@PathParam("lobbyId") String lobbyId) {
        Lobby lobby = manager.getLobby(lobbyId);

        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found\"}")
                    .build();
        }

        return Response.ok(toResponse(lobby)).build();
    }

    /**
     * Converts the internal lobby model into a response object that the client can use.
     * Also adds player avatars and the current game id when a game already exists.
     *
     * @author sagarip
     */
    private LobbyResponse toResponse(Lobby lobby) {
        LobbyResponse lobbyR = new LobbyResponse();
        lobbyR.setLobbyId(lobby.getLobbyId());
        lobbyR.setLobbyName(lobby.getLobbyName());
        lobbyR.setHostUsername(lobby.getHostUsername());
        lobbyR.setGameMode(lobby.getGameMode());
        lobbyR.setStatus(lobby.getStatus());
        GameSession session = manager.getGameSessionByLobbyId(lobby.getLobbyId());
        List<String> responsePlayers = session != null && "RUNNING".equals(lobby.getStatus())
                ? session.getPlayers()
                : lobby.getPlayers();
        lobbyR.setPlayers(responsePlayers);

        java.util.List<Integer> avatars = new java.util.ArrayList<>();
        UserRepository userRepo = UserRepository.getDatabaseInstance();
        List<String> players = responsePlayers;
        if (players != null) {
            for (String playerName : players) {
                if (playerName != null && playerName.startsWith("Bot")) {
                    avatars.add(0);
                } else {
                    try {
                        de.blokus.shared.User u = userRepo.findByUsername(playerName);
                        avatars.add(u != null ? u.getAvatarIndex() : 1);
                    } catch (Exception e) {
                        avatars.add(1);
                    }
                }
            }
        }
        lobbyR.setAvatarIndices(avatars);

        if (session != null) {
            lobbyR.setGameId(session.getGameId());
        }
        lobbyR.setRoundVariants(lobby.getRoundVariants());

        return lobbyR;
    }

    /**
     * Returns a list of all active lobbies on this server.
     *
     * @author sdyulger
     */
    @GET
    public Response getLobbyList() {
        java.util.List<Lobby> allLobbies = manager.getAllLobbies();

        java.util.List<LobbyResponse> responseList = allLobbies.stream()
                .map(this::toResponse)
                .collect(java.util.stream.Collectors.toList());

        return Response.ok(responseList).build();
    }

    /**
     * Starts a game only when the lobby exists and the request comes from the host.
     *
     * @author sagarip
     */
    @POST
    @Path("/{lobbyId}/start")
    public Response startGame(@PathParam("lobbyId") String lobbyId, JoinLobbyRequest request) {
        Lobby lobby = manager.getLobby(lobbyId);

        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found\"}")
                    .build();
        }

        if (request == null
                || request.getUsername() == null
                || !request.getUsername().equals(lobby.getHostUsername())) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"Only the host can start the game\"}")
                    .build();
        }

        GameSession gameSession = manager.startGame(lobbyId);

        if (gameSession == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found\"}")
                    .build();
        }

        return Response.ok(toGameStateResponse(gameSession)).build();
    }

    /**
     * Builds the initial game state that is sent back after a game starts.
     *
     * @author sagarip
     */
    private GameStateResponse toGameStateResponse(GameSession gameSession) {
        GameStateResponse response = new GameStateResponse();

        response.setGameId(gameSession.getGameId());
        response.setLobbyId(gameSession.getLobbyId());
        response.setStatus(gameSession.getStatus());
        response.setGameMode(gameSession.getGameMode().toString());
        response.setPlayers(gameSession.getPlayers());
        response.setCurrentPlayerIndex(gameSession.getCurrentPlayerIndex());
        response.setCurrentPlayer(gameSession.getCurrentPlayer());
        response.setMoveAccepted(false);
        response.setGameOver(false);
        response.setMessage("Game started");
        response.setRemainingPieceIds(gameSession.getRemainingPieceIdsPerPlayer());

        return response;
    }

    /**
     * Removes a player from a lobby and returns the updated lobby state when it still exists.
     *
     * @author sagarip
     */
    @POST
    @Path("/leave")
    public Response leaveLobby(JoinLobbyRequest request) {
        if (request == null
                || request.getLobbyId() == null
                || request.getLobbyId().isBlank()
                || request.getUsername() == null
                || request.getUsername().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Lobby code or username missing\"}")
                    .build();
        }

        Lobby lobby = manager.leaveLobby(
                request.getLobbyId().trim().toUpperCase(),
                request.getUsername()
        );

        if (lobby == null) {
            return Response.ok("{\"message\":\"Lobby left\"}").build();
        }

        return Response.ok(toResponse(lobby)).build();
    }

    /**
     * Returns all chat messages stored for the given lobby.
     *
     * @author sagarip
     */
    @GET
    @Path("/{lobbyId}/messages")
    public Response getChatMessages(@PathParam("lobbyId") String lobbyId) {
        Lobby lobby = manager.getLobby(lobbyId);
        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found\"}")
                    .build();
        }
        return Response.ok(lobby.getMessages()).build();
    }

    /**
     * Appends a new chat message to the given lobby's message list.
     *
     * @author sagarip
     */
    @POST
    @Path("/{lobbyId}/messages")
    public Response postChatMessage(@PathParam("lobbyId") String lobbyId, String body) {
        Lobby lobby = manager.getLobby(lobbyId);
        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found\"}")
                    .build();
        }
        String message = body != null ? body.trim() : "";
        if (message.startsWith("\"") && message.endsWith("\"")) {
            message = message.substring(1, message.length() - 1);
        }
        if (!message.isBlank()) {
            lobby.addMessage(message);
        }
        return Response.ok().build();
    }

    /**
     * REST endpoint that adds a bot with the requested name to the given lobby.
     *
     * @author sestreit
     */
    @POST
    @Path("/{lobbyId}/bots/add")
    public Response addBot(@PathParam("lobbyId") String lobbyId, JoinLobbyRequest request) {
        Lobby lobby = manager.addBotToLobby(
                lobbyId,
                request.getUsername(),
                request.getBotName()
        );

        if (lobby == null) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"Could not add bot\"}")
                    .build();
        }

        return Response.ok(toResponse(lobby)).build();
    }

    /**
     * REST endpoint that removes the named bot from the given lobby.
     *
     * @author sestreit
     */
    @POST
    @Path("/{lobbyId}/bots/remove")
    public Response removeBot(@PathParam("lobbyId") String lobbyId, JoinLobbyRequest request) {
        Lobby lobby = manager.removeBotFromLobby(
                lobbyId,
                request.getUsername(),
                request.getBotName()
        );

        if (lobby == null) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"Could not remove bot\"}")
                    .build();
        }

        return Response.ok(toResponse(lobby)).build();
    }

    /**
     * Updates the round variant list for the given lobby.
     *
     * @author sagarip
     */
    @POST
    @Path("/{lobbyId}/rounds")
    public Response updateRoundVariants(
            @PathParam("lobbyId") String lobbyId, List<String> variants) {
        Lobby lobby = manager.getLobby(lobbyId);
        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        lobby.setRoundVariants(variants);
        return Response.ok(toResponse(lobby)).build();
    }

    /**
     * REST endpoint that updates the configured game mode of the given lobby.
     *
     * @author sestreit
     */
    @POST
    @Path("/{lobbyId}/mode")
    public Response updateLobbyMode(
            @PathParam("lobbyId") String lobbyId, CreateLobbyRequest request) {
        Lobby lobby = manager.getLobby(lobbyId);

        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found\"}")
                    .build();
        }

        if (request == null
                || request.getHostUsername() == null
                || !request.getHostUsername().equals(lobby.getHostUsername())) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"Only the host can change the mode\"}")
                    .build();
        }

        if (!"WAITING".equals(lobby.getStatus())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Game already started\"}")
                    .build();
        }

        if (request.getGameMode() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Game mode missing\"}")
                    .build();
        }

        lobby.setGameMode(request.getGameMode());

        return Response.ok(toResponse(lobby)).build();
    }
}