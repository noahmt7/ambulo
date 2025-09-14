package org.example.gui;

import com.sun.tools.javac.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;

import java.io.IOException;

public class ScreenNavigator extends ScreenControl {

    @FXML
    private BorderPane mainPane;

    @FXML
    private ScrollPane contentScrollPane;

    private static Stage currentStage;

    @Override
    public String getFxml() {
        return "/FXML/navigation.fxml";
    }

    @Override
    public void init(Stage stage) {
        this.currentStage = stage;
    }

    @Override
    public void onDisplay() {
    }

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

            FXMLLoader load = new FXMLLoader(getClass().getResource(controller.getFxml()));
            load.setControllerFactory(param -> controller);
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            Parent mainRoot = load.load();
            mainRoot.prefWidth(bounds.getWidth());
            mainPane.setCenter(mainRoot);
            controller.init(currentStage);
            controller.onDisplay();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
