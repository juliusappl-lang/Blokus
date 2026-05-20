package de.blokus.network.server;

import de.blokus.shared.GameMoveRequest;
import de.blokus.shared.GameStateResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * REST resource exposing game endpoints under /games.
 *
 * @author sdyulger
 * @author sagarip
 */
@Path("/games")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GameResource {
    private final GameSessionManager manager = GameSessionManager.getAdmin();

    /**
     * Loads the current state of one game and returns it to the client.
     *
     * @author sagarip
     */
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

    /**
     * Applies a move request to the game session and returns the updated game state.
     *
     * @author sagarip
     */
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

    /**
     * Assembles a GameStateResponse DTO from the current session state,
     * including board cells, scores, current player, and remaining pieces.
     *
     * @author sdyulger
     */
    private GameStateResponse toGameStateResponse(
            GameSession session, boolean moveAccepted, String message) {
        GameStateResponse response = new GameStateResponse();

        response.setGameId(session.getGameId());
        response.setLobbyId(session.getLobbyId());
        response.setStatus(session.getStatus());
        response.setGameMode(session.getGameMode().toString());
        response.setPlayers(session.getPlayers());
        response.setPlayerScores(session.getPlayerScores());
        response.setCurrentPlayerIndex(session.getCurrentPlayerIndex());
        response.setCurrentPlayer(session.getCurrentPlayer());
        response.setOccupiedCells(session.getOccupiedCells());
        response.setRemainingPieceIds(session.getRemainingPieceIdsPerPlayer());
        response.setMoveAccepted(moveAccepted);
        response.setGameOver(session.isFinished());
        response.setMessage(message);
        response.setRemainingTurnSeconds(session.getRemainingTurnSeconds());

        if (!session.isFinished()) {
            de.blokus.game.Player current = session.getGameController().getCurrentPlayer();
            response.setCurrentPlayerColor(current.getColor().name());
        }

        if (session.isFinished() && session.getWinner() != null) {
            response.setMessage("Game over! Winner: " + session.getWinner());
        }

        return response;
    }

    /**
     * Lets a player leave a running game and returns the state after that change.
     *
     * @author sagarip
     */
    @POST
    @Path("/{gameId}/leave")
    public Response leaveGame(@PathParam("gameId") String gameId, GameMoveRequest request) {
        GameSession session = manager.getGameSession(gameId);

        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Game not found\"}")
                    .build();
        }

        boolean accepted = session.leaveGame(request.getUsername());

        if (!accepted) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Could not leave game\"}")
                    .build();
        }

        return Response.ok(toGameStateResponse(session, true, "Player left game")).build();
    }

    /**
     * Ends a game immediately and returns the final game state to the client.
     *
     * @author sagarip
     */
    @POST
    @Path("/{gameId}/end")
    public Response endGame(@PathParam("gameId") String gameId) {
        GameSession session = manager.getGameSession(gameId);

        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Game not found\"}")
                    .build();
        }

        session.forceEndGame();

        return Response.ok(toGameStateResponse(session, true, "Game ended by user")).build();
    }
}