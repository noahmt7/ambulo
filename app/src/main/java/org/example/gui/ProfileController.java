package org.example.gui;

import javafx.stage.Stage;

public class ProfileController extends ScreenControl {
    @Override
    public String getFxml() {
        return "/FXML/profile_page.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Initializing ProfileController");
    }

    @Override
    public void onDisplay() {

    }
}
