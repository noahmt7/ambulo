package org.example.services;

import org.example.SystemManager;

import java.util.Map;

public class ValidationService {

    private final SystemManager systemManager;

    public ValidationService(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    public boolean validateLogin(String username, String password) {
        Map<String, String> usersMap = systemManager.getUsersMap();
        for (Map.Entry<String, String> entry: usersMap.entrySet()) {
            if (entry.getKey().equals(username)) {
                if (entry.getValue().equals(password)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean validateSignup(String username, String password, String email) {
        if (validateCriteria(username, password, email) && validateUniqueness(username)) {
            addUser(username, password);
            return true;
        }
        return false;
    }

    public boolean validateCriteria(String username, String password, String email) {
        if (!username.isBlank() && !password.isBlank() && !email.isBlank()) {
            return true;
        }
        System.out.println("Fill in all fields!");
        return false;
    }

//    In future store email too. (Use User class).
    public boolean validateUniqueness(String username) {
        Map<String, String> usersMap = systemManager.getUsersMap();
        for (Map.Entry<String, String> entry: usersMap.entrySet()) {
            if (entry.getKey() == username) {
                System.out.println("Username is not unique");
                return false;
            }
        }
        return true;
    }

    public void addUser(String username, String password) {
        Map<String, String> usersMap = systemManager.getUsersMap();
        usersMap.put(username, password);
    }
}
