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
    private MainController mainControl;

    public ScreenNavigator(Stage stage) {
        currentStage = stage;
        mainControl = new MainController();
    }

    public void launchLandingPage() {
        ScreenControl controller = new LandingPageController();
        launchPage(mainControl, controller);
    }

    public void launchAllTracksPage() {
        ScreenControl controller = new AllTracksController();
        launchPage(mainControl, controller);
    }

    public void launchSignupLoginPage() {
        System.out.println("signup button");
        ScreenControl controller = new SignupLoginController();
        launchPage(mainControl, controller);
    }

    public void launchProfilePage() {
        ScreenControl controller = new ProfileController();
        launchPage(mainControl, controller);
    }

    public void launchLoginPage() {
        ScreenControl controller = new LoginController();
        launchPage(mainControl, controller);
    }

    public void launchTrackPage() {
        ScreenControl controller = new TrackPageController();
        launchPage(mainControl, controller);
    }

    public void launchSignupPage() {
        ScreenControl controller = new SignupController();
        launchPage(mainControl, controller);
    }

    /**
     * This method launches a page of the application. It uses JavaFX to load the FXML file. Then it pipes in the
     * pre-constructed (and non-injected) controller to the controllerFactory. Finally, it creates a scene from this
     * controller and binds this to this currentStage, which is displayed to the user.
     * @param mainControl A pre-constructed controller which the FXML loader is being forced to use
     **/
    public void launchPage(MainController mainControl, ScreenControl controller2) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(mainControl.getFxml()));
            loader.setControllerFactory(param -> mainControl);
            Parent navRoot = loader.load();
            mainControl.init(currentStage);

            FXMLLoader load = new FXMLLoader(getClass().getResource(controller2.getFxml()));
            load.setControllerFactory(param -> controller2);
            Parent mainRoot = load.load();
            mainControl.setUp(mainRoot);

            //controller.loadView(currentStage, controller2); // Testing purposes only!
            Rectangle2D bounds = Screen.getPrimary().getBounds();
            System.out.println(bounds.getWidth());
            System.out.println(bounds.getHeight());
            currentStage.setScene(new Scene(navRoot));
            currentStage.setMaximized(true);
            currentStage.show();
            System.out.println("navRoot: " + navRoot.getBoundsInParent());
            System.out.println("mainRoot: " + mainRoot.getBoundsInParent());
            mainControl.onDisplay();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
