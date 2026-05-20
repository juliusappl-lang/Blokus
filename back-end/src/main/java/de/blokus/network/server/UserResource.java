package de.blokus.network.server;

import de.blokus.network.utils.SecurityUtils;
import de.blokus.shared.User;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

// @author sdyulger
@Path("/users")
public class UserResource {

    // Only one database manager for web requests.
    private final UserRepository repository = UserRepository.getDatabaseInstance();

    // Register new account.
    // @author sagarip
    // Validates a registration request, hashes the password and stores the new user.
    // @author sdyulger
    @POST
    @Path("/register") // Define url for register - /api/users/register.
    @Consumes(MediaType.APPLICATION_JSON) // Server gets json data from client.
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(User inputUser) throws Exception {
        System.out.println("/users/register called for: " + inputUser.getUsername());
        System.out.println("Register endpoint reached for user: " + inputUser.getUsername());

        // check if user already exists, conflict 409 error else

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

        // Hash plaintext password before saving it to the database.
        String secureHash = SecurityUtils.hashPassword(inputUser.getPasswordHash());

        // Create User object.
        User newUser = new User(inputUser.getUsername(), secureHash);
        boolean success = repository.addUser(newUser);
        if (!success) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("{\"error\": \"Failed to register user\"}")
                           .build();
        }

        // If registration is successful, we get HTTP 201.
        return Response.status(Response.Status.CREATED)
                       .entity("{\"message\": \"Registration successful\"}")
                       .build();
    }

    // Login check.
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(User credentials) throws Exception {
        // Log the attempt.
        System.out.println("\n[LOGIN DEBUG] Attempting login for: " + credentials.getUsername());

        // Fetch user from the SQL database.
        User existingUser = repository.findByUsername(credentials.getUsername());

        // CHECK: Did the repository find a user?
        if (existingUser == null) {
            System.out.println(
                    "[LOGIN DEBUG] FAILURE: Username '"
                            + credentials.getUsername()
                            + "' not found in database.");
            return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"User not found\"}")
                        .build();
        }

        // CHECK: Did the repository pull the hash from SQL?
        String storedHash = existingUser.getPasswordHash();
        String inputPlainPassword = credentials.getPasswordHash();

        System.out.println("[LOGIN DEBUG] User found: " + existingUser.getUsername());
        System.out.println(
                "[LOGIN DEBUG] Stored Hash from DB: "
                        + (storedHash != null ? storedHash : "NULL!"));
        System.out.println("[LOGIN DEBUG] Input Password from GUI: " + inputPlainPassword);

        // Verify the password
        boolean isMatch = false;
        try {
            if (storedHash != null) {
                isMatch = SecurityUtils.verifyPassword(inputPlainPassword, storedHash);
            }
        } catch (Exception e) {
            System.err.println("[LOGIN DEBUG] EXCEPTION during verification: " + e.getMessage());
        }

        System.out.println("[LOGIN DEBUG] Password Match Result: " + isMatch);

        // Checks for active user account and evaluates the result.
        if (isMatch) {
            if (!repository.markAsLoggedIn(existingUser.getUsername())) {
                return Response.status(Response.Status.CONFLICT)
                               .entity("{\"error\": \"User is already logged in\"}")
                               .build();
            }
            System.out.println(
                    "[LOGIN DEBUG] SUCCESS: User '"
                            + existingUser.getUsername()
                            + "' logged in.");

            // Null the password hash before sending the user data.
            existingUser.setPasswordHash(null);

            // Return the whole user object.
            return Response.ok(existingUser).build();
        }

        // Final fallback for 401.
        System.out.println(
                "[LOGIN DEBUG] FAILURE: Password mismatch for user: "
                        + credentials.getUsername());
        return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Invalid credentials\"}")
                    .build();
    }

    // Get user preferences (avatar and theme only) by userId
    // author:lohuber
    @GET
    @Path("/preferences/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserPreferences(@PathParam("userId") int userId) throws Exception {
        System.out.println("Preferences endpoint reached for userId: " + userId);

        User preferences = repository.getUserPreferencesById(userId);
        if (preferences != null) {
            return Response.ok(preferences).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"error\": \"User not found\"}")
                       .build();
    }

    // Update avatar index for a user
    // author:lohuber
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

    // @author sagarip
    // Logs out a user and clears the cached security state for that username.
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


    // Update theme index for a user
    // author:lohuber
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
     * Update username for a user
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
     * Update password for a user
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

    // Delete user account
    // @author sdyulger
    @DELETE
    @Path("/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteUser(@PathParam("userId") int userId) throws Exception {
        System.out.println("Delete account requested for userId: " + userId);
        boolean deleted = repository.deleteUser(userId);
        if (deleted) {
            return Response.ok("{\"message\": \"Account deleted successfully\"}").build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to delete account\"}")
                    .build();
    }

    // Returns top 5 players by allTimeWins for the home screen leaderboard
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

    // Increments wins for a player after a game ends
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
