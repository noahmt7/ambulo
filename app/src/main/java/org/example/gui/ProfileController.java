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

    public void onPostClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    public void onHomeClicked() {
        SystemManager.getNavigator().launchLandingPage();
    }

    public void onViewTracksClicked() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    public void onLogOutClicked() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }

    @Override
    public void onDisplay() {}
}
