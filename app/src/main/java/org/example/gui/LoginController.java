package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.SystemManager;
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

    @FXML
    public void onLogInClicked() {
        if (SystemManager.getInstance().getValidationService().validateLogin(usernameTextField.getText(), passwordPasswordField.getText())) {
            SystemManager.getNavigator().launchProfilePage();
        } else {
            System.out.println("Incorrect username or password!");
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
