package org.example.gui;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.database.SupabaseBuckets;
import org.example.models.Review;
import org.example.services.LandingService;

import java.awt.*;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LandingPageController extends ScreenControl {

    @FXML
    public StackPane carouselStackPane;

    @FXML
    private Button prevReviewButton, nextReviewButton;

    @FXML
    private Hyperlink teAraHyperlink, teKeteIpurangiHyperlink, kaHuruManuHyperlink;

    @FXML
    private Label landingPageErrorLabel;

    HashMap<Integer, HBox> hboxIndex = new HashMap<>();
    ArrayList<HBox> hBoxes = new ArrayList<>();

    int currentIndex = 0;
    int numberOfReviews;

    @Override
    public String getFxml() {
        return "/FXML/landingpage.fxml";
    }

    /**
     * Initialise method
     * Calls {@link #loadReviews()}, {@link #setEventHandlers()}. {@link #showFirstReview()}
     **/
    @Override
    public void init(Stage stage) {
        System.out.println("Initializing LandingPageController");

        loadReviews();
        setEventHandlers();
        showFirstReview();
    }

    /**
     * Method calls {@link #setReviews()}
     * Gets the number of featured reviews from {@link LandingService#getNumFeaturedReviews()}
     */
    public void loadReviews() {
        setReviews();
        numberOfReviews = SystemManager.getInstance().getLandingService().getNumFeaturedReviews();
    }

    /**
     * Method set label and image of each review HBox to correct review information
     * Calls {@link LandingService#getNumFeaturedReviews()} to get featured reviews
     */
    public void setReviews() {
        ObservableList<Node> hBoxes = carouselStackPane.getChildren();
        ArrayList<Review> reviews =  SystemManager.getInstance().getLandingService().getFeaturedReviews();

        for (int i = 0; i < reviews.size(); i++) {
            Review review = reviews.get(i);

            if (hBoxes.get(i) instanceof HBox hbox && ((HBox) hBoxes.get(i)).getChildren().size() == 2) {
                if (hbox.getChildren().get(0) instanceof Label label && hbox.getChildren().get(1) instanceof ImageView imageView) {
                    label.setText(review.getText());
                    imageView.setImage(new Image(SupabaseBuckets.bucketGet(review.getImageURL())));
                }
                hboxIndex.put(i, hbox);
            }
        }
    }

    /**
     * Sets on action events for the next and previous review buttons
     */
    public void setEventHandlers() {
        prevReviewButton.setOnAction((e) -> prevReview());
        nextReviewButton.setOnAction((e) -> nextReview());
    }

    /**
     * Sets the first review HBox as visible
     */
    public void showFirstReview() {
        if(!hboxIndex.isEmpty()) {
            carouselStackPane.getChildren().getFirst().setVisible(true);
        }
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
        currentIndex = (currentIndex + (numberOfReviews-1)) % numberOfReviews;
        hboxIndex.get(currentIndex).setVisible(true);
    }

    /**
     * Changes the review to the one next seen. This method is called when the user clicks the right button on the
     * carousel.
     **/
    @FXML
    public void nextReview() {
        hboxIndex.get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 1) % numberOfReviews;
        hboxIndex.get(currentIndex).setVisible(true);
    }

}
