package org.example.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

import static java.awt.SystemColor.control;

public class ScreenNavigator {
    private static Stage currentStage;

    public ScreenNavigator(Stage stage) {
        currentStage = stage;
    }

    public void launchLandingPage() {
        ScreenControl controller = new LandingPageController();
        launchPage(controller);
    }

    public void launchPage(ScreenControl controller) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(controller.getFxml()));
            loader.setControllerFactory(param -> controller);
            Parent root = loader.load();
            controller.init(currentStage);
            currentStage.setScene(new Scene(root));
            currentStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
