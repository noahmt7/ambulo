package org.example.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.SystemManager;

import java.io.IOException;

public class FXAppEntry extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            ScreenNavigator navigation = new ScreenNavigator(stage);
            FXMLLoader navigationLoader = new FXMLLoader(getClass().getResource(navigation.getFxml()));
            navigationLoader.setControllerFactory(param -> navigation);
            Parent navRoot = navigationLoader.load();

            navigation.init(stage);
            Scene scene = new Scene(navRoot);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.show();
            new SystemManager(navigation);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
