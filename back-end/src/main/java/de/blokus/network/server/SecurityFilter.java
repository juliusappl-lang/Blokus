// @author sdyulger
package de.blokus.network.server;

import de.blokus.network.utils.SecurityUtils;
import de.blokus.shared.User;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Provider
public class SecurityFilter implements ContainerRequestFilter {

    private final UserRepository repository = UserRepository.getDatabaseInstance();

    private static final Map<String, User> cache = new ConcurrentHashMap<>();

    @Override
    public void filter(ContainerRequestContext requestContext) {
       // bypass registration
        String path = requestContext.getUriInfo().getPath();
        // @author sagarip
        // Lets register, login and logout pass without a stored login.
        if (path.endsWith("users/register") 
            || path.endsWith("users/login")
            ||path.endsWith("users/logout")) {
                
            return; 
        }

        // Authorization header in http req
        String authHeader = requestContext.getHeaderString("Authorization");

        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            abortWithUnauthorized(requestContext);
            return;
        }
        
        try {
            String base64Credentials = authHeader.substring("Basic ".length()).trim(); //remove word basic from base64 string to get encoded data
            byte[] credDecoded = Base64.getDecoder().decode(base64Credentials); //make the base64 string into plaintext
            String credentials = new String(credDecoded);
            
            // separate username from pass
            String[] values = credentials.split(":", 2);
            if (values.length != 2){
                abortWithUnauthorized(requestContext);
                return;
            }

            String username = values[0];
            String password = values[1];

            String cacheKey = username + ":" + password;
            if (cache.containsKey(cacheKey)){
                return;
            }

            User user = repository.findByUsername(username);
            if (user == null || !SecurityUtils.verifyPassword(password, user.getPasswordHash())) {
                abortWithUnauthorized(requestContext);
                return;
            }

            cache.put(cacheKey, user);
        } catch (Exception e) {
            abortWithUnauthorized(requestContext);
        }
    }

    public static void emptyCache(String username){
        cache.entrySet().removeIf(e -> e.getKey().startsWith(username + ":"));
    }

    // if pass or user invalid - error 401 - Postman issues (405 method not allowed)
    private void abortWithUnauthorized(ContainerRequestContext requestContext) {
        requestContext.abortWith(
            Response.status(Response.Status.UNAUTHORIZED)
                    .header("WWW-Authenticate", "Basic realm=\"Blokus Game\"")
                    .entity("Authentication required.")
                    .build()
        );
    }
}