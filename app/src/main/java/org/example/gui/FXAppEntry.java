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
     * Create a new instance of SystemManager and ScreenNavigator before launching the JavaFX application
     **/
    @Override
    public void start(Stage stage) throws IOException {
        try {
            ScreenNavigator navigation = new ScreenNavigator(stage);
            FXMLLoader navigationLoader = new FXMLLoader(getClass().getResource(navigation.getFxml()));
            navigationLoader.setControllerFactory(param -> navigation);
            Parent navRoot = navigationLoader.load();

            navigation.init(stage);
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            stage.setX(screenBounds.getMinX());
            stage.setY(screenBounds.getMinY());
            stage.setWidth(screenBounds.getWidth());
            stage.setHeight(screenBounds.getHeight());
            Scene scene = new Scene(navRoot, screenBounds.getWidth(), screenBounds.getHeight());
            System.out.println(screenBounds.getWidth() + "+height" + screenBounds.getHeight());
            stage.setScene(scene);
            stage.show();
            new SystemManager(navigation);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
