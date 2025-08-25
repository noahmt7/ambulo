package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.models.Track;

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

    private Track currentTrack;

    @Override
    public String getFxml() {
        return "/FXML/trackpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("Track Page!");
        navigationButtons();
    }

    private void updateTrackInfo() {
        trackNameLabel.setText(currentTrack.getTrackName());
        descriptionLabel.setText(currentTrack.getDescription());
        difficultyLabel.setText("Difficulty: " + currentTrack.getDifficulty());
        lengthLabel.setText("Length: " + currentTrack.getLength());
        ratingLabel.setText("Rating: " + currentTrack.getRating());
        mapWebView.getEngine().load(currentTrack.getMapURL());
    }


    @FXML
    public void navigationButtons() {
        homeButton.setOnAction(e -> {
            onHomeClick();
        });
        viewTracksButton.setOnAction(e -> {
            onViewTracksClick();
        });
        signUpLoginButton.setOnAction(e -> {
            onSignupLoginClick();
        });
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
        currentTrack = SystemManager.getSelectedTrack();
        updateTrackInfo();
    }

    /**
     * Iterates through every Review in the given list
     * Calls {@link #createReviewCard(Review, String, Boolean)} and adds the new Review Card to allReviewsVBox
     *
     * @param reviews a list of Review Objects Associated with this track
     */
    private void displayReviews(List<Review> reviews) {
        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Review review : reviews) {
            VBox newReview = createReviewCard(review, reviewCardColors.get(colorIndex), true);
            allReviewsVBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % reviewCardColors.size();
        }
    }
}


