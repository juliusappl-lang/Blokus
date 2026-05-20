package de.blokus.network.server;

import de.blokus.network.utils.SecurityUtils;
import de.blokus.shared.User;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

/**
 * JAX-RS request filter that enforces HTTP Basic authentication on all endpoints
 * except register, login and logout. Verified credentials are cached to avoid
 * repeated database lookups.
 *
 * @author sdyulger
 */
@Provider
public class SecurityFilter implements ContainerRequestFilter {

    private final UserRepository repository = UserRepository.getDatabaseInstance();

    private static final Map<String, User> cache = new ConcurrentHashMap<>();

    /**
     * Intercepts every incoming request and verifies the Basic auth header.
     * Lets register, login and logout pass without credentials.
     * Aborts with 401 if the header is missing, malformed or the credentials are invalid.
     *
     * @author sdyulger
     * @author sagarip
     */
    @Override
    public void filter(ContainerRequestContext requestContext) {
        String path = requestContext.getUriInfo().getPath();
        if (path.endsWith("users/register")
            || path.endsWith("users/login")
            || path.endsWith("users/logout")) {
            return;
        }

        String authHeader = requestContext.getHeaderString("Authorization");

        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            abortWithUnauthorized(requestContext);
            return;
        }

        try {
            String base64Credentials = authHeader.substring("Basic ".length()).trim();
            byte[] credDecoded = Base64.getDecoder().decode(base64Credentials);
            String credentials = new String(credDecoded);

            String[] values = credentials.split(":", 2);
            if (values.length != 2) {
                abortWithUnauthorized(requestContext);
                return;
            }

            String username = values[0];
            String password = values[1];

            String cacheKey = username + ":" + password;
            if (cache.containsKey(cacheKey)) {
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

    /**
     * Removes all cached entries for the given username so the next request
     * is re-verified against the database.
     *
     * @author sdyulger
     */
    public static void emptyCache(String username) {
        cache.entrySet().removeIf(e -> e.getKey().startsWith(username + ":"));
    }

    /**
     * Aborts the request with a 401 Unauthorized response and a WWW-Authenticate header.
     *
     * @author sdyulger
     */
    private void abortWithUnauthorized(ContainerRequestContext requestContext) {
        requestContext.abortWith(
            Response.status(Response.Status.UNAUTHORIZED)
                    .header("WWW-Authenticate", "Basic realm=\"Blokus Game\"")
                    .entity("Authentication required.")
                    .build()
        );
    }
}