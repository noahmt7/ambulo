package org.example.gui;

import javafx.event.ActionEvent;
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

    /**
     * Initialises the hboxIndex Hashmap so that each number is assigned to a review Hbox component. Then only sets
     * one Hbox to visible (so that you can only see a single review at a time) and finally defines the button events.
     **/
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

    /**
     * Changes the review to the one previously seen. This method is called when the user clicks the left button on the
     * carousel.
     **/
    @FXML
    public void prevReview() {
        hboxIndex.get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 4) % 5;
        hboxIndex.get(currentIndex).setVisible(true);
    }

    /**
     * Changes the review to the one next seen. This method is called when the user clicks the right button on the
     * carousel.
     **/
    @FXML
    public void nextReview() {
        hboxIndex.get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 1) % 5;
        hboxIndex.get(currentIndex).setVisible(true);
    }

    /**
     * This method triggers when the user selects the View Tracks button from the nav bar. This re-directs them to our
     * all tracks page.
     **/
    @FXML
    public void onViewTracksClick() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    /**
     * This method triggers when the user selects the Signup/Login button from the nav bar. This re-directs them to our
     * signup/login page.
     **/
    @FXML
    public void onSignupLoginClick() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }
}
