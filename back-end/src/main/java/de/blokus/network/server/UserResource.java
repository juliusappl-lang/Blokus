//@author sdyulger

package de.blokus.network.server;

import de.blokus.shared.User;
import de.blokus.network.utils.SecurityUtils;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;


@Path("/users") 
public class UserResource {

    //only one database manager for web requests
    private final UserRepository repository = UserRepository.getDatabaseInstance();

   //Register new account
   
    @POST
    @Path("/register") //define url for register - /api/users/register
    @Consumes(MediaType.APPLICATION_JSON) //server gets json data from client
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(User inputUser) throws Exception {
        System.out.println("Register endpoint reached for user: " + inputUser.getUsername());

        //check if user already exists, conflict 409 error else

        if (repository.findByUsername(inputUser.getUsername()) != null) {
            return Response.status(Response.Status.CONFLICT)
                           .entity("{\"error\": \"User already exists\"}")
                           .build();
        }
        //hash plaintext password before saving it to the database 
        String secureHash = SecurityUtils.hashPassword(inputUser.getPasswordHash());
        
        //Create User object
        User newUser = new User(inputUser.getUsername(), secureHash);
        repository.addUser(newUser);

        //if registrations successful, we get http 201
        return Response.status(Response.Status.CREATED)
                       .entity("{\"message\": \"Registration successful\"}")
                       .build();
    }

        //login check
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(User credentials) throws Exception{
        //Log the attempt
        System.out.println("\n[LOGIN DEBUG] Attempting login for: " + credentials.getUsername());

        //Fetch user from the SQL database
        User existingUser = repository.findByUsername(credentials.getUsername());

        // CHECK: Did the repository find a user?
        if (existingUser == null) {
            System.out.println("[LOGIN DEBUG] FAILURE: Username '" + credentials.getUsername() + "' not found in database.");
            return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"User not found\"}")
                        .build();
        }

        // CHECK: Did the repository pull the hash from SQL?
        String storedHash = existingUser.getPasswordHash();
        String inputPlainPassword = credentials.getPasswordHash(); // Assuming this is plain text from GUI

        System.out.println("[LOGIN DEBUG] User found: " + existingUser.getUsername());
        System.out.println("[LOGIN DEBUG] Stored Hash from DB: " + (storedHash != null ? storedHash : "NULL!"));
        System.out.println("[LOGIN DEBUG] Input Password from GUI: " + inputPlainPassword);

        //Verify the password
        boolean isMatch = false;
        try {
            if (storedHash != null) {
                isMatch = SecurityUtils.verifyPassword(inputPlainPassword, storedHash);
            }
        } catch (Exception e) {
            System.err.println("[LOGIN DEBUG] EXCEPTION during verification: " + e.getMessage());
        }

        System.out.println("[LOGIN DEBUG] Password Match Result: " + isMatch);

        //Evaluate result
        if (isMatch) {
            System.out.println("[LOGIN DEBUG] SUCCESS: User '" + existingUser.getUsername() + "' logged in.");
            
            // Null the passwordhash before sending the user data 
            existingUser.setPasswordHash(null);

            // Return the whole user object
            return Response.ok(existingUser).build();
        }

        //Final Fallback for 401
        System.out.println("[LOGIN DEBUG] FAILURE: Password mismatch for user: " + credentials.getUsername());
        return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Invalid credentials\"}")
                    .build();
    }
}