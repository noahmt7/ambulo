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
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.database.SupabaseBuckets;
import org.example.models.Review;

import java.awt.*;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LandingPageController extends ScreenControl {

    @FXML
    private Button prevReviewButton, nextReviewButton;

    @FXML
    private HBox review1Hbox, review2Hbox, review3Hbox, review4Hbox, review5Hbox;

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
     * Initialises the hboxIndex Hashmap so that each number is assigned to a review Hbox component. Then only sets
     * one Hbox to visible (so that you can only see a single review at a time) and finally defines the button events.
     **/
    @Override
    public void init(Stage stage) {
        System.out.println("Initializing LandingPageController");

        hBoxes = new ArrayList<>(List.of(
                review1Hbox, review2Hbox, review3Hbox, review4Hbox, review5Hbox
        ));

        setReviews();

        review1Hbox.setVisible(true);

        prevReviewButton.setOnAction((e) -> prevReview());
        nextReviewButton.setOnAction((e) -> nextReview());

        numberOfReviews = SystemManager.getInstance().getLandingService().getNumFeaturedReviews();
    }

    public void setReviews() {
        ArrayList<Review> reviews =  SystemManager.getInstance().getLandingService().getFeaturedReviews();

        for (int i = 0; i < reviews.size(); i++) {
            Review review = reviews.get(i);

            ObservableList<Node> labelImage = hBoxes.get(i).getChildren();
            Label label = (Label) labelImage.get(0);
            ImageView imageView = (ImageView) labelImage.get(1);

            label.setText(review.getText());
            imageView.setImage(new Image(SupabaseBuckets.bucketGet(review.getImageURL())));

            hboxIndex.put(i, hBoxes.get(i));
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
