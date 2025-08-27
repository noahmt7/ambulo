package org.example.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController extends ScreenControl {
    @FXML
    private BorderPane mainPage;
    @FXML
    private Button homeButton, viewTracksButton, signupLoginButton;
    private Stage stage;
    private ScreenNavigator navigator;

    @Override
    public String getFxml() {
        return "/FXML/navigation.fxml";
    }

    @Override
    public void init(Stage stage) {
        this.stage = stage;
        this.navigator = new ScreenNavigator(stage);
    }

    public void setUp(Parent root) {
        mainPage.setCenter(root);
    }

    public void test() {
        navigator.launchSignupLoginPage();
    }

    @Override
    public void onDisplay() {
    }
}
