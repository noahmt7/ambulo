package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.example.SystemManager;

public class ProfileController extends ScreenControl {

    @FXML
    private Button postOneButton, postTwoButton, postThreeButton, postFourButton, postFiveButton, postSixButton;

    @FXML
    private Button homeButton, viewTracksButton, profileButton, logOutButton;

    @Override
    public String getFxml() {
        return "/FXML/profile_page.fxml";
    }

    /**
     * This init method is just defining all the button click events for this page
     **/
    @Override
    public void init(Stage stage) {
        System.out.println("Initializing ProfileController");
        postOneButton.setOnAction((e) -> onPostClicked());
        postTwoButton.setOnAction((e) -> onPostClicked());
        postThreeButton.setOnAction((e) -> onPostClicked());
        postFourButton.setOnAction((e) -> onPostClicked());
        postFiveButton.setOnAction((e) -> onPostClicked());
        postSixButton.setOnAction((e) -> onPostClicked());

        homeButton.setOnAction((e) -> onHomeClicked());
        viewTracksButton.setOnAction((e) -> onViewTracksClicked());
        logOutButton.setOnAction((e) -> onLogOutClicked());
    }

    /**
     * This method triggers when the user selects a post from their profile. This re-directs them to that specific
     * track page.
     **/
    public void onPostClicked() {
        SystemManager.getNavigator().launchTrackPage();
    }

    /**
     * This method triggers when the user selects the Home button from the nav bar. This re-directs them to our
     * home page.
     **/
    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    /**
     * This method triggers when the user selects the view tracks button from the nav bar. This re-directs them to our
     * view tracks page.
     **/
    public void onViewTracksClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    /**
     * This method triggers when the user selects the logout button from their profile. This re-directs them to our
     * signup/login page.
     **/
    public void onLogOutClicked() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }

    @Override
    public void onDisplay() {}
}
