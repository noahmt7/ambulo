package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import org.example.SystemManager;


public class SignupLoginController extends ScreenControl {
    @FXML
    private Button homeButton, viewTracksButton;

    @FXML
    private Button loginButton, signupButton;

    @Override
    public String getFxml() {
        return "/FXML/signupinpage2.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Initializing SignupLoginController");

        //homeButton.setOnAction((e) -> onHomeClicked());
        //viewTracksButton.setOnAction((e) -> onViewTracksClicked());

        loginButton.setOnAction((e) -> onLogInClicked());
        signupButton.setOnAction((e) -> onSignUpClicked());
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
        SystemManager.getNavigator().launchSignupPage();
    }

    @FXML
    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    @FXML
    public void onViewTracksClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }


}
