package org.example.gui;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.Font;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.services.ProfileService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProfileController extends ScreenControl {

    @FXML
    private Button logOutButton;

    @FXML
    private VBox userPostsVBox, savedPostsVBox, profileSideVBox;

    @FXML
    private ScrollPane userPostsScrollPane, savedPostsScrollPane;

    @FXML
    private Label usernameLabel, postsNumberLabel, badgesNumberLabel;

    @FXML
    private TabPane profileTabPane;

    @FXML
    private Tab savedTracksTab;

    @Override
    public String getFxml() {
        return "/FXML/profile_page.fxml";
    }

    private final SystemManager sm = SystemManager.getInstance();

    /**
     * TODO: Write the javaDOC post badge merge
     **/
    @Override
    public void init(Stage stage) {
        logOutButton.setOnAction((e) -> onLogOutClicked());

        SystemManager systemManager = SystemManager.getInstance();

        ProfileService profileService = systemManager.getProfileService();
        sm.getProfileService().storeUserReviews();
        usernameLabel.setText("@" + profileService.getUserName());
        postsNumberLabel.setText("#Tukua | #Posts: " + sm.getProfileService().getUserReviews().size());

//        To hide saved tracks tab for now
        profileTabPane.getTabs().remove(savedTracksTab);
//        To make visible later
//        profileTabPane.getTabs().add(savedTracksTab);

        if (sm.getUser().getRole().equals("moderator") || sm.getUser().getRole().equals("admin")) {
            setModerationButton();
        }
    }

    /**
     * This method triggers when the user selects the logout button from their profile. This re-directs them to our
     * signup/login page and updates that the user has signed out.
     **/
    private void onLogOutClicked() {
        SystemManager.updateSignedIn(false);
        sm.getProfileService().logOutUser();
        SystemManager.getNavigator().updateProfileButton();
        SystemManager.getNavigator().launchSignupLoginPage();
    }

    /**
     * TODO: Write the javaDOC post badge merge
     */
    @Override
    public void onDisplay() {
        // clear the VBoxes
        userPostsVBox.getChildren().clear();
        savedPostsVBox.getChildren().clear();
        // set VGrow
        VBox.setVgrow(userPostsVBox, Priority.ALWAYS);
        VBox.setVgrow(savedPostsVBox, Priority.ALWAYS);

        // display reviews
        displayReviews(sm.getProfileService().getUserReviews(), userPostsVBox);

    }

    /**
     * Iterates through every Review in the given list
     * Calls {@link #createReviewCard(Review, String, Boolean, ScreenControl)} and adds the new Review Card to the given VBox.
     * If the user has not made a review, a label states that the user will need to make a post for their reviews to
     * be displayed
     *
     * @param reviews a list of Review Objects Associated with this track
     * @param reviewsVBox The VBox in which the review cards will be loaded into
     */
    private void displayReviews(List<Review> reviews, VBox reviewsVBox) {
        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Review review : reviews) {
            VBox newReview = createReviewCard(review, reviewCardColors.get(colorIndex), false, this);
            reviewsVBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % reviewCardColors.size();
        }

        if (reviews.isEmpty()) {
            Label noReviewsLabel = new Label("No posts made. Please view a track to make a post.");
            noReviewsLabel.setStyle("-fx-font-size: 30; -fx-padding: 40");
            reviewsVBox.setAlignment(Pos.CENTER);

            reviewsVBox.getChildren().setAll(noReviewsLabel);
        }
    }

    /**
     * This method sets the moderation button on the profile page and sets an event which takes the admin to the moderation
     * page
     **/
    private void setModerationButton() {
        Button modViewButton = new Button();
        modViewButton.getStyleClass().add("moderation-button");
        Font font = new Font("System", 18);
        modViewButton.setText("Moderation");
        modViewButton.setFont(font);
        modViewButton.setOnAction((e) -> {
            SystemManager.getNavigator().launchModerationPage();
        });

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);

        profileSideVBox.getChildren().addAll(space, modViewButton);
    }
}

