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
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;
import org.example.services.JavaScriptBridge;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class TrackPageController extends ScreenControl {

    @FXML
    private Label trackNameLabel, inputErrorsLabel, currentSightingsLabel, taggedStatusLabel, descriptionLabel,
            difficultyLabel, lengthLabel, imageNameLabel, sightingInputErrorsLabel;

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
        selectSightingsButton.setOnAction(e -> onSelectSightingsButtonClick());
        addMySightingButton.setOnAction(e -> onAddMySightingButtonClick());
        removeMySightingButton.setOnAction(e -> onRemoveMySightingButtonClick());
        clearMySightingsButton.setOnAction(e -> onClearMySightingsButtonClick());
        newSpeciesButton.setOnAction(e -> onNewSpeciesButtonClick());
        searchSpeciesButton.setOnAction(e -> onSearchSpeciesButtonClick());

        sm.getReviewService().getInitialSpecies();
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


    @FXML
    public void onAddSightingButtonClick() {
        writeReviewVbox.setVisible(false);
        individualTrackPageVbox.setVisible(false);
        sightingsVbox.setVisible(true);
        displayCurrentSightings("", true);
        allSpeciesListView.setItems(FXCollections.observableArrayList(sm.getReviewService().getSpeciesNames()));
    }

    /**
     * If the user clicks the clear button then the list of sightings is cleared and the comboBox is populated with all
     * available species to sight.
     **/
    @FXML
    public void onClearSightingButtonClick() {
        sm.getReviewService().clearSightings();
        mySightingsListView.getItems().clear();
        displayCurrentSightings("", true);
    }


    @FXML
    public void onSelectSightingsButtonClick() {
        writeReviewVbox.setVisible(true);
        individualTrackPageVbox.setVisible(false);
        sightingsVbox.setVisible(false);
        System.out.println("Selected sightings: " + sm.getReviewService().getSelectedSightings());
        System.out.println("String sightings: " + sm.getReviewService().sightingsToString());
        displayCurrentSightings(sm.getReviewService().sightingsToString(), false);
    }

    @FXML
    public void onAddMySightingButtonClick() {
        String currSelected = allSpeciesListView.getSelectionModel().getSelectedItem();
        if (!currSelected.isEmpty()) {
            sm.getReviewService().addSighting(currSelected);
            allSpeciesListView.getSelectionModel().clearSelection();
            allSpeciesListView.getItems().remove(currSelected);
            mySightingsListView.getItems().add(currSelected);
        }
    }


    @FXML
    public void onRemoveMySightingButtonClick() {
        String currSelected = mySightingsListView.getSelectionModel().getSelectedItem();
        if (!currSelected.isEmpty()) {
            sm.getReviewService().removeSighting(currSelected);
            mySightingsListView.getSelectionModel().clearSelection();
            mySightingsListView.getItems().remove(currSelected);
            allSpeciesListView.getItems().add(currSelected);
        }
    }


    @FXML
    public void onClearMySightingsButtonClick() {
        mySightingsListView.getItems().clear();
        sm.getReviewService().clearSightings();
        allSpeciesListView.setItems(FXCollections.observableArrayList(sm.getReviewService().getSpeciesNames()));
        displayCurrentSightings("", true);
    }


    @FXML
    public void onNewSpeciesButtonClick() {
        String newSpeciesName = searchSpeciesTextField.getText().strip();
        if (sm.getSightingService().speciesIsNew(newSpeciesName)){
            if (newSpeciesName.isBlank() || !sm.getSightingService().validSpecies(newSpeciesName)) {
                sightingInputErrorsLabel.setText("Please enter a valid and full scientific species name to add.");
            } else {
                sightingInputErrorsLabel.setText("");
                String newSpeciesVernName = sm.getSightingService().getNewSpecies().getVernacularName();
                allSpeciesListView.getItems().add(newSpeciesVernName);
            }
        } else {
            sightingInputErrorsLabel.setText("Species already exists.");
        }
    }


    @FXML
    public void onSearchSpeciesButtonClick() {
        String searchQuery = searchSpeciesTextField.getText();
        if (!searchQuery.isEmpty()) {
            ArrayList<String> newResults = new ArrayList<>();
            for (String s : sm.getReviewService().getSpeciesNames()) {
                if (s.toLowerCase().contains(searchQuery.toLowerCase())) {
                    System.out.println("adding to results: " + s);
                    newResults.add(s);
                }
            }
            allSpeciesListView.setItems(FXCollections.observableArrayList(newResults));
        } else {
            allSpeciesListView.setItems(FXCollections.observableArrayList(sm.getReviewService().getSpeciesNames()));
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
                        javaScriptConnector.call("initMap", sm.getTrackService().getCurrentTrack().getLatitude(), sm.getTrackService().getCurrentTrack().getLongitude());
                    }
                }
        );
    }

}


