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
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.example.services.JavaScriptBridge;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class TrackPageController extends ScreenControl {

    @FXML
    private Label trackNameLabel, inputErrorsLabel, currentSightingsLabel, taggedStatusLabel, descriptionLabel,
            difficultyLabel, lengthLabel, imageNameLabel, sightingInputErrorsLabel, averageDurationLabel, averageRatingLabel;

    @FXML
    private Button postButton, continueButton, backButton, uploadButton, addSightingButton, clearSightingButton,
            addMySightingButton, newSpeciesButton, removeMySightingButton, clearMySightingsButton, selectSightingsButton,
            searchSpeciesButton;

    @FXML
    private WebView mapWebView;

    @FXML
    private VBox allReviewsVBox, trackPageContentVBox, individualTrackPageVbox, writeReviewVbox, sightingsVbox;

    @FXML
    private TextField hoursTextField, minutesTextField, searchSpeciesTextField;

    @FXML
    private TextArea commentTextArea;

    @FXML
    private ListView<String> allSpeciesListView, mySightingsListView;

    @FXML
    private Slider starsSlider;

    @FXML
    private StackPane trackStackPane;

    private WebEngine mapWebEngine;

    private JSObject javaScriptConnector;

    private JavaScriptBridge javaScriptBridge;

    private final SystemManager sm = SystemManager.getInstance();
    private boolean isFirstTime = true;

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
        selectSightingsButton.setOnAction(e -> onSelectSightingsButtonClick());
        addMySightingButton.setOnAction(e -> onAddMySightingButtonClick());
        removeMySightingButton.setOnAction(e -> onRemoveMySightingButtonClick());
        clearMySightingsButton.setOnAction(e -> onClearMySightingsButtonClick());
        newSpeciesButton.setOnAction(e -> onNewSpeciesButtonClick());
        searchSpeciesButton.setOnAction(e -> onSearchSpeciesButtonClick());

        individualTrackPageVbox.setVisible(true);
        writeReviewVbox.setVisible(false);
        sightingsVbox.setVisible(false);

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
        sightingsVbox.setVisible(false);
        initMap();
        inputErrorsLabel.setText("");
        displayCurrentSightings("", true);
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
            sightingsVbox.setVisible(false);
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
            sightingsVbox.setVisible(false);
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
        sightingsVbox.setVisible(false);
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
     * When the user clicks add species button on the main write review page they are directed to a place for more details.
     * This method is responsible for that re-direction
     **/
    @FXML
    public void onAddSightingButtonClick() {
        writeReviewVbox.setVisible(false);
        individualTrackPageVbox.setVisible(false);
        sightingsVbox.setVisible(true);
        sightingInputErrorsLabel.setText("");
        displayCurrentSightings("", true);
        sm.getReviewService().getInitialSpecies(isFirstTime);
        isFirstTime = false;
        allSpeciesListView.setItems(FXCollections.observableArrayList(sm.getReviewService().getAvailableToSight()));
    }

    /**
     * If the user clicks the clear button then the list of sightings is cleared and the comboBox is populated with all
     * available species to sight.
     **/
    @FXML
    public void onClearSightingButtonClick() {
        sm.getReviewService().clearSightings();
        mySightingsListView.getItems().clear();
        sm.getReviewService().setAvailableToSight(sm.getReviewService().getSpeciesNames());
        displayCurrentSightings("", true);
    }

    /**
     * The select button on the sightings page (which when pressed, triggers this method) takes you back to the write
     * review page but importantly, the sighting list is displayed on the write review page as well for convenience.
     **/
    @FXML
    public void onSelectSightingsButtonClick() {
        writeReviewVbox.setVisible(true);
        individualTrackPageVbox.setVisible(false);
        sightingsVbox.setVisible(false);
        System.out.println("Selected sightings: " + sm.getReviewService().getSelectedSightings());
        System.out.println("String sightings: " + sm.getReviewService().sightingsToString());
        displayCurrentSightings(sm.getReviewService().sightingsToString(), false);
    }

    /**
     * This method is called when a user adds a species from the All Species list to My Sightings list. This method
     * updates both listViews and adds the sighting to a list in the backend too!
     **/
    @FXML
    public void onAddMySightingButtonClick() {
        String currSelected = allSpeciesListView.getSelectionModel().getSelectedItem();
        if (currSelected != null && !currSelected.isEmpty()) {
            sm.getReviewService().addSighting(currSelected);
            sm.getReviewService().removeAvailableToSight(currSelected);
            allSpeciesListView.getSelectionModel().clearSelection();
            allSpeciesListView.getItems().remove(currSelected);
            mySightingsListView.getItems().add(currSelected);
        } else {
            sightingInputErrorsLabel.setText("Please select a valid species to sight.");
        }
    }


    /**
     * This method is called when a user removes a sighting from their my sightings list. The species is added back into
     * the all species list and removed from the backend list as well.
     **/
    @FXML
    public void onRemoveMySightingButtonClick() {
        String currSelected = mySightingsListView.getSelectionModel().getSelectedItem();
        if (currSelected != null && !currSelected.isEmpty()) {
            sm.getReviewService().removeSighting(currSelected);
            sm.getReviewService().addAvailableToSight(currSelected);
            mySightingsListView.getSelectionModel().clearSelection();
            mySightingsListView.getItems().remove(currSelected);
            allSpeciesListView.getItems().add(currSelected);
        } else {
            sightingInputErrorsLabel.setText("Please select a sighting to remove");
        }
    }

    /**
     * This method is called when the user clears their My Sightings list. Doing this re-populates the All Species view
     * and clears the backend list
     **/
    @FXML
    public void onClearMySightingsButtonClick() {
        mySightingsListView.getItems().clear();
        sm.getReviewService().clearSightings();
        sm.getReviewService().setAvailableToSight(sm.getReviewService().getSpeciesNames());
        allSpeciesListView.setItems(FXCollections.observableArrayList(sm.getReviewService().getSpeciesNames()));
        displayCurrentSightings("", true);
    }


    /**
     * This method is called when the user attempts to add a new species to our application. The method performs checks
     * to confirm the species is new, that it is not blank and that the species name is valid (i.e. there exists some
     * species with that name). Depending on the flow, error messages may be displayed to the user. If successful, the new
     * species is uploaded to Supabase and displayed to the user so it can be selected as a sighting
     **/
    @FXML
    public void onNewSpeciesButtonClick() {
        String newSpeciesName = searchSpeciesTextField.getText().strip();
        if (!sm.getSightingService().speciesIsTaken(newSpeciesName)){
            if (newSpeciesName.isBlank() || !sm.getSightingService().validSpecies(newSpeciesName)) {
                sightingInputErrorsLabel.setText("Species not found. Please enter a full scientific species name to add.");
            } else {
                sightingInputErrorsLabel.setText("");
                String newSpeciesVernName = sm.getSightingService().getNewSpecies().getVernacularName();
                sm.getReviewService().addAvailableToSight(newSpeciesVernName);
                allSpeciesListView.getItems().add(newSpeciesVernName);
            }
        } else {
            sightingInputErrorsLabel.setText("Species already exists. Please refresh if not in all species list.");
        }
    }

    /**
     * This method is called when a user tries to search for a species in the allSpecies list. This method makes use of
     * toLowerCase() method to make the contains() method practically case-insensitive. On a non-empty search, only
     * species vernacular names which contain the query are displayed
     **/
    @FXML
    public void onSearchSpeciesButtonClick() {
        String searchQuery = searchSpeciesTextField.getText();
        if (!searchQuery.isEmpty()) {
            ArrayList<String> newResults = new ArrayList<>();
            for (String s : sm.getReviewService().getAvailableToSight()) {
                if (s.toLowerCase().contains(searchQuery.toLowerCase())) {
                    System.out.println("adding to results: " + s);
                    newResults.add(s);
                }
            }
            allSpeciesListView.setItems(FXCollections.observableArrayList(newResults));
        } else {
            allSpeciesListView.setItems(FXCollections.observableArrayList(sm.getReviewService().getAvailableToSight()));
        }
    }

    /**
     * Updates currentSightingsLabel and tagged Status Labels to match the current sightings tagged by the user
     * @param sighting the new sighting to be added
     * @param shouldClear  whether the label should be reset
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

}


