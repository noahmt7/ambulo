package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.SystemManager;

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

    @Override
    public void init(Stage stage) {
        homeButton.setOnAction((e) -> onHomeClicked());
        viewTracksButton.setOnAction((e) -> onViewTracksClicked());
        signupLoginButton.setOnAction((e) -> onSignupLoginClicked());

        signUpButton.setOnAction((e) -> onSignUpClicked());
    }

    @Override
    public void onDisplay(){};

    @FXML
    public void onSignUpClicked() {
        if (SystemManager.getInstance().getValidationService().validateSignup(
                usernameTextField.getText(), passwordPasswordField.getText(), emailTextField.getText())) {
            SystemManager.getNavigator().launchProfilePage();
        }
    }

    @FXML
    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    @FXML
    public void onViewTracksClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    @FXML
    public void onSignupLoginClicked() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }
}
