package org.example.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ScreenNavigator {
    private static Stage currentStage;

    public ScreenNavigator(Stage stage) {
        currentStage = stage;
    }

    public void launchLandingPage() {
        ScreenControl controller = new LandingPageController();
        launchPage(controller);
    }

    /**
     * This method launches a page of the application. It uses JavaFX to load the FXML file. Then it creates a new
     * controller using a controller factory to explicitly create the argument controller. Finally, it creates a scene
     * and binds this to this currentStage, which is displayed to the user.
     * @param controller specifies the instance of the controller which is being loaded
     **/
    public void launchPage(ScreenControl controller) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(controller.getFxml()));
            loader.setControllerFactory(param -> controller);
            Parent root = loader.load();
            controller.init(currentStage); // This just prints out "Hello World", testing purposes only!
            currentStage.setScene(new Scene(root));
            currentStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
