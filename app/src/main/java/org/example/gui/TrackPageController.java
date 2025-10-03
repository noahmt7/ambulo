package org.example.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.models.Track;
import org.example.services.JavaScriptBridge;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class TrackPageController extends ScreenControl {

    @FXML
    private Label trackNameLabel, inputErrorsLabel;

    @FXML
    private Button postButton, continueButton, backButton, uploadButton, addSightingButton, clearSightingButton;

    @FXML
    private Label descriptionLabel, difficultyLabel, lengthLabel, imageNameLabel;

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

    @FXML
    private StackPane trackStackPane;

    private Track currentTrack;

    private WebEngine mapWebEngine;

    private JSObject javaScriptConnector;

    private JavaScriptBridge javaScriptBridge;

    private final SystemManager sm = SystemManager.getInstance();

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
        postButton.setOnAction(e -> onPostButtonClick());
        continueButton.setOnAction(e -> onContinueButtonClick());
        backButton.setOnAction(e -> onBackButtonClick());
        uploadButton.setOnAction(e -> onUploadButtonClick());
        addSightingButton.setOnAction(e -> onAddSightingButtonClick());
        clearSightingButton.setOnAction(e -> onClearSightingButtonClick());
        sm.getReviewService().getInitialSpecies();
        individualTrackPageVbox.setVisible(true);
        writeReviewVbox.setVisible(false);

        mapWebView.setContextMenuEnabled(false);



        javaScriptBridge = new JavaScriptBridge((lat, lng) -> Platform.runLater(() -> javaScriptConnector.call("setTrackLocation", lat, lng)));
    }

    /**
     * Updates the track information for the given track
     * Displays the name, description, difficulty and duration
     */
    private void updateTrackInfo() {
        trackNameLabel.setText(currentTrack.getName());
        descriptionLabel.setText(currentTrack.getDescription());
        difficultyLabel.setText("Uauatanga | Difficulty: " + currentTrack.getDifficulty());
        lengthLabel.setText("Roanga | Duration: " + sm.getTrackService().getFormattedDuration(currentTrack));
    }


    @Override
    public void onDisplay() {
        VBox.setVgrow(trackPageContentVBox, Priority.ALWAYS);
        sm.getReviewService().getTrackReviews(SystemManager.getSelectedTrack());
        currentTrack = SystemManager.getSelectedTrack();
        updateTrackInfo();
        allReviewsVBox.getChildren().clear();
        displayReviews(sm.getReviewService().getDisplayReviews());
        individualTrackPageVbox.setVisible(true);
        writeReviewVbox.setVisible(false);
        initMap();
        inputErrorsLabel.setText("");
    }

    /**
     * The post button can only be clicked when the user is logged in. If this condition is met then user is taken to
     * the write review GUI (which is still on the same individual track page as it uses a stack pane) and the
     * sightings comboBox is populated with all the possible sighting species.
     **/
    @FXML
    public void onPostButtonClick() {
        if (SystemManager.getInstance().getUser() != null) {
            individualTrackPageVbox.setVisible(false);
            writeReviewVbox.setVisible(true);
            speciesComboBox.setItems(FXCollections.observableArrayList(sm.getReviewService().getSpecies().keySet()));
            System.out.println("Post button pressed! Setting buttons to enabled.");
        } else {
            System.out.println("You are not logged in");
        }
    }


    /**
     * When the user clicks the continue button, they are submitting their review. There is lots of data input validation
     * being done here and then the processReview() method is called to write the review to the DB and upload the image
     * (if a custom image was used). The individual track page is then reloaded so that the new review appears. If any
     * of the validation fails then an error message appears as a red label
     **/
    @FXML
    public void onContinueButtonClick() {
        String hours = hoursTextField.getText();
        String minutes = minutesTextField.getText();
        String comment = commentTextArea.getText();
        String errorMessageDuration = sm.getReviewService().checkDuration(hours, minutes);
        String errorMessageComment = sm.getReviewService().checkComment(comment);
        if (errorMessageDuration == null && errorMessageComment == null) {
            System.out.println("Uploading Review!");
            sm.getReviewService().processReview(starsSlider.getValue(), comment, currentTrack.getId());
            writeReviewVbox.setVisible(false);
            individualTrackPageVbox.setVisible(true);
            SystemManager.getNavigator().launchTrackPage();
        } else {
            if (errorMessageDuration != null) {
                inputErrorsLabel.setText(errorMessageDuration);
            } else {
                inputErrorsLabel.setText(errorMessageComment);
            }
            sm.getReviewService().setImage(null);
        }
    }

    /**
     * If the user selects the back button when making a review they are taken back to the individual page information
     * view. The selected image is set to null but all other details are kept
     **/
    @FXML
    public void onBackButtonClick() {
        writeReviewVbox.setVisible(false);
        individualTrackPageVbox.setVisible(true);
        sm.getReviewService().setImage(null);
    }

    /**
     * When the upload button is clicked, the user can upload an image. Afterwards, we check that an image was selected
     * and the image is under 2MB in size. If either of these checks fail an error message is displayed to the user
     **/
    @FXML
    public void onUploadButtonClick() {
        sm.getReviewService().uploadImage();
        if (sm.getReviewService().getImagePath() != null) {
            if (sm.getReviewService().underUploadSize()) {
                imageNameLabel.setText(sm.getReviewService().getImagePath().toString());
            } else {
                sm.getReviewService().resetSelectedImage();
                inputErrorsLabel.setText("Please upload a valid image less than 2MB. If not changed, default image will be used.");
            }
        }
    }

    /**
     * A user selects a species which they sighted from the speciesComboBox. This selected animal is added to a list of
     * sightings and then removed from the list of available species so that you cannot sight a species more than once.
     **/
    @FXML
    public void onAddSightingButtonClick() {
        String currSelected = speciesComboBox.getEditor().getText().trim();
        if (currSelected.isEmpty()) {
            System.out.println("Add sighting button pressed! But no species selected.");
        } else {
            sm.getReviewService().addSighting(currSelected);
            speciesComboBox.getSelectionModel().clearSelection();
            speciesComboBox.getEditor().clear();
            speciesComboBox.getItems().remove(currSelected);
        }
    }

    /**
     * If the user clicks the clear button then the list of sightings is cleared and the comboBox is populated with all
     * available species to sight.
     **/
    @FXML
    public void onClearSightingButtonClick() {
        speciesComboBox.getSelectionModel().clearSelection();
        speciesComboBox.getEditor().clear();
        speciesComboBox.setItems(FXCollections.observableArrayList(sm.getReviewService().getSpecies().keySet()));
        sm.getReviewService().clearSightings();
    }

    /**
     * Iterates through every Review in the given list
     * Calls {@link #createReviewCard(Review, String, Boolean, ScreenControl)} and adds the new Review Card to allReviewsVBox
     *
     * @param reviews a list of Review Objects Associated with this track
     */
    private void displayReviews(List<Review> reviews) {
        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Review review : reviews) {
            VBox newReview = createReviewCard(review, reviewCardColors.get(colorIndex), true, this);
//            Button addReviewButton = new Button();
//            addReviewButton.getStyleClass().add("review-button");
//            addReviewButton.setHGrow
//            addReviewButton.setGraphic(newReview);
//            int finalColorIndex = colorIndex;
//            addReviewButton.setOnAction(event -> {reviewClicked(review, reviewCardColors.get(finalColorIndex));});
            allReviewsVBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % reviewCardColors.size();
        }
    }

    /**
     * Method that adds the extended review to the StackPane when a review is clicked
     * @param extendedReview the VBox of the extended review pane
     */
    public void reviewClicked(VBox extendedReview) {
        trackStackPane.getChildren().add(extendedReview);
        trackStackPane.setAlignment(extendedReview, Pos.CENTER);
    }

    /**
     * Method that removes the extended review from the StackPane when it is exited out of
     * @param extendedReview the VBox pane of the extended review
     */
    void reviewClosed(VBox extendedReview) {
        trackStackPane.getChildren().remove(extendedReview);
        allReviewsVBox.getChildren().clear();
        displayReviews(sm.getReviewService().getDisplayReviews());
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


