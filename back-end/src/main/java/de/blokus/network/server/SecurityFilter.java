//@author sdyulger
package de.blokus.network.server;

import de.blokus.network.utils.SecurityUtils;
import de.blokus.shared.User;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.util.Base64;
import java.util.List;

@Provider
public class SecurityFilter implements ContainerRequestFilter {

    private final UserRepository repository = UserRepository.getDatabaseInstance();

    @Override
    public void filter(ContainerRequestContext requestContext) {
       //bypass creating an account to create an account
        String path = requestContext.getUriInfo().getPath();
        if (path.equals("users/register")|| path.equals("users/login")) {
            return; 
        }

        //Authorization header in http req
        List<String> authHeader = requestContext.getHeaders().get("Authorization");

        if (authHeader == null || authHeader.isEmpty()) {
            abortWithUnauthorized(requestContext);
            return;
        }

        //decode basic Auth (Format: "Basic [base64(user:pass)]")
        String header = authHeader.get(0);
        if (!header.startsWith("Basic ")) {
            abortWithUnauthorized(requestContext);
            return;
        }

        try {
            String base64Credentials = header.substring("Basic ".length()).trim(); //remove word basic from base64 string to get encoded data
            byte[] credDecoded = Base64.getDecoder().decode(base64Credentials); //make the base64 string into plaintext
            String credentials = new String(credDecoded);
            
            // separate username from pass
            String[] values = credentials.split(":", 2);
            String username = values[0];
            String password = values[1];

            User user = repository.findByUsername(username);
            if (user == null || !SecurityUtils.verifyPassword(password, user.getPasswordHash())) {
                abortWithUnauthorized(requestContext);
            }
        } catch (Exception e) {
            abortWithUnauthorized(requestContext);
        }
    }
    //if pass or user invalid - error 401 - Postman issues (405 method not allowed)
    private void abortWithUnauthorized(ContainerRequestContext requestContext) {
        requestContext.abortWith(
            Response.status(Response.Status.UNAUTHORIZED)
                    .header("WWW-Authenticate", "Basic realm=\"Blokus Game\"")
                    .entity("Authentication required.")
                    .build()
        );
    }
}