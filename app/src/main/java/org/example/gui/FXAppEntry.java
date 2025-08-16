package org.example.gui;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.SystemManager;

public class FXAppEntry extends Application {

    /**
     * Create a new instance of SystemManager and ScreenNavigator before launching the JavaFX application
     **/
    @Override
    public void start(Stage stage) {
        new SystemManager(new ScreenNavigator(stage));
    }
}
