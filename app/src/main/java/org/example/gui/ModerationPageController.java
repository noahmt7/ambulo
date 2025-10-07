package org.example.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.Priority;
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

    private final SystemManager sm = SystemManager.getInstance();

    @Override
    public String getFxml() {
        return "/FXML/moderationpage.fxml";
    }

    @Override
    public void init(Stage stage) {
        System.out.println("ModerationPageController init");
        displayReviews();
    }

    @Override
    public void onDisplay() {}

    private void displayReviews() {
        ArrayList<Review> reviews =  sm.getModerationService().getFeaturedReviews();

        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Review review : reviews) {
            VBox newReview = createReviewCard(review, reviewCardColors.get(colorIndex), false, this);
            allReviewsVBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % reviewCardColors.size();
        }

    }

}
