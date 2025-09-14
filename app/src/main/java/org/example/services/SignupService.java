package org.example.services;

import kotlin.coroutines.Continuation;
import netscape.javascript.JSObject;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.User;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Signup Service Class
 * Handles data validation and calls the relevant {@link org.example.database.SupabaseAuthHelper} methods.
 */
public class SignupService {

    private final SystemManager systemManager;
    private final String alphanumeric = "^[A-Za-z0-9]*$";
    private final Pattern pattern = Pattern.compile(alphanumeric);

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
    private void validateUsername(String username) throws IllegalArgumentException {
        // check username length
        if (username.length() < 3 || username.length() > 15) {
            throw new IllegalArgumentException("Username must be between 3 and 15 characters.");
        }

        Matcher matcher = pattern.matcher(username);
        boolean isalphanumeric = matcher.find();
        if (!isalphanumeric) {
            throw new IllegalArgumentException("Username must contain alphanumeric characters.");
        }

        // check that the username is unique
        boolean available = !Boolean.parseBoolean((String) SupabaseAuthHelper.javaIsUsernameAvailable(username.strip()));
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
        validateCredentials(username, password, email);
        SupabaseAuthHelper.javaSignUpCall(email, password, username);
        storeCurrentUser();
    }

    /**
     * Calls {@link SupabaseAuthHelper#getCurrentUser(Continuation)}, 
     * Converts result JSON into User Object and stores it in the System manager by calling 
     * {@link SystemManager#setUser(User)}
     */
    public void storeCurrentUser() {
        JSONArray result = (JSONArray) new JSONTokener(String.valueOf(SupabaseAuthHelper.javaGetCurrentUser())).nextValue();
        //TODO: Add error checking if this doesn't work? 
        JSONObject userJson = (JSONObject) result.get(0);
        User user = new User(userJson);
        systemManager.setUser(user);
    }
}

