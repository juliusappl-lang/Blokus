package de.blokus.network.server;

import de.blokus.network.utils.SecurityUtils;
import de.blokus.shared.User;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * REST resource exposing user endpoints under /users.
 *
 * @author sdyulger
 */
@Path("/users")
public class UserResource {

    private static final Logger LOG = Logger.getLogger(UserResource.class.getName());

    private final UserRepository repository = UserRepository.getDatabaseInstance();

    /**
     * Validates a registration request, hashes the password and stores the new user.
     *
     * @author sagarip
     * @author sdyulger
     */
    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(User inputUser) throws Exception {
        LOG.log(Level.INFO, "Register endpoint reached for user: {0}", inputUser.getUsername());

        if (repository.findByUsername(inputUser.getUsername()) != null) {
            return Response.status(Response.Status.CONFLICT)
                           .entity("{\"error\": \"User already exists\"}")
                           .build();
        }
        if (inputUser.getPasswordHash() == null || inputUser.getPasswordHash().length() < 6) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity("{\"error\": \"Password must be at least 6 characters\"}")
                .build();
        }

        String secureHash = SecurityUtils.hashPassword(inputUser.getPasswordHash());

        User newUser = new User(inputUser.getUsername(), secureHash);
        boolean success = repository.addUser(newUser);
        if (!success) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("{\"error\": \"Failed to register user\"}")
                           .build();
        }

        return Response.status(Response.Status.CREATED)
                       .entity("{\"message\": \"Registration successful\"}")
                       .build();
    }

    /**
     * Verifies the credentials and marks the user as logged in if they match.
     * Returns the full user object on success with the password hash removed.
     *
     * @author sdyulger
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(User credentials) throws Exception {
        LOG.log(Level.INFO, "Login attempt for user: {0}", credentials.getUsername());

        User existingUser = repository.findByUsername(credentials.getUsername());

        if (existingUser == null) {
            LOG.log(Level.INFO,
                    "Login failed: username ''{0}'' not found",
                    credentials.getUsername());
            return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"User not found\"}")
                        .build();
        }

        String storedHash = existingUser.getPasswordHash();
        String inputPlainPassword = credentials.getPasswordHash();

        boolean isMatch = false;
        try {
            if (storedHash != null) {
                isMatch = SecurityUtils.verifyPassword(inputPlainPassword, storedHash);
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Password verification threw an exception", e);
        }

        if (isMatch) {
            if (!repository.markAsLoggedIn(existingUser.getUsername())) {
                return Response.status(Response.Status.CONFLICT)
                               .entity("{\"error\": \"User is already logged in\"}")
                               .build();
            }
            LOG.log(Level.INFO, "Login successful for user: {0}", existingUser.getUsername());

            existingUser.setPasswordHash(null);

            return Response.ok(existingUser).build();
        }

        LOG.log(Level.INFO,
                "Login failed: password mismatch for user {0}",
                credentials.getUsername());
        return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Invalid credentials\"}")
                    .build();
    }

    /**
     * Returns the avatar index, theme index and win count for the given user id.
     *
     * @author lohuber
     */
    @GET
    @Path("/preferences/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserPreferences(@PathParam("userId") int userId) throws Exception {
        LOG.log(Level.FINE, "Preferences endpoint reached for userId: {0}", userId);

        User preferences = repository.getUserPreferencesById(userId);
        if (preferences != null) {
            return Response.ok(preferences).build();
        }

        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"User not found\"}")
                       .build();
    }

    /**
     * Updates the avatar index for the given user.
     *
     * @author lohuber
     */
    @POST
    @Path("/update-avatar/{userId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateAvatar(@PathParam("userId") int userId, User userUpdate)
            throws Exception {
        boolean updated = repository.updateAvatarIndex(userId, userUpdate.getAvatarIndex());
        if (updated) {
            return Response.ok("{\"message\": \"Avatar updated successfully\"}").build();
        }

        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"error\": \"Failed to update avatar\"}")
                       .build();
    }

    /**
     * Logs out a user and clears the cached security state for that username.
     *
     * @author sagarip
     */
    @POST
    @Path("/logout")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response logout(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Username missing\"}")
                    .build();
        }

        try {
            repository.logout(user.getUsername());
            SecurityFilter.emptyCache(user.getUsername());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("{\"error\": \"Logout failed\"}")
                           .build();
        }

        return Response.ok("{\"message\": \"Logout successful\"}").build();
    }

    /**
     * Updates the theme index for the given user.
     *
     * @author lohuber
     */
    @POST
    @Path("/update-theme/{userId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateTheme(@PathParam("userId") int userId, User userUpdate) throws Exception {
        boolean updated = repository.updateThemeIndex(userId, userUpdate.getThemeIndex());

        if (updated) {
            return Response.ok("{\"message\": \"Theme updated successfully\"}").build();
        }

        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"error\": \"Failed to update theme\"}")
                       .build();
    }

    /**
     * Updates the username for the given user.
     *
     * @author sestreit
     */
    @POST
    @Path("/update-username/{userId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateUsername(@PathParam("userId") int userId, User userUpdate)
            throws Exception {
        boolean updated = repository.updateUsername(userId, userUpdate.getUsername());

        if (updated) {
            return Response.ok("{\"message\": \"Username updated successfully\"}").build();
        }

        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"error\": \"Failed to update username\"}")
                       .build();
    }

    /**
     * Updates the password hash for the given user.
     *
     * @author sestreit
     */
    @POST
    @Path("/update-password/{userId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updatePassword(@PathParam("userId") int userId, User userUpdate)
            throws Exception {
        boolean updated = repository.updatePassword(userId, userUpdate.getPasswordHash());

        if (updated) {
            return Response.ok("{\"message\": \"Password updated successfully\"}").build();
        }

        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"error\": \"Failed to update password\"}")
                       .build();
    }

    /**
     * Deletes the account for the given user id.
     *
     * @author sdyulger
     */
    @DELETE
    @Path("/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteUser(@PathParam("userId") int userId) throws Exception {
        LOG.log(Level.INFO, "Delete account requested for userId: {0}", userId);
        boolean deleted = repository.deleteUser(userId);
        if (deleted) {
            return Response.ok("{\"message\": \"Account deleted successfully\"}").build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to delete account\"}")
                    .build();
    }

    /**
     * Returns the top players sorted by all-time wins for the home screen leaderboard.
     *
     * @author sdyulger
     */
    @GET
    @Path("/leaderboard")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getLeaderboard() throws Exception {
        List<User> leaderboard = repository.getLeaderboard(5);
        if (leaderboard != null) {
            return Response.ok(leaderboard).build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to fetch leaderboard\"}")
                    .build();
    }

    /**
     * Increments the all-time win count by one for the given user id.
     *
     * @author sdyulger
     */
    @POST
    @Path("/increment-wins/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response incrementWins(@PathParam("userId") int userId) throws Exception {
        boolean updated = repository.incrementWins(userId);

        if (updated) {
            return Response.ok("{\"message\": \"Wins incremented successfully\"}").build();
        }

        return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Failed to increment wins\"}")
                    .build();
    }
}