package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import org.example.SystemManager;

public class TrackPageController extends ScreenControl {
    @FXML
    private Button homeButton, viewTracksButton, signUpInButton;

    @FXML
    private Label trackNameLabel;

    @FXML
    private Button postButton;

    @FXML
    private ImageView reviewImage;

    @FXML
    private Label descriptionLabel, difficultyLabel, lengthLabel, ratingLabel;

    @FXML
    private Label reviewUsernameLabel, reviewDateLabel, reviewRatingLabel, reviewAdviceLabel, reviewWildlifeLabel;

    @FXML
    private WebView mapWebView;

    @Override
    public String getFxml() {
        return "/FXML/trackpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Track Page!");
        showMap();
        navigationButtons();
    }

    @FXML
    public void navigationButtons() {
        homeButton.setOnAction(e -> {onHomeClick();});
        viewTracksButton.setOnAction(e -> {onViewTracksClick();});
        signUpInButton.setOnAction(e -> {onSignupLoginClick();});
    }
    @FXML
    public void showMap() {
        String url = "https://maps.app.goo.gl/M7vTiKxzPKmwoETT8";
        mapWebView.getEngine().load(url);
    }

    @FXML
    public void onHomeClick() {
        SystemManager.getNavigator().launchLandingPage();
    }
    @FXML
    public void onViewTracksClick() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    @FXML
    public void onSignupLoginClick() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }

    @Override
    public void onDisplay() {

    }

}
