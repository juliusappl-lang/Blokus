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
        //Fetch user from the SQL database
        User existingUser = repository.findByUsername(credentials.getUsername());

        //Check if user exists and verify the hashed password
        if (existingUser != null && SecurityUtils.verifyPassword(credentials.getPasswordHash(), existingUser.getPasswordHash())) {
            
            //null passwordhash before sending the user data for security
            existingUser.setPasswordHash(null);

            //return the whole user object
            return Response.ok(existingUser).build();
        }

        //401 - username or pass dont match
        return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Invalid credentials\"}")
                    .build();
    }
}