package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.services.LoginService;
import org.example.services.SignupService;
import org.example.services.ValidationService;

public class LoginController extends ScreenControl {

    @FXML
    private Button homeButton, viewTracksButton, signupLoginButton;

    @FXML
    private Button loginButton;

    @FXML
    private TextField emailTextField;

    @FXML
    private PasswordField passwordPasswordField;

    @FXML
    private Label logInErrorLabel;

    @Override
    public String getFxml() {
        return "/FXML/loginpage.fxml";
    }

    private LoginService loginService;

    /**
     * This init method is just defining the button events for this login page
     **/
    @Override
    public void init(Stage stage) {
        loginService = new LoginService(SystemManager.getInstance());

        homeButton.setOnAction((e) -> onHomeClicked());
        viewTracksButton.setOnAction((e) -> onViewTracksClicked());
        signupLoginButton.setOnAction((e) -> onSignupLoginClicked());
        loginButton.setOnAction((e) -> onLogInClicked());

        logInErrorLabel.setText(""); // clear the error label
    }

    @Override
    public void onDisplay() {

    }

    /**
     * This method triggers when the user clicks login. The users entered credentials are checked against the stored data
     * and if they are correct, the user is taken to their Profile. If the user did not enter the right sign in details
     * they will not be signed in.
     **/
    @FXML
    public void onLogInClicked() {
        try {
            loginService.attemptLogin(emailTextField.getText(), passwordPasswordField.getText());
            SupabaseAuthHelper
                    .javaLogInCall(emailTextField.getText(), passwordPasswordField.getText());

            // TODO: Get the User and Store it in a Model
            SystemManager.getNavigator().launchProfilePage();
        }
        catch (IllegalArgumentException e) {
            logInErrorLabel.setText(e.getMessage());
        }
    }

    /**
     * This method triggers when the user selects the Home button from the nav bar. This re-directs them to our
     * home page.
     **/
    @FXML
    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    /**
     * This method triggers when the user selects the View Tracks button from the nav bar. This re-directs them to our
     * all tracks page.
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
