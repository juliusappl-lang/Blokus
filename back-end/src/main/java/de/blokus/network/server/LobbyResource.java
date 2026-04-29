package de.blokus.network.server;

import de.blokus.shared.CreateLobbyRequest;
import de.blokus.shared.JoinLobbyRequest;
import de.blokus.shared.LobbyResponse;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

//@author sagarip

@Path("/lobbies")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class LobbyResource {

    private final GameSessionManager manager = GameSessionManager.getAdmin();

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

    @POST
    @Path("/join")
    public Response joinLobby(JoinLobbyRequest request) {
        Lobby lobby = manager.joinLobby(request.getLobbyId(), request.getUsername());

        if (lobby == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Lobby not found\"}")
                    .build();
        }

        return Response.ok(toResponse(lobby)).build();
    }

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

    private LobbyResponse toResponse(Lobby lobby) {
        LobbyResponse lobbyR = new LobbyResponse();
        lobbyR.setLobbyId(lobby.getLobbyId());
        lobbyR.setLobbyName(lobby.getLobbyName());
        lobbyR.setHostUsername(lobby.getHostUsername());
        lobbyR.setGameMode(lobby.getGameMode());
        lobbyR.setStatus(lobby.getStatus());
        lobbyR.setPlayers(lobby.getPlayers());
        
        return lobbyR; 
    }
}

