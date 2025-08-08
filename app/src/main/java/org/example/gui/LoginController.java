package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.example.SystemManager;

public class LoginController extends ScreenControl {

    @FXML
    private Button loginButton;

    @Override
    public String getFxml() {
        return "/FXML/loginpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        loginButton.setOnAction((e) -> onLogInClicked());
    }

    @Override
    public void onDisplay() {

    }

    public void onLogInClicked() {
        SystemManager.getNavigator().launchProfilePage();
    }

    @Override
    public void onDisplay() {
    }
}
