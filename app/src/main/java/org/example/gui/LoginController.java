package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;

public class LoginController extends ScreenControl {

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

    private final SystemManager sm = SystemManager.getInstance();

    /**
     * This init method is just defining the button events for this login page
     **/
    @Override
    public void init(Stage stage) {
        logInErrorLabel.setText(""); // clear the error label
    }

    /**
     * This display method initialises the login button to be functional when clicked.
     */
    @Override
    public void onDisplay() {
        loginButton.setOnAction((e) -> onLogInClicked());
        passwordPasswordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onLogInClicked();
                loginButton.setStyle("-fx-background-color: #15251C");
            }
        });
        emailTextField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onLogInClicked();
                loginButton.setStyle("-fx-background-color: #15251C");
            }
        });
    }

    /**
     * This method triggers when the user clicks login. The users entered credentials are checked against the stored data
     * and if they are correct, the user is taken to their Profile. If the user did not enter the right sign in details
     * they will not be signed in. If successful, the method also calls to change the navigation bar to update the
     * profile page button.
     **/
    @FXML
    public void onLogInClicked() {
        try {
            sm.getLoginService().attemptLogin(emailTextField.getText(), passwordPasswordField.getText());
            SupabaseAuthHelper
                    .javaLogInCall(emailTextField.getText(), passwordPasswordField.getText());

            // TODO: Get the User and Store it in a Model
            SystemManager.updateSignedIn(true);
            SystemManager.getNavigator().updateProfileButton();
            SystemManager.getNavigator().launchProfilePage();
        } catch (IllegalArgumentException e) {
            logInErrorLabel.setText(e.getMessage());
        }
    }
}
