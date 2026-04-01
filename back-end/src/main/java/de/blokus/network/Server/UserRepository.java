//@author sdyulger
package de.blokus.network.server;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.blokus.shared.User;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private final String FILE_PATH = "users.json";

    //Java objects to json conversion
    private final ObjectMapper mapper = new ObjectMapper();
    //copy of all registered users
    private List<User> userList;

    public UserRepository() {
        this.userList = loadUsersFromFile();
    }

    private List<User> loadUsersFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return new ArrayList<>(); //return empty list if no file exists 
        }
        try {
            // parse json into a java list of users, checked on object type preference
            return mapper.readValue(file, new TypeReference<List<User>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    //prevents collision of two people register at same time 
    public synchronized void addUser(User user) {
        userList.add(user);
        saveUsersToFile();
    }

    public synchronized User findByUsername(String username) {
        return userList.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    private void saveUsersToFile() {
        try {
            //json formatting when saving users
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(FILE_PATH), userList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
