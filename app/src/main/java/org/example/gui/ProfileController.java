package org.example.gui;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.Font;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.SystemManager;
import org.example.models.Badge;
import org.example.models.Review;
import org.example.services.ProfileService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ProfileController extends ScreenControl {

    @FXML
    private Button logOutButton;

    @FXML
    private VBox userPostsVBox, myBadgesVBox, profileSideVBox;

    @FXML
    private ImageView mostRecentImageView, secondRecentImageView, thirdRecentImageView;

    @FXML
    private ScrollPane userPostsScrollPane, myBadgesScrollPane;

    @FXML
    private Label usernameLabel, postsNumberLabel, badgesNumberLabel, mostRecentBadgeLabel, secondRecentBadgeLabel,
    thirdRecentBadgeLabel;

    @FXML
    private TabPane profileTabPane;

    @FXML
    private Tab myBadgesTab, postsTab;

    @Override
    public String getFxml() {
        return "/FXML/profile_page.fxml";
    }

    private final SystemManager sm = SystemManager.getInstance();

    /**
     * This init method is just defining all the button click events for this page and
     * creating an instance of ProfileService then calling getUserReviews. Then the method
     * updates the users username label and no. of posts label.
     **/
    @Override
    public void init(Stage stage) {
        logOutButton.setOnAction((e) -> onLogOutClicked());
        logOutButton.getStyleClass().add("profile__log-out-button");

        SystemManager systemManager = SystemManager.getInstance();

        ProfileService profileService = systemManager.getProfileService();
        sm.getProfileService().storeUserReviews();
        usernameLabel.setText("@" + profileService.getUserName());
        postsNumberLabel.setText("#Tukua | #Posts: " + sm.getProfileService().getUserReviews().size());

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
     * This display method clears the parent VBox's for both user posts and saved tracks. Then it sets these VBox's to
     * be able to grow and calls for the reviews to be displayed.
     */
    @Override
    public void onDisplay() {
        // clear the VBoxes
        userPostsVBox.getChildren().clear();
        myBadgesVBox.getChildren().clear();
        // set VGrow
        VBox.setVgrow(userPostsVBox, Priority.ALWAYS);
        VBox.setVgrow(myBadgesVBox, Priority.ALWAYS);

        // display reviews
        displayReviews(sm.getProfileService().getUserReviews(), userPostsVBox);

        // creating the tab pane for badges if needed
        sm.getProfileService().getUserBadges();

        profileTabPane.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Tab>() {
            @Override
            public void changed(ObservableValue<? extends Tab> observableValue, Tab oldTab, Tab clickedTab) {
                if (clickedTab != null) {
                    clickedTab.setStyle("-fx-background-color: white;");
                    oldTab.setStyle("-fx-background-color: #b4df71;");
                }
            }
        });

        displayBadges();
    }

    /**
     * Iterates through every Review in the given list
     * Calls {@link #createReviewCard(Review, String, Boolean, ScreenControl)} and adds the new Review Card to the given VBox
     *
     * @param reviews a list of Review Objects Associated with this track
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

    /**
     * This method is the master method for setting up the page display on the profile page. It calls the addBadgesToTop3
     * method for the most recently obtained badges and fills out the list of all user badges in the setupBadgeGrid method
     **/
    private void displayBadges() {
        ArrayList<Badge> badges = sm.getProfileService().getUserOwnedBadges();
        Badge mostRecentBadge = null, secondMostRecentBadge = null, thirdMostRecentBadge = null;
        try {
            mostRecentBadge = badges.get(0);
            secondMostRecentBadge = badges.get(1);
            thirdMostRecentBadge = badges.get(2);
        } catch (IndexOutOfBoundsException e) {
        }
        Collections.reverse(badges);
        addBadgesToTop3(mostRecentBadge, secondMostRecentBadge, thirdMostRecentBadge);
        setupBadgeGrid(badges);
    }

    /**
     * This creates a grid of cells, using HBoxes and VBoxes. In each cell, there is a Hbox containing the image of the
     * badge and then also a label underneath containing the badgeName. Finally, to obtain information on how to obtain
     * a badge, you can hover over the image and a tool tip is displayed
     **/
    private void setupBadgeGrid(ArrayList<Badge> badges) {
        int rows = (int) Math.ceil((double) badges.size() / 4);
        for (int i = 0; i < rows; i++) {
            HBox newRow = new HBox();
            newRow.setAlignment(Pos.CENTER);
            myBadgesVBox.getChildren().add(newRow);
            for (int j = 0; j < 4; j++) {
                VBox newCell = new VBox();
                newCell.setAlignment(Pos.CENTER);
                Insets insets = new Insets(10, 50, 10, 50);
                newCell.paddingProperty().setValue(insets);
                newRow.getChildren().add(newCell);
                if (i * 4 + j < badges.size()) {
                    HBox badgeImage = new HBox();
                    Label badgeTitle = new Label();

                    badgeTitle.setFont(new Font("Atkinson Hyperlegible", 18));
                    badgeImage.setPrefSize(200, 280);

                    Tooltip badgeTooltip = new Tooltip(badges.get(i * 4 + j).getDescription());
                    badgeTooltip.setShowDelay(Duration.seconds(0.2));
                    Tooltip.install(badgeImage, badgeTooltip);

                    String imageResourceURL = String.format("/Images/%s", badges.get(i * 4 + j).getImageName());
                    badgeImage.setStyle("-fx-background-image: url('" + imageResourceURL + "'); -fx-background-repeat: no-repeat; -fx-background-size: contain");
                    badgeTitle.setText(badges.get(i * 4 + j).getTitle());

                    newCell.getChildren().add(badgeImage);
                    newCell.getChildren().add(badgeTitle);
                }
            }
        }
    }

    /**
     * This method handles the top 3 most recent badges display at the top of the profile page. This method sets
     * the title and the image
     *
     * @param first The most recently earned badges
     * @param second The second most recently earned badge
     * @param third The third most recently earned badge
     **/
    private void addBadgesToTop3(Badge first, Badge second, Badge third) {
        if (first != null) {
            mostRecentBadgeLabel.setText(first.getTitle());
            String imageResourceURL = String.format("/Images/%s", first.getImageName());
            mostRecentImageView.setImage(new Image(imageResourceURL));
        }
        if (second != null) {
            secondRecentBadgeLabel.setText(second.getTitle());
            String imageResourceURL = String.format("/Images/%s", second.getImageName());
            secondRecentImageView.setImage(new Image(imageResourceURL));
        }
        if (third != null) {
            thirdRecentBadgeLabel.setText(third.getTitle());
            String imageResourceURL = String.format("/Images/%s", third.getImageName());
            thirdRecentImageView.setImage(new Image(imageResourceURL));
        }
    }
}

