package org.example.gui;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.services.ProfileService;

import java.util.ArrayList;
import java.util.List;

public class ModerationPageController extends ScreenControl {

    @FXML
    public VBox allReviewsVBox;
    @FXML
    public StackPane moderationStackPane;

    private final SystemManager sm = SystemManager.getInstance();

    @Override
    public String getFxml() {
        return "/FXML/moderationpage.fxml";
    }

    /**
     * Method calls {@link #displayReviews()}
     * @param stage
     */
    @Override
    public void init(Stage stage) {
        System.out.println("ModerationPageController init");
        displayReviews();
    }

    /**
     * Display initialise method
     */
    @Override
    public void onDisplay() {}

    /**
     * Method gets arraylist of reviews that are flagged and loops through, displaying them by calling {@link #createReviewCard(Review, String, Boolean, ScreenControl)}
     */
    private void displayReviews() {
        ArrayList<Review> reviews =  sm.getModerationService().getFlaggedReviews();

        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Review review : reviews) {
            VBox newReview = createReviewCard(review, reviewCardColors.get(colorIndex), false, this);
            allReviewsVBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % reviewCardColors.size();
        }

    }

    /**
     * Method that adds the extended review to the StackPane when a review is clicked
     * @param extendedReview the VBox of the extended review pane
     */
    public void reviewClicked(VBox extendedReview) {
        moderationStackPane.getChildren().add(extendedReview);
        moderationStackPane.setAlignment(extendedReview, Pos.CENTER);
    }

    /**
     * Method that removes the extended review from the StackPane when it is exited out of
     * @param extendedReview the VBox pane of the extended review
     */
    public void reviewClosed(VBox extendedReview) {
        moderationStackPane.getChildren().remove(extendedReview);
        allReviewsVBox.getChildren().clear();
        displayReviews();
    }

}
