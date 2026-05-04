package de.blokus.network.server;

//@author sagarip

import de.blokus.shared.GameMoveRequest;
import de.blokus.shared.GameStateResponse;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/games")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GameResource {
    private final GameSessionManager manager = GameSessionManager.getAdmin();

    //@author sagarip
    @GET
    @Path("/{gameId}")
    public Response getGameState(@PathParam("gameId") String gameId) {
        GameSession session = manager.getGameSession(gameId);

        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Game not found\"}")
                    .build();
        }

        return Response.ok(toGameStateResponse(session, false, "Game state loaded")).build();
    }

    //@author sagarip
    @POST
    @Path("/{gameId}/move")
    public Response makeMove(@PathParam("gameId") String gameId, GameMoveRequest request) {
        GameSession session = manager.getGameSession(gameId);

        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Game not found\"}")
                    .build();
        }

        boolean accepted = session.applyMove(request);
        String message = accepted ? "Move accepted" : "Move rejected";

        return Response.ok(toGameStateResponse(session, accepted, message)).build();
    }

    private GameStateResponse toGameStateResponse(GameSession session, boolean moveAccepted, String message) {
        GameStateResponse response = new GameStateResponse();

        response.setGameId(session.getGameId());
        response.setLobbyId(session.getLobbyId());
        response.setStatus(session.getStatus());
        response.setGameMode(session.getGameMode().toString());
        response.setPlayers(session.getPlayers());
        response.setCurrentPlayerIndex(session.getCurrentPlayerIndex());
        response.setCurrentPlayer(session.getCurrentPlayer());
        response.setOccupiedCells(session.getOccupiedCells());
        response.setMoveAccepted(moveAccepted);
        response.setGameOver("FINISHED".equals(session.getStatus()));
        response.setMessage(message);

        return response;
    }
}
