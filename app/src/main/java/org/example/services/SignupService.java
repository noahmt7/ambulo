package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;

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
     * @param username the inputted username
     * @param password the inputted password
     * @param email the inputted email
     */
    public void validateCredentials(String username, String password, String email) {
        if (username.isBlank() || password.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException("Please fill in all fields.");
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

        // TODO: if successful, get user and create it - store active user in system manager
    }

}
