package org.example.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.SystemManager;

import java.io.IOException;

public class ScreenNavigator extends ScreenControl {

    @FXML
    private BorderPane mainPane;
    @FXML
    private Button homeButton, viewTracksButton, signupLoginButton;
    @FXML
    private HBox homeButtonHBox, viewTracksButtonHBox, signupLoginButtonHBox;

    private static Stage currentStage;
    public static ScreenControl controller;

    @Override
    public String getFxml() {
        return "/FXML/navigation.fxml";
    }

    @Override
    public void init(Stage stage) {
    }

    /**
     * Method that sets up the action events for when each navigation bar is pressed.
     */
    @Override
    public void onDisplay() {
        homeButton.setOnAction((e) -> launchLandingPage());
        viewTracksButton.setOnAction((e) -> allTracksCheck());
        signupLoginButton.setOnAction((e) -> signupProfileCheck());
    }

    /**
     * Initialiser for the ScreenNavigator controller
     * @param stage, the current stage that the navigator bar is set up on
     */
    public ScreenNavigator(Stage stage) {
        currentStage = stage;
    }

    /**
     * This method checks whether the user is signed in or not. If they are signed in, they are directed
     * to launch their profile page otherwise they are redirected to the sign-in page.
     */
    private void signupProfileCheck() {
        if (SystemManager.getSignedIn()) {
            launchProfilePage();
        } else {
            launchSignupLoginPage();
        }
    }

    /**
     * This method checks whether the user is signed in or not. If they are signed in, they are directed
     * to launch the all tracks page otherwise they are redirected to the sign-in page.
     */
    private void allTracksCheck() {
        if (SystemManager.getSignedIn()) {
            launchAllTracksPage();
        } else {
            launchSignupLoginPage();
        }
    }
    /**
     * Method that updates what text the signup/ profile button is displayed as based on whether
     * the user is logged-in or not.
     */
    protected void updateProfileButton() {
        if (SystemManager.getSignedIn()) {
            signupLoginButton.setText("Tō | Profile");
        } else {
            signupLoginButton.setText("Sign Up/ Log In");
        }
    }

    /**
     * This method calls the to launch the landing page.
     */
    public void launchLandingPage() {
        ScreenControl controller = new LandingPageController();
        launchPage(controller);
        homeButtonHBox.setStyle("-fx-background-color: #ffbf32");
        viewTracksButtonHBox.setStyle("");
        signupLoginButtonHBox.setStyle("");
    }

    /**
     * This method calls the to launch the all tracks page
     */
    public void launchAllTracksPage() {
        ScreenControl controller = new AllTracksController();
        launchPage(controller);
        homeButtonHBox.setStyle("");
        viewTracksButtonHBox.setStyle("-fx-background-color: #fa8148");
        signupLoginButtonHBox.setStyle("");
    }

    /**
     * This method calls the to launch the signup/login page.
     */
    public void launchSignupLoginPage() {
        ScreenControl controller = new SignupLoginController();
        launchPage(controller);
        homeButtonHBox.setStyle("");
        viewTracksButtonHBox.setStyle("");
        signupLoginButtonHBox.setStyle("-fx-background-color: #009053");
    }

    /**
     * This method calls the to launch the users profile page.
     */
    public void launchProfilePage() {
        ScreenControl controller = new ProfileController();
        launchPage(controller);
        homeButtonHBox.setStyle("");
        viewTracksButtonHBox.setStyle("");
        signupLoginButtonHBox.setStyle("-fx-background-color: #009053");
    }

    /**
     * This method calls the to launch the login page.
     */
    public void launchLoginPage() {
        ScreenControl controller = new LoginController();
        launchPage(controller);
        homeButtonHBox.setStyle("");
        viewTracksButtonHBox.setStyle("");
        signupLoginButtonHBox.setStyle("-fx-background-color: #009053");
    }

    /**
     * This method calls the to launch an individual track page.
     */
    public void launchTrackPage() {
        ScreenControl controller = new TrackPageController();
        launchPage(controller);
        homeButtonHBox.setStyle("");
        viewTracksButtonHBox.setStyle("-fx-background-color: #fa8148");
        signupLoginButtonHBox.setStyle("");

    }

    /**
     * This method calls the to launch the individual signup page.
     */
    public void launchSignupPage() {
        ScreenControl controller = new SignupController();
        launchPage(controller);
        homeButtonHBox.setStyle("");
        viewTracksButtonHBox.setStyle("");
        signupLoginButtonHBox.setStyle("-fx-background-color: #009053");
    }

    /**
     * This method calls the to launch the moderation page.
     */
    public void launchModerationPage() {
        ScreenControl controller = new ModerationPageController();
        launchPage(controller);
    }

    public static ScreenControl getController() {
        return controller;
    }

    /**
     * This method launches a page of the application into the main pane of the navigation page. It uses JavaFX to
     * load the FXML file. Then it pipes in the pre-constructed (and non-injected) controller to the controllerFactory.
     * Then, it sets the new loaded file to be displayed the center of the navigations mainPane. Finally, it calls the
     * controllers initialising methods.
     * @param controller A pre-constructed controller which the FXML loader is being forced to use
     **/
    private void launchPage(ScreenControl controller) {
        try {
            FXMLLoader load = new FXMLLoader(getClass().getResource(controller.getFxml()));
            load.setControllerFactory(param -> controller);
            Parent mainRoot = load.load();
            mainPane.setCenter(mainRoot);
            controller.init(currentStage);
            controller.onDisplay();
            this.controller = controller;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
