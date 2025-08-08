package org.example.gui;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import org.example.SystemManager;


public class SignupLoginController extends ScreenControl {
    @FXML
    private Button homeButton, viewTracksButton, signUpInButton;

    @FXML
    private Button loginButton;


    @Override
    public String getFxml() {
        return "/FXML/signupinpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Initializing SignupLoginController");
        loginButton.setOnAction((e) -> onLogInClicked());
//        signUpButton.setOnAction((e) -> onSignUpClicked());
    }

    @Override
    public void onDisplay() {

    }

    @FXML
    public void onLogInClicked() {
        SystemManager.getNavigator().launchLoginPage();
    }

    @FXML
    public void onSignUpClicked() {
        System.out.println("SIGN UP BUTTON IS CLICKED");
    }


}
