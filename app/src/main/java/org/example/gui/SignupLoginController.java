package org.example.gui;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import org.example.SystemManager;


public class SignupLoginController extends ScreenControl {

    @FXML
    private Button loginButton, signupButton;

    @Override
    public String getFxml() {
        return "/FXML/signupinpage.fxml";
    }


    /**
     * This init method is just defining all the button click events for this page
     **/
    @Override
    public void init(Stage stage) {
        System.out.println("Initializing SignUp/ LogIn Controller");

    }

    @Override
    public void onDisplay() {
        loginButton.setOnAction((e) -> onLogInClicked());
        signupButton.setOnAction((e) -> onSignUpClicked());
        loginButton.getStyleClass().add("signup-login__button");
        signupButton.getStyleClass().add("signup-login__button");
    }

    /**
     * This method triggers when the user selects the Login button from the current window. This re-directs them to our
     * login page.
     **/
    @FXML
    public void onLogInClicked() {
        SystemManager.getNavigator().launchLoginPage();
    }


    /**
     * This method triggers when the user selects the Sign Up button from the current window. This re-directs them to our
     * signup page.
     **/
    @FXML
    public void onSignUpClicked() {
        SystemManager.getNavigator().launchSignupPage();
    }

}
