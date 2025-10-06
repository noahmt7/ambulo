package org.example.gui;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.services.LandingService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LandingPageController extends ScreenControl {

    @FXML
    public StackPane carouselStackPane;

    @FXML
    public VBox review1Hbox;

    @FXML
    private Button prevReviewButton, nextReviewButton;

    @FXML
    private Hyperlink teAraHyperlink, teKeteIpurangiHyperlink, kaHuruManuHyperlink;

    @FXML
    private Label landingPageErrorLabel;

    private HashMap<Integer, HBox> hboxIndex = new HashMap<>();

    private int numberOfReviews;
    private int currentIndex = 0;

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
        ArrayList<Review> reviews =  SystemManager.getInstance().getLandingService().getFeaturedReviews();

        ObservableList<Node> vBoxes = carouselStackPane.getChildren();
        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (int i = 0; i < vBoxes.size(); i++) {
            VBox vBox = (VBox) vBoxes.get(i);
            vBox.getChildren().clear();
            VBox newReview = createReviewCard(reviews.get(i), reviewCardColors.get(colorIndex), true);
            vBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % reviewCardColors.size();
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
        carouselStackPane.getChildren().getFirst().setVisible(true);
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
        carouselStackPane.getChildren().get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + (numberOfReviews-1)) % numberOfReviews;
        carouselStackPane.getChildren().get(currentIndex).setVisible(true);
    }

    /**
     * Changes the review to the one next seen. This method is called when the user clicks the right button on the
     * carousel.
     **/
    @FXML
    public void nextReview() {
        carouselStackPane.getChildren().get(currentIndex).setVisible(false);
        currentIndex = (currentIndex + 1) % numberOfReviews;
        carouselStackPane.getChildren().get(currentIndex).setVisible(true);
    }

}
