package org.example.services;

import netscape.javascript.JSObject;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.User;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/**
 * Signup Service Class
 * Handles data validation and calls the relevant {@link org.example.database.SupabaseAuthHelper} methods.
 */
public class SignupService {

    private final SystemManager systemManager;

    /**
     * Constructor for SignupService
     * @param systemManager Ambulo's SystemManager
     */
    public SignupService(SystemManager systemManager) {
        this.systemManager = systemManager;

    }

    /**
     * Helper function of {@link #attemptSignup(String, String, String)}
     * Checks that the User has filled in all fields.
     * If Username field isn't blank, call {@link #validateUsername(String)}
     * @param username the inputted username
     * @param password the inputted password
     * @param email the inputted email
     */
    public void validateCredentials(String username, String password, String email) {
        if (username.isBlank() || password.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException("Please fill in all fields.");
        }

        if (!username.isBlank()) {
            validateUsername(username);
        }
    }

    /**
     * Helper function of {@link #validateCredentials(String, String, String)}
     * Checks if the given Username is taken
     * @param username the inputted username
     */
    private void validateUsername(String username) {
        // check that the username is unique
        boolean available = Boolean.parseBoolean((String) SupabaseAuthHelper.javaIsUsernameAvailable(username.strip()));
        if (!available) {
            throw new IllegalArgumentException("Username is not available.");
        }
    }

    /**
     * Attempts to sign up an User with the given credentials by calling
     * {@link #validateCredentials(String, String, String)} and
     * {@link SupabaseAuthHelper#javaSignUpCall(String, String, String)}
     * @param email the inputted email
     * @param password the inputted password
     * @param username the inputted username
     */
    public void attemptSignup(String email, String password, String username) throws IllegalArgumentException {
        validateCredentials(email, password, username);
        SupabaseAuthHelper.javaSignUpCall(email, password, username);

        // TODO: Store User in System Manager, Make a Separate Function for this
        JSONArray result = (JSONArray) new JSONTokener(String.valueOf(SupabaseAuthHelper.javaGetCurrentUser())).nextValue();
        JSONObject userJson = (JSONObject) result.get(0);
        User user = new User(userJson);
        System.out.println("User: " + user.getUsername());
    }

}

