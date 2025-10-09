package org.example.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.models.Sighting;
import org.example.services.JavaScriptBridge;

import java.net.URL;
import java.util.*;

public class TrackPageController extends ScreenControl {

    @FXML
    private Label trackNameLabel, inputErrorsLabel, currentSightingsLabel, taggedStatusLabel;

    @FXML
    private Button postButton, continueButton, backButton, uploadButton, addSightingButton, clearSightingButton,
    refreshButton;

    @FXML
    private Label descriptionLabel, difficultyLabel, lengthLabel, averageDurationLabel, averageRatingLabel, imageNameLabel;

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
    @FXML
    private VBox trackInformationVBox;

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
        sm.getReviewService().getTrackReviews(sm.getTrackService().getCurrentTrack());
        postButton.setOnAction(e -> onPostButtonClick());
        continueButton.setOnAction(e -> onContinueButtonClick());
        backButton.setOnAction(e -> onBackButtonClick());
        uploadButton.setOnAction(e -> onUploadButtonClick());
        addSightingButton.setOnAction(e -> onAddSightingButtonClick());
        clearSightingButton.setOnAction(e -> onClearSightingButtonClick());
        refreshButton.setOnAction(e -> onRefreshButtonClick());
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
        trackNameLabel.setText(sm.getTrackService().getCurrentTrack().getName());
        descriptionLabel.setText(sm.getTrackService().getCurrentTrack().getDescription());
        difficultyLabel.setText("Uauatanga | Difficulty: " + sm.getTrackService().getCurrentTrack().getDifficulty());
        lengthLabel.setText("Roanga | Duration: " + sm.getTrackService().getFormattedDuration(sm.getTrackService().getCurrentTrack()));
        averageDurationLabel.setText("Average User Duration: " + sm.getReviewService().getAverageTrackDuration(sm.getTrackService().getCurrentTrack().getId()));
        averageRatingLabel.setText("Average User Rating: " + sm.getReviewService().getAverageTrackRating(sm.getTrackService().getCurrentTrack().getId()));

    }


    @Override
    public void onDisplay() {
        VBox.setVgrow(trackPageContentVBox, Priority.ALWAYS);
        sm.getReviewService().getTrackReviews(sm.getTrackService().getCurrentTrack());
        updateTrackInfo();
        allReviewsVBox.getChildren().clear();
        displayReviews(sm.getReviewService().getDisplayReviews());
        individualTrackPageVbox.setVisible(true);
        writeReviewVbox.setVisible(false);
        initMap();
        inputErrorsLabel.setText("");
        this.displayCurrentSightings("", true);
        displayTopSightings();
        trackStackPane.getStylesheets().add("track_page.css");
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
            sm.getReviewService().processReview(starsSlider.getValue(), comment, sm.getTrackService().getCurrentTrack().getId());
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
     * view. All details are kept
     **/
    @FXML
    public void onBackButtonClick() {
        writeReviewVbox.setVisible(false);
        individualTrackPageVbox.setVisible(true);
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
        if (!currSelected.isEmpty()) {
            sm.getReviewService().addSighting(currSelected);
            this.displayCurrentSightings(currSelected, false);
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
        this.displayCurrentSightings("", true);
    }

    /**
     * Updates currentSightingsLabel and tagged Status Labels to match the current sightings tagged by the user
     * @param sighting the new sighting to be added
     * @param shouldClear  weather the label should be reset
     */
    private void displayCurrentSightings(String sighting, Boolean shouldClear) {
        if (shouldClear) {
            taggedStatusLabel.setText("No species tagged yet!");
            currentSightingsLabel.setText("");
        } else {
            taggedStatusLabel.setText("Tagged: ");
            if (currentSightingsLabel.getText().isEmpty()) {
                currentSightingsLabel.setText(sighting);
            } else {
                currentSightingsLabel.setText(currentSightingsLabel.getText() + ", " + sighting);
            }
        }
    }

    /**
     * This just provides the user an easy alternative to leaving and going back onto the same page to reload the reviews!
     **/
    @FXML
    public void onRefreshButtonClick() {
        sm.getReviewService().getTrackReviews(sm.getTrackService().getCurrentTrack());
        allReviewsVBox.getChildren().clear();
        displayReviews(sm.getReviewService().getDisplayReviews());
    }

    /**
     * Iterates through every Review in the given list
     * Calls {@link #createReviewCard(Review, String, Boolean, ScreenControl)} and adds the new Review Card to allReviewsVBox
     *
     * @param reviews a list of Review Objects Associated with this track
     */
    private void displayReviews(List<Review> reviews) {
        allReviewsVBox.getChildren().clear();
        if (sm.getReviewService().getDisplayReviews().isEmpty()) {
            Label noReviewLabel = new Label("No reviews yet. Be the first to leave one.");
            noReviewLabel.setStyle("-fx-font-size: 25");
            allReviewsVBox.setAlignment(Pos.TOP_CENTER);

            allReviewsVBox.getChildren().setAll(noReviewLabel);
        }
        List<String> reviewCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Review review : reviews) {
            VBox newReview = createReviewCard(review, reviewCardColors.get(colorIndex), true, this);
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
        StackPane.setAlignment(extendedReview, Pos.CENTER);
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
                        javaScriptConnector.call("initMap", sm.getTrackService().getCurrentTrack().getLatitude(), sm.getTrackService().getCurrentTrack().getLongitude());
                    }
                }
        );
    }

    /**
     * Method that displays the top three sightings for a track on the track page.
     */
    private void displayTopSightings() {
        VBox topSightings = new VBox();
        topSightings.getStyleClass().add("top-sightings__container");
        Label topThreeSightings = new Label("Top Three Tagged Species");
        topThreeSightings.getStyleClass().add("top-sightings__label");
        topSightings.getChildren().add(topThreeSightings);
        VBox topThreeSightingsContainer = creatingIndividualTopSightings();
        topSightings.getChildren().add(topThreeSightingsContainer);

        VBox allSightingsButton = createAllSightingsButton();
        VBox topSightingsContainer = new VBox();
        topSightingsContainer.getChildren().addAll(topSightings, allSightingsButton);
        topSightingsContainer.getStylesheets().add(getClass().getResource("/Styles/track_page.css").toExternalForm());
        topSightingsContainer.getStyleClass().add("top-sightings__overall-VBox");
        trackInformationVBox.getChildren().add(topSightingsContainer);
    }

    /**
     * Helper function of {@link #displayTopSightings()}
     * Method that gets a list of all sightings in the track and then calls {@link #createIndividualSightings(int, VBox, Map, boolean)}
     * with a maximum sighting number of 3.
     *
     * @return A VBox populated with the 3 top sightings
     */
    private VBox creatingIndividualTopSightings() {
        VBox topSightings = new VBox();
        Map<Sighting, String> allSightings = sm.getTrackService().getTopSightings();
        topSightings.getStyleClass().add("overall-sightings__main-text");
        int max = 3;
        topSightings.getStyleClass().add("top-sightings__overall-VBox");
        return createIndividualSightings(max, topSightings, allSightings, false);
    }

    /**
     * Helper function of {@link #displayTopSightings()}
     * Method that creates the show all sightings button. It then links this button to the function {@link #displayAllSightings()}
     *
     * @return a VBox containing the button
     */
    private VBox createAllSightingsButton() {
        Button showAllSightings = new Button();
        VBox showSightingsButtonContainer = new VBox(showAllSightings);
        VBox.setMargin(showSightingsButtonContainer, new Insets(20, 0, 0, 0));
        showAllSightings.setText("Show all sightings");
        showAllSightings.getStyleClass().add("overall-sightings__button");
        showAllSightings.setOnAction(e -> {
            displayAllSightings();
        });

        return showSightingsButtonContainer;
    }

    /**
     * Method that adds a VBox to the StackPane containing all the sightings for a given track.
     */
    private void displayAllSightings() {
        VBox overallSightingsVbox = new VBox();
        overallSightingsVbox.getStylesheets().add(getClass().getResource("/Styles/track_page.css").toExternalForm());

        overallSightingsVbox.getStyleClass().add("extended-overall-sightings");
        ScrollPane sightingsScrollPane = createSightingsScrollPane();
        overallSightingsVbox.getChildren().add(sightingsScrollPane);

        VBox overallSightings = createSightingsVBox();
        overallSightings.getStyleClass().add("overall-sightings__main-text");
        Label titleOverallSightings = new Label("All Sightings From This Track");
        titleOverallSightings.getStyleClass().add("top-sightings__label");


        Button exitButton = createOverallSightingsExitButton(overallSightingsVbox);
        VBox finalSightingsPopUp = createOverallSightingsValues(overallSightings);
        VBox sightingsContainer = new VBox(titleOverallSightings, finalSightingsPopUp, exitButton);
        sightingsContainer.getStyleClass().add("overall-sightings__container");
        sightingsScrollPane.setContent(sightingsContainer);
        trackStackPane.getChildren().add(overallSightingsVbox);
    }

    /**
     * Helper function of {@link #displayAllSightings()}
     * Method that creates a ScrollPane for the track sightings pop-up
     *
     * @return the ScrollPane for the sightings pop-up
     */
    private ScrollPane createSightingsScrollPane() {
        ScrollPane newScrollPane = new ScrollPane();
        VBox.setVgrow(newScrollPane, Priority.ALWAYS);
        VBox.setMargin(newScrollPane, new Insets(100, 400, 100, 400));
        newScrollPane.getStyleClass().add("overall-sightings__scroll");
        newScrollPane.setFitToHeight(true);
        newScrollPane.setFitToWidth(true);
        return newScrollPane;
    }

    /**
     * Helper function of {@link #displayAllSightings()}
     * Method that sets up an overall container VBox for the sightings.
     *
     * @return the container VBox
     */
    private VBox createSightingsVBox() {
        VBox newOverallVBox = new VBox();
        newOverallVBox.getStyleClass().add("overall-sightings__container");
        VBox.setVgrow(newOverallVBox, Priority.ALWAYS);
        HBox.setHgrow(newOverallVBox, Priority.ALWAYS);
        return newOverallVBox;
    }

    /**
     * Helper function of {@link #displayAllSightings()}
     * Function that gets all sightings for the current track and calls {@link #createIndividualSightings(int, VBox, Map, boolean)}
     * it then returns the VBox populated with sightings.
     *
     * @param overallSightings the VBox being populated with sightings
     * @return the populated VBox returned from {@link #createIndividualSightings(int, VBox, Map, boolean)}
     */
    private VBox createOverallSightingsValues(VBox overallSightings) {
        overallSightings.getStyleClass().add("overall-sightings__main-text");
        Map<Sighting, String> allSightings = sm.getTrackService().getCurrentSightings();
        int maxSightings = allSightings.size();
        return createIndividualSightings(maxSightings, overallSightings, allSightings, true);
    }

    /**
     * A function that takes in a VBox and populates it with individual HBox's for each sighting. Each HBox contains
     * the number of times a sighting has been tagged and what the sightings name is.
     *
     * @param maxSightings an integer value of how many sightings need to be displayed.
     * @param overallSightings the VBox being populated with sightings.
     * @param allSightings a Map containing all the sightings for a track.
     * @param extended a boolean value indicating whether the sightings are being displayed in the extended pop-up or not.
     * @return the newly populated VBox containing all the sightings.
     */
    private VBox createIndividualSightings(int maxSightings, VBox overallSightings, Map<Sighting, String> allSightings, boolean extended) {
        int i = 0;
        for (Map.Entry<Sighting, String> sighting : allSightings.entrySet()) {
            if (i < maxSightings) {
                HBox topSightingContainer = new HBox();
                String numberSighting = sighting.getValue();
                Label numSightingLabel = new Label();
                if (Integer.parseInt(numberSighting) >1) {
                    numSightingLabel.setText(numberSighting + " sightings of ");
                } else {
                    numSightingLabel.setText(numberSighting + " sighting of ");
                }
                numSightingLabel.getStyleClass().add("overall-sightings__number-sightings-label");
                Label sightingTypeLabel = new Label();
                Sighting currentSighting = sighting.getKey();
                if (!(Objects.equals(currentSighting.getTeReoTranslation(), ""))) {
                    sightingTypeLabel.setText(currentSighting.getVernacularName() + " | " + currentSighting.getTeReoTranslation());
                } else {
                    sightingTypeLabel.setText(currentSighting.getVernacularName());
                }
                sightingTypeLabel.getStyleClass().add("overall-sightings__tag");
                topSightingContainer.getChildren().addAll(numSightingLabel, sightingTypeLabel);
                if (extended) {
                    topSightingContainer.getStyleClass().add("overall-sightings__individual-sighting-HBox");
                }
                overallSightings.getChildren().add(topSightingContainer);
            }
            i++;
        }
        return overallSightings;
    }

    /**
     * Helper function of {@link #displayAllSightings()}
     * Creates an exit button for the pop-up VBox containing the sightings.
     *
     * @param overallSightingsVbox The container VBox which gets updated to remove the pop-up sightings VBox.
     * @return the exit button to be added.
     */
    private Button createOverallSightingsExitButton(VBox overallSightingsVbox) {
        Button exitButton = new Button("Back");
        exitButton.setOnAction(e -> trackStackPane.getChildren().remove(overallSightingsVbox));
        exitButton.getStyleClass().add("overall-sightings__button");
        return exitButton;
    }

}


