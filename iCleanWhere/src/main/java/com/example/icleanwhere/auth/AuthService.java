package com.example.icleanwhere.auth;

import com.example.icleanwhere.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mindrot.jbcrypt.BCrypt;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AuthService {
    private static final File USER_FILE = new File(System.getProperty("user.home"), ".icleanwhere/users.json");
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        USER_FILE.getParentFile().mkdirs();
    }

    private static List<User> loadUsers() {
        if (!USER_FILE.exists()) return new ArrayList<>();
        try {
            return mapper.readValue(USER_FILE, mapper.getTypeFactory().constructCollectionType(List.class, User.class));
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private static void saveUsers(List<User> users) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(USER_FILE, users);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean signUp(String email, String password, String role) {
        List<User> users = loadUsers();
        if (users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email))) {
            return false; // email already exists
        }
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        users.add(new User(email, hash, role));
        saveUsers(users);
        return true;
    }

    public static User login(String email, String password) {
        List<User> users = loadUsers();
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email) && BCrypt.checkpw(password, user.getPasswordHash())) {
                return user;
            }
        }
        return null;
    }

    public static boolean isFirstUser() {
        return loadUsers().isEmpty();
    }
}