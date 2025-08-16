package org.example.gui;

import com.sun.tools.javac.Main;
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
        MainController mainControl = new MainController();
        launchPage(mainControl, controller);
    }

    public void launchAllTracksPage() {
        ScreenControl controller = new AllTracksController();
        MainController mainControl = new MainController();
        launchPage(mainControl, controller);
    }

    public void launchSignupLoginPage() {
        System.out.println("signup button");
        ScreenControl controller = new SignupLoginController();
        MainController mainControl = new MainController();
        launchPage(mainControl, controller);
    }

    public void launchProfilePage() {
        ScreenControl controller = new ProfileController();
        MainController mainControl = new MainController();
        launchPage(mainControl, controller);
    }

    public void launchLoginPage() {
        ScreenControl controller = new LoginController();
        MainController mainControl = new MainController();
        launchPage(mainControl, controller);
    }

    public void launchTrackPage() {
        ScreenControl controller = new TrackPageController();
        MainController mainControl = new MainController();
        launchPage(mainControl, controller);
    }

    public void launchSignupPage() {
        ScreenControl controller = new SignupController();
        MainController mainControl = new MainController();
        launchPage(mainControl, controller);
    }

    /**
     * This method launches a page of the application. It uses JavaFX to load the FXML file. Then it pipes in the
     * pre-constructed (and non-injected) controller to the controllerFactory. Finally, it creates a scene from this
     * controller and binds this to this currentStage, which is displayed to the user.
     * @param controller A pre-constructed controller which the FXML loader is being forced to use
     **/
    public void launchPage(MainController controller, ScreenControl controller2) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(controller.getFxml()));
            loader.setControllerFactory(param -> controller);
            Parent root = loader.load();
            controller.init(currentStage);
            controller.loadView(currentStage, controller2); // Testing purposes only!
            Rectangle2D bounds = Screen.getPrimary().getBounds();
            currentStage.setScene(new Scene(root, bounds.getWidth(), bounds.getHeight()));
            currentStage.show();
            controller.onDisplay();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
