//@author sdyulger
package de.blokus.network;
 
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import de.blokus.network.server.UserResource;
import de.blokus.network.server.UserRepository;
 
import javax.ws.rs.core.Response;
 
import de.blokus.shared.User;

class UserResourceTest {
 
    private final UserResource resource = new UserResource();
    private final UserRepository repository = UserRepository.getDatabaseInstance();
 
    private static final String TEST_USERNAME = "test_user_resource_junit";
    private static final String TEST_PASSWORD = "securePass123";
 
    @AfterEach
    void cleanup() throws Exception {
        User user = repository.findByUsername(TEST_USERNAME);
        if (user != null) {
            repository.deleteUser(user.getPlayerID());
        }
    }
 
    @Test
    void testRegister_success() throws Exception {
        User input = new User();
        input.setUsername(TEST_USERNAME);
        input.setPasswordHash(TEST_PASSWORD);
 
        Response response = resource.register(input);
 
        assertEquals(201, response.getStatus());
    }
 
    @Test
    void testRegister_duplicateUser_returnsConflict() throws Exception {
        User input = new User();
        input.setUsername(TEST_USERNAME);
        input.setPasswordHash(TEST_PASSWORD);
 
        resource.register(input);
 
        Response response = resource.register(input);
 
        assertEquals(409, response.getStatus());
    }
 
    @Test
    void testRegister_shortPassword_returnsBadRequest() throws Exception {
        User input = new User();
        input.setUsername(TEST_USERNAME);
        input.setPasswordHash("abc");
 
        Response response = resource.register(input);
 
        assertEquals(400, response.getStatus());
    }
 
    @Test
    void testRegister_thenLogin_success() throws Exception {
        User input = new User();
        input.setUsername(TEST_USERNAME);
        input.setPasswordHash(TEST_PASSWORD);
        resource.register(input);
 
        User credentials = new User();
        credentials.setUsername(TEST_USERNAME);
        credentials.setPasswordHash(TEST_PASSWORD);
 
        Response response = resource.login(credentials);
 
        assertEquals(200, response.getStatus());
        repository.logout(TEST_USERNAME);
    }
 
    @Test
    void testLogin_wrongPassword_returnsUnauthorized() throws Exception {
        User input = new User();
        input.setUsername(TEST_USERNAME);
        input.setPasswordHash(TEST_PASSWORD);
        resource.register(input);
 
        User credentials = new User();
        credentials.setUsername(TEST_USERNAME);
        credentials.setPasswordHash("wrongPassword");
 
        Response response = resource.login(credentials);
 
        assertEquals(401, response.getStatus());
    }
 
    @Test
    void testLogin_unknownUser_returnsUnauthorized() throws Exception {
        User credentials = new User();
        credentials.setUsername("nonexistent_user_xyz");
        credentials.setPasswordHash("somePassword");
 
        Response response = resource.login(credentials);
 
        assertEquals(401, response.getStatus());
    }
}