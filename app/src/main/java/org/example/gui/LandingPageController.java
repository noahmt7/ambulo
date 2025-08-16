package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.SystemManager;

import java.util.HashMap;

public class LandingPageController extends ScreenControl {

    @FXML
    private Button homeButton, viewTracksButton, signUpLoginButton, prevReviewButton, nextReviewButton;

    @FXML
    private HBox review1Hbox, review2Hbox, review3Hbox, review4Hbox, review5Hbox;

    HashMap<Integer, HBox> hboxIndex = new  HashMap<>();
    int currentIndex = 0;

    @Override
    public String getFxml() {
        return "/FXML/landingpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Initializing LandingPageController");
        hboxIndex.put(0, review1Hbox);
        hboxIndex.put(1, review2Hbox);
        hboxIndex.put(2, review3Hbox);
        hboxIndex.put(3, review4Hbox);
        hboxIndex.put(4, review5Hbox);

        review1Hbox.setVisible(true);

        prevReviewButton.setOnAction((e) -> prevReview());
        nextReviewButton.setOnAction((e) -> nextReview());

        viewTracksButton.setOnAction((e) -> onViewTracksClick());
        signUpLoginButton.setOnAction((e) -> onSignupLoginClick());
    }

    @Override
    public void onDisplay() {

    }

    @FXML
    public void prevReview() {
        hboxIndex.get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 4) % 5;
        hboxIndex.get(currentIndex).setVisible(true);
    }

    @FXML
    public void nextReview() {
        hboxIndex.get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 1) % 5;
        hboxIndex.get(currentIndex).setVisible(true);
    }

    @FXML
    public void onViewTracksClick() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    @FXML
    public void onSignupLoginClick() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }
}
