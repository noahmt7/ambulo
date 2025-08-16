package org.example.gui;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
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

    public void launchAllTracksPage() {
        ScreenControl controller = new AllTracksController();
        launchPage(controller);
    }

    public void launchSignupLoginPage() {
        ScreenControl controller = new SignupLoginController();
        launchPage(controller);
    }

    public void launchProfilePage() {
        ScreenControl controller = new ProfileController();
        launchPage(controller);
    }

    public void launchLoginPage() {
        ScreenControl controller = new LoginController();
        launchPage(controller);
    }

    public void launchTrackPage() {
        ScreenControl controller = new TrackPageController();
        launchPage(controller);
    }

    public void launchSignupPage() {
        ScreenControl controller = new SignupController();
        launchPage(controller);
    }

    /**
     * This method launches a page of the application. It uses JavaFX to load the FXML file. Then it pipes in the
     * pre-constructed (and non-injected) controller to the controllerFactory. Finally, it creates a scene from this
     * controller and binds this to this currentStage, which is displayed to the user.
     * @param controller A pre-constructed controller which the FXML loader is being forced to use
     **/
    public void launchPage(ScreenControl controller) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(controller.getFxml()));
            loader.setControllerFactory(param -> controller);
            Parent root = loader.load();
            controller.init(currentStage); //TODO: Why pass in stage to this method? Update JavaDocs accordingly
            Rectangle2D bounds = Screen.getPrimary().getBounds();
            currentStage.setScene(new Scene(root, bounds.getWidth(), bounds.getHeight()));
            currentStage.show();

            controller.onDisplay();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
