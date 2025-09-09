package org.example.services;

import kotlin.coroutines.Continuation;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.User;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

public class LoginService {
    private final SystemManager systemManager;

    /**
     * Constructor for SignupService
     * @param systemManager Ambulo's SystemManager
     */
    public LoginService(SystemManager systemManager) {
        this.systemManager = systemManager;

    }

    /**
     * Checks that the User has filled in all fields.
     * @param password the inputted password
     * @param email the inputted email
     */
    public void validateCredentials(String email, String password) {
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Please fill in all fields.");
        }
    }

    /**
     * Attempts to sign up an User with the given credentials by calling
     * {@link #validateCredentials(String, String)} and
     * {@link SupabaseAuthHelper#javaSignUpCall(String, String, String)}
     * @param email the inputted email
     * @param password the inputted password
     */
    public void attemptLogin(String email, String password) throws IllegalArgumentException {
        validateCredentials(email, password);
        SupabaseAuthHelper.javaLogInCall(email, password);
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
