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
    private Button btnHome, btnViewTracks, btnSignupLogin, btnPrevReview, btnNextReview;

    @FXML
    private HBox hboxReview1, hboxReview2, hboxReview3, hboxReview4, hboxReview5;

    HashMap<Integer, HBox> hboxIndex = new  HashMap<>();
    int currentIndex = 0;

    @Override
    public String getFxml() {
        return "/FXML/landingpage2.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Initializing LandingPageController");
        hboxIndex.put(0, hboxReview1);
        hboxIndex.put(1, hboxReview2);
        hboxIndex.put(2, hboxReview3);
        hboxIndex.put(3, hboxReview4);
        hboxIndex.put(4, hboxReview5);

        hboxReview1.setVisible(true);

        btnPrevReview.setOnAction((e) -> prevReview());
        btnNextReview.setOnAction((e) -> nextReview());

        //btnViewTracks.setOnAction((e) -> onViewTracksClick());
        //btnSignupLogin.setOnAction((e) -> onSignupLoginClick());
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
