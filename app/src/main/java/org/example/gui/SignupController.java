package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import kotlinx.serialization.json.*;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.List;

public class SignupController extends ScreenControl {

    @FXML
    private Button homeButton, viewTracksButton, signupLoginButton, signUpButton;

    @FXML
    private TextField emailTextField, usernameTextField;

    @FXML
    private PasswordField passwordPasswordField;

    @FXML
    private Label signUpErrorLabel;


    @Override
    public String getFxml() {
        return "/FXML/signuppage.fxml";
    }

    /**
     * This init method is just defining all the button click events for this page
     **/
    @Override
    public void init(Stage stage) {
        homeButton.setOnAction((e) -> onHomeClicked());
        viewTracksButton.setOnAction((e) -> onViewTracksClicked());
        signupLoginButton.setOnAction((e) -> onSignupLoginClicked());
        signUpButton.setOnAction((e) -> onSignUpClicked());

        signUpErrorLabel.setText(""); // clear error label
    }

    @Override
    public void onDisplay(){};

    /**
     * This method is called when a user enters their username, password and email and then clicks the signup button.
     * The method itself checks that all 3 fields entered were valid (validity is defined in the Validation Service class)
     * and then either launches the profile page if successful or provides feedback to the user to explain why you
     * cannot sign up.
     **/
    @FXML
    public void onSignUpClicked() {
        try {
            SupabaseAuthHelper
                    .javaSignUpCall(emailTextField.getText(), passwordPasswordField.getText(), usernameTextField.getText());
            // TODO: Make Service Class and Ensure Username field is Never Null
            // TODO: Get the User and Store it in a Model
            SystemManager.getNavigator().launchProfilePage();
        } catch (IllegalArgumentException e) {
            signUpErrorLabel.setText(e.getMessage());
        }
    }

    /**
     * This method triggers when the user selects the Home button from the nav bar. This re-directs them to our
     * landing page.
     **/
    @FXML
    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    /**
     * This method triggers when the user selects the view tracks button from the nav bar. This re-directs them to our
     * All Tracks page.
     **/
    @FXML
    public void onViewTracksClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    /**
     * This method triggers when the user selects the Signup/Login button from the nav bar. This re-directs them to our
     * signup/login page.
     **/
    @FXML
    public void onSignupLoginClicked() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }
}
