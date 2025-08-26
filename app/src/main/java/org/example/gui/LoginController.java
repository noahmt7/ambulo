package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.services.ValidationService;

public class LoginController extends ScreenControl {

    @FXML
    private Button homeButton, viewTracksButton, signupLoginButton;

    @FXML
    private Button loginButton;

    @FXML
    private TextField usernameTextField;

    @FXML
    private PasswordField passwordPasswordField;

    @Override
    public String getFxml() {
        return "/FXML/loginpage.fxml";
    }

    /**
     * This init method is just defining the button events for this login page
     **/
    @Override
    public void init(Stage stage) {
        homeButton.setOnAction((e) -> onHomeClicked());
        viewTracksButton.setOnAction((e) -> onViewTracksClicked());
        signupLoginButton.setOnAction((e) -> onSignupLoginClicked());

        loginButton.setOnAction((e) -> onLogInClicked());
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
        // TODO: Change this to email
        SupabaseAuthHelper
                .javaLogInCall(usernameTextField.getText(), passwordPasswordField.getText())
                .subscribe();




        /*if (SystemManager.getInstance().getValidationService().validateLogin(usernameTextField.getText(), passwordPasswordField.getText())) {
            SystemManager.getNavigator().launchProfilePage();
        } else {
            System.out.println("Incorrect username or password!");
        }*/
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
