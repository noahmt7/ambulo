package org.example.gui;

import javafx.application.Application;
import javafx.stage.Stage;

public class FXAppEntry extends Application {

    @Override
    public void start(Stage stage) {
        new SystemManager(new SystemNavigator(stage));
    }
}
