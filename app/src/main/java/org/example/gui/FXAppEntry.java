package org.example.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.example.SystemManager;
import javafx.geometry.Rectangle2D;

import java.io.IOException;

public class FXAppEntry extends Application {

    /**
     * Launches the main navigation bar and creates a new instances of SystemManager and ScreenNavigator
     * before launching the JavaFX application. The launch method uses JavaFX to load the FXML file. Then it pipes in
     * the pre-constructed (and non-injected) controller (ScreenNavigator) to the controllerFactory. Then, it creates a
     * scene from this controller and binds this to this currentStage, which is displayed to the user.
     **/
    @Override
    public void start(Stage stage) {
        try {
            ScreenNavigator navigation = new ScreenNavigator(stage);
            FXMLLoader navigationLoader = new FXMLLoader(getClass().getResource(navigation.getFxml()));
            navigationLoader.setControllerFactory(param -> navigation);
            Parent navRoot = navigationLoader.load();

            navigation.init(stage);
            stage.setMaximized(true);
            Scene scene = new Scene(navRoot);
            stage.setScene(scene);
            stage.show();
            new SystemManager(navigation);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
