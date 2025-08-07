package org.example.gui;

import javafx.stage.Stage;

public class LandingPageController extends ScreenControl {

    @Override
    public String getFxml() {
        return "/fxml/landingpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Hello world!");
    }
}
