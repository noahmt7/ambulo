package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.services.ProfileService;
import org.example.services.ReviewService;

import java.util.ArrayList;
import java.util.List;

public class ProfileController extends ScreenControl {

    @FXML
    private Button postOneButton, postTwoButton, postThreeButton, postFourButton, postFiveButton, postSixButton;

    @FXML
    private Button logOutButton;

    @FXML
    private VBox userPostsVBox, savedPostsVBox;

    @FXML
    private ScrollPane userPostsScrollPane, savedPostsScrollPane;

    @Override
    public String getFxml() {
        return "/FXML/profile_page.fxml";
    }

    List<Review> reviewsList = new ArrayList<>();

    /**
     * This init method is just defining all the button click events for this page and
     * creating an instance of ProfileService then calling getUserReviews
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

        logOutButton.setOnAction((e) -> onLogOutClicked());

        SystemManager systemManager = SystemManager.getInstance();

        ProfileService profileService = systemManager.getProfileService();
        reviewsList = profileService.getUserReviews();
    }

    /**
     * This method triggers when the user selects a post from their profile. This re-directs them to that specific
     * track page.
     **/
    public void onPostClicked() {
        SystemManager.getNavigator().launchTrackPage();
    }

    /**
     * This method triggers when the user selects the logout button from their profile. This re-directs them to our
     * signup/login page.
     **/
    public void onLogOutClicked() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }

    @Override
    public void onDisplay() {
        // clear the VBoxes
        userPostsVBox.getChildren().clear();
        savedPostsVBox.getChildren().clear();
        // set VGrow
        VBox.setVgrow(userPostsVBox, Priority.ALWAYS);
        VBox.setVgrow(savedPostsVBox, Priority.ALWAYS);

        // display reviews
        displayReviews(reviewsList, userPostsVBox);

    }

    /**
     * Iterates through every Review in the given list
     * Calls {@link #createReviewCard(Review, String, Boolean)} and adds the new Review Card to the given VBox
     *
     * @param reviews a list of Review Objects Associated with this track
     */
    private void displayReviews(List<Review> reviews, VBox reviewsVBox) {
        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Review review : reviews) {
            VBox newReview = createReviewCard(review, reviewCardColors.get(colorIndex), false);
            reviewsVBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % reviewCardColors.size();
        }
    }
}

