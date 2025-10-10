package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.example.SystemManager;


public class SignupController extends ScreenControl {

    @FXML
    private TextField emailTextField, usernameTextField;

    @FXML
    private PasswordField passwordPasswordField;

    @FXML
    private Label signUpErrorLabel;

    @FXML
    private Button signupButton;

    private final SystemManager sm = SystemManager.getInstance();

    @Override
    public String getFxml() {
        return "/FXML/signuppage.fxml";
    }

    /**
     * This init method is just defining all the button click events for this page
     **/
    @Override
    public void init(Stage stage) {
        signUpErrorLabel.setText(""); // clear error label
    }

    @Override
    public void onDisplay(){
        passwordPasswordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onSignUpClicked();
            }
        });
        emailTextField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onSignUpClicked();
            }
        });
        usernameTextField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onSignUpClicked();
            }
        });
    }

    /**
     * This method is called when a user enters their username, password and email and then clicks the signup button.
     * The method itself checks that all 3 fields entered were valid (validity is defined in the Validation Service class)
     * and then either launches the profile page if successful or provides feedback to the user to explain why you
     * cannot sign up. If successful, it also calls to change the navigation bar to update the profile page button.
     **/
    @FXML
    public void onSignUpClicked() {
        try {
            sm.getSignupService().attemptSignup(emailTextField.getText(), passwordPasswordField.getText(), usernameTextField.getText());
            SystemManager.updateSignedIn(true);
            SystemManager.getNavigator().updateProfileButton();
            SystemManager.getNavigator().launchProfilePage();
        } catch (IllegalArgumentException e) {
            signUpErrorLabel.setText("");
            signUpErrorLabel.setText(e.getMessage());
        }
    }
}
