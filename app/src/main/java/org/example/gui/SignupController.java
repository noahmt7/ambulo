package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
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
    private TextField usernameTextField, emailTextField;

    @FXML
    private PasswordField passwordPasswordField;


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
        System.out.println("testing new Kotlin script");
        String functionStr = "selecttrack";
        SupabaseAuthHelper
                .javaSignUpCall(emailTextField.getText(), passwordPasswordField.getText())
                .subscribe();
        SupabaseAuthHelper
                .javaQueryDB(functionStr)
                .subscribe(result -> {
                            // ✅ You can access `result` here safely
                    JSONArray jArray = (JSONArray) new JSONTokener(String.valueOf(result)).nextValue();
                    JSONObject jObject = (JSONObject) jArray.get(0);
                    System.out.print(jObject.get("name"));
                });
        if (SystemManager.getInstance().getValidationService().validateSignup(
                usernameTextField.getText(), passwordPasswordField.getText(), emailTextField.getText())) {
            SystemManager.getNavigator().launchProfilePage();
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
