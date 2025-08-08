package org.example.gui;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.Button;



public class SignupLoginController extends ScreenControl {
    @FXML
    private Button homeButton, viewTracksButton, signUpInButton;

//    @FXML
//    private Button logInButton, signUpButton;


    @Override
    public String getFxml() {
        return "/FXML/signupinpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Initializing SignupLoginController");
//        logInButton.setOnAction((e) -> onLogInClicked());
//        signUpButton.setOnAction((e) -> onSignUpClicked());
    }

    @Override
    public void onDisplay() {

    }

    @FXML
    public void onLogInClicked() {
        System.out.println("LOGIN BUTTON IS CLICKED");
    }

    @FXML
    public void onSignUpClicked() {
        System.out.println("SIGN UP BUTTON IS CLICKED");
    }


}
