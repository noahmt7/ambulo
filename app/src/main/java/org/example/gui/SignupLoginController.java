package org.example.gui;

import javafx.stage.Stage;

public class SignupLoginController extends ScreenControl {

    public String getFxml() {
        return "/FXML/signupinpage.fxml";
    }

    public void init(Stage stage) {
        System.out.println("Initializing SignupLoginController");
    }

}
