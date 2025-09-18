package org.example.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.models.Track;
import org.example.services.JavaScriptBridge;
import org.example.services.ProfileService;
import org.example.services.TrackService;
import org.example.services.ReviewService;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class TrackPageController extends ScreenControl {

    @FXML
    private Label trackNameLabel;

    @FXML
    private Button postButton, continueButton, backButton, uploadButton, addSightingButton, clearSightingButton;

    @FXML
    private Label descriptionLabel, difficultyLabel, lengthLabel, ratingLabel, imageNameLabel;

    @FXML
    private WebView mapWebView;

    @FXML
    private VBox allReviewsVBox;

    @FXML
    private VBox trackPageContentVBox;

    @FXML
    private VBox individualTrackPageVbox, writeReviewVbox;

    @FXML
    private TextField hoursTextField, minutesTextField;

    @FXML
    private TextArea commentTextArea;

    @FXML
    private ComboBox<String> speciesComboBox;

    @FXML
    private Slider starsSlider;

    private Track currentTrack;

    private WebEngine mapWebEngine;

    private JSObject javaScriptConnector;

    private JavaScriptBridge javaScriptBridge;

    private TrackService trackservice;
    List<Review> reviewsList = new ArrayList<>();

    private ReviewService reviewService;

    @Override
    public String getFxml() {
        return "/FXML/trackpage.fxml";
    }

    /**
     * This init method calls the navigateButtons() method which is used to set all the button events
     **/
    @Override
    public void init(Stage stage) {
        System.out.println("Track Page!");
        trackservice = new TrackService(SystemManager.getInstance());
        reviewsList = trackservice.getTrackReviews(SystemManager.getSelectedTrack());
        postButton.setOnAction(e -> {
            onPostButtonClick();
        });
        continueButton.setOnAction(e -> {
            onContinueButtonClick();
        });
        backButton.setOnAction(e -> {
            onBackButtonClick();
        });
        uploadButton.setOnAction(e -> {
            onUploadButtonClick();
        });
        addSightingButton.setOnAction(e -> {
            onAddSightingButtonClick();
        });
        clearSightingButton.setOnAction(e -> {
            onClearSightingButtonClick();
        });
        reviewService = new ReviewService(SystemManager.getInstance());
        reviewService.getInitialSpecies();
        individualTrackPageVbox.setVisible(true);
        writeReviewVbox.setVisible(false);

        mapWebView.setContextMenuEnabled(false);



        javaScriptBridge = new JavaScriptBridge((lat, lng) -> {
            Platform.runLater(() -> {
                javaScriptConnector.call("setTrackLocation", lat, lng);
            });
        });
    }

    /**
     * Updates the track information for the given track
     * Displays the name, description, difficulty and duration
     */
    private void updateTrackInfo() {
        trackNameLabel.setText(currentTrack.getName());
        descriptionLabel.setText(currentTrack.getDescription());
        difficultyLabel.setText("Uauatanga | Difficulty: " + currentTrack.getDifficulty());
        lengthLabel.setText("Roanga | Duration: " + currentTrack.getFormattedDuration());
    }


    @Override
    public void onDisplay() {
        VBox.setVgrow(trackPageContentVBox, Priority.ALWAYS);
        currentTrack = SystemManager.getSelectedTrack();
        updateTrackInfo();
        allReviewsVBox.getChildren().clear();
        displayReviews(reviewsList);
        individualTrackPageVbox.setVisible(true);
        writeReviewVbox.setVisible(false);
        initMap();
    }

    @FXML
    public void onPostButtonClick() {
        if (SystemManager.getInstance().getUser() != null) {
            individualTrackPageVbox.setVisible(false);
            writeReviewVbox.setVisible(true);
            speciesComboBox.setItems(FXCollections.observableArrayList(reviewService.getSpecies().keySet()));
            System.out.println("Post button pressed! Setting buttons to enabled.");
        } else {
            System.out.println("You are not logged in");
        }
    }


    @FXML
    public void onContinueButtonClick() {
        String hours = hoursTextField.getText();
        String minutes = minutesTextField.getText();
        String comment = commentTextArea.getText();
        if (reviewService.checkDuration(hours, minutes) && reviewService.checkComment(comment)) {
            System.out.println("Uploading Review!");
            reviewService.processReview(hours, minutes, starsSlider.getValue(), comment, currentTrack.getId());
            writeReviewVbox.setVisible(false);
            individualTrackPageVbox.setVisible(true);
        } else {
            reviewService.setImage(null);
        }
    }

    @FXML
    public void onBackButtonClick() {
        writeReviewVbox.setVisible(false);
        individualTrackPageVbox.setVisible(true);
        reviewService.setImage(null);
    }

    @FXML
    public void onUploadButtonClick() {
        reviewService.uploadImage();
        imageNameLabel.setText(reviewService.getImagePath().toString());
    }

    @FXML
    public void onAddSightingButtonClick() {
        String currSelected = speciesComboBox.getEditor().getText().trim();
        if (currSelected.isEmpty()) {
            System.out.println("Add sighting button pressed! But no species selected.");
        } else {
            reviewService.addSighting(currSelected);
            speciesComboBox.getSelectionModel().clearSelection();
            speciesComboBox.getEditor().clear();
            speciesComboBox.getItems().remove(currSelected);
        }
    }

    @FXML
    public void onClearSightingButtonClick() {
        speciesComboBox.getSelectionModel().clearSelection();
        speciesComboBox.getEditor().clear();
        speciesComboBox.setItems(FXCollections.observableArrayList(reviewService.getSpecies().keySet()));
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

    /**
     * Initialises the map for the given track
     */
    private void initMap() {
        mapWebEngine = mapWebView.getEngine();
        mapWebEngine.setJavaScriptEnabled(true);

        URL mapHtmlUrl = getClass().getClassLoader().getResource("HTML/maps.html");
        mapWebEngine.load(mapHtmlUrl.toExternalForm());

        mapWebEngine.getLoadWorker().stateProperty().addListener(
                (ov, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED) {
                        JSObject window = (JSObject) mapWebEngine.executeScript("window");
                        window.setMember("javaScriptBridge", javaScriptBridge);
                        javaScriptConnector = (JSObject) mapWebEngine.executeScript("jsConnector");
                        javaScriptConnector.call("initMap", currentTrack.getLatitude(), currentTrack.getLongitude());
                    }
                }
        );
    }

}


