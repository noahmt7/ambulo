package org.example.gui;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.models.Track;
import javafx.scene.input.KeyCode;
import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class AllTracksController extends ScreenControl {

    public String getFxml() {
        return "/FXML/all_track_view.fxml";
    }

    // FXML Variables
    @FXML
    private VBox trackPreviewsVBox;
    @FXML
    private TextField searchBarAllTracks;
    @FXML
    private CheckMenuItem easyFilter, mediumFilter, hardFilter, expertFilter;
    @FXML
    private SplitMenuButton sortingMenu;
    @FXML
    private ComboBox<String> sortByComboBox;
    @FXML
    private ImageView arrowImage;
    @FXML
    private Button arrowButton;
    @FXML
    private RadioButton searchByKeywordRadioButton, searchBySpeciesRadioButton;

    private final SystemManager sm = SystemManager.getInstance();

    List<String> selectedFilters = new ArrayList<>();
    String currentSearch = " ";

    /**
     * Initialising the All Tracks page; creating a list of tracks to be displayed to the user and setting up the radio
     * buttons so that a user can search by track or by species
     **/
    public void init(Stage stage) {
        sm.getTrackService().getAllTracks();

        // create a toggle group and add search radio buttons
        ToggleGroup searchToggleGroup = new ToggleGroup();
        searchByKeywordRadioButton.setToggleGroup(searchToggleGroup);
        searchBySpeciesRadioButton.setToggleGroup(searchToggleGroup);
        // set keyword search as the default
        searchByKeywordRadioButton.setSelected(true);
    }

    /**
     * This method is called when the All Tracks Page is opened (Doing this prevents NullPointerException errors caused
     * by code being in init). It sets up onAction events for the buttons and other components and populates the page
     * with the tracks and sorting options. Finally, the call to searchTracks() is also handled here upon user clicking
     * the enter button
     */
    @Override
    public void onDisplay() {
        sortByComboBox.setItems(FXCollections.observableArrayList("Default", "Duration"));
        sortByComboBox.setOnAction(e -> {
            String selected = sortByComboBox.getSelectionModel().getSelectedItem();
            sortingTracks(selected);
        });
        trackPreviewsVBox.getChildren().clear();
        VBox.setVgrow(trackPreviewsVBox, Priority.ALWAYS);
        displayTracks(trackPreviewsVBox);
        searchBarAllTracks.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                currentSearch = searchBarAllTracks.getText().strip();
                searchTracks(searchBarAllTracks.getText().strip());
            }
        });
        arrowButton.setOnAction((e) -> sortingTracks("Arrow"));
        easyFilter.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> updateFilters());
        mediumFilter.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> updateFilters());
        hardFilter.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> updateFilters());
        expertFilter.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> updateFilters());
    }

    /**
     * This method updates which filters are being applied to tracks in each search. When the user selects the
     * difficulty "Easy", the method also adds tracks described as "Easiest".
     */
    private void updateFilters() {
        for (MenuItem item : sortingMenu.getItems()) {
            CheckMenuItem checkItem = (CheckMenuItem) item;
            if (checkItem.isSelected()) {
                if (!selectedFilters.contains(checkItem.getText())) {
                    selectedFilters.add(checkItem.getText());
                    if (Objects.equals(checkItem.getText(), "Easy")) {
                        selectedFilters.add("Easiest");
                    }
                }
            } else {
                if (selectedFilters.contains(checkItem.getText())) {
                    selectedFilters.remove(checkItem.getText());
                    if (Objects.equals(checkItem.getText(), "Easy")) {
                        selectedFilters.remove("Easiest");
                    }
                }
            }
        }
        searchTracks(currentSearch);
    }

    /**
     * This method searches calls to the database for tracks containing what the user is searching for (this can be
     * either keyword or species depending on the users selection). Then using these returned tracks, it displays the
     * tracks in the search page.
     *
     * @param searchRequest The string containing the search input which the user has made
     */
    private void searchTracks(String searchRequest) {
       if (searchByKeywordRadioButton.isSelected()) {
           sm.getTrackService().getTracksWithName(searchRequest, selectedFilters);
       } else if (searchBySpeciesRadioButton.isSelected()) {
           sm.getTrackService().getTracksWithSpecies(searchRequest, selectedFilters);
       }

        trackPreviewsVBox.getChildren().clear();
        displayTracks(trackPreviewsVBox);
        String selected = sortByComboBox.getSelectionModel().getSelectedItem();
        sortingTracks(selected);
    }

    /**
     * This method handles the case where the user selects a track for more information. This re-directs them to our
     * individual track page. Note that the SystemManager class keeps track of the selected track for later navigation
     *
     * @param track Used to set the SystemManager selected track variable which keeps tabs on which track the user is looking at
     **/
    private void onTrackPreviewClicked(Track track) {
        sm.getTrackService().setCurrentTrack(track);
        SystemManager.getNavigator().launchTrackPage();
    }

    /**
     * This method is for how the user chooses to sort the displayed tracks. If the user selects duration, the method
     * sorts the current tracks shown by duration. If the user chooses featured, the tracks are shown in the original order
     * that comes from the database. The user can also change between ascending and descending by clicking the arrow button
     * (which reverses the tracks list).
     * @param selected the selected sorting method by the user
     */
    private void sortingTracks(String selected) {
        if (selected != null) {
            switch (selected) {
                case "Duration" -> {
                    sm.getTrackService().getReturnedTracks().sort(Comparator.comparing(Track::getDuration));
                    trackPreviewsVBox.getChildren().clear();
                    if (arrowImage.getRotate() != 90) {
                        sm.getTrackService().getReturnedTracks().reversed();
                        displayTracks(trackPreviewsVBox);
                    } else {
                        displayTracks(trackPreviewsVBox);
                    }
                }
                case "Default" -> {
                    trackPreviewsVBox.getChildren().clear();
                    displayTracks(trackPreviewsVBox);
                }
                case "Arrow" -> {
                    arrowImage.setRotate(arrowImage.getRotate() + 180);
                    ArrayList<Track> reversedTracks = new ArrayList<>(sm.getTrackService().getReturnedTracks().reversed());
                    sm.getTrackService().setReturnedTracks(reversedTracks);
                    trackPreviewsVBox.getChildren().clear();
                    displayTracks(trackPreviewsVBox);
                }
            }
        }
    }

    /**
     * Make the cards for each of the Tracks, alternating through the given colours for the background. If no tracks
     * are to be displayed, a label is shown to the user indicating no tracks were found. Finally, the max results of 25
     * tracks is also set here so that the user is not met with a never ending list of results
     * @param tracksVBox VBox to display track information
     */
    private void displayTracks(VBox tracksVBox) {
        tracksVBox.getChildren().clear();
        if (sm.getTrackService().getReturnedTracks().size() == 0) {
            Label noTracksLabel = new Label("No Tracks Found.");
            noTracksLabel.setStyle("-fx-font-size: 50");
            tracksVBox.setAlignment(Pos.CENTER);

            tracksVBox.getChildren().setAll(noTracksLabel);
        }
        List<String> trackCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        int maxResults = Math.min(sm.getTrackService().getReturnedTracks().size(), 25);

        for (int i = 0; i < maxResults; i++) {
            Track track = sm.getTrackService().getReturnedTracks().get(i);
            VBox newTrack = createTrackCard(track, trackCardColors.get(colorIndex));
            tracksVBox.getChildren().add(newTrack);
            colorIndex = (colorIndex + 1) % trackCardColors.size();
        }
    }

    /**
     * Creates a single review card by calling helper methods
     * @param track the Review the new Review card is of
     * @param color the background color of the text component
     * @return A VBox containing the created Review Card object
     */
    private VBox createTrackCard(Track track, String color) {
        VBox trackCard = new VBox();
        trackCard.getStyleClass().add("review-card");
        trackCard.setOnMouseClicked(event -> onTrackPreviewClicked(track));
        HBox trackCardImage = createTrackCardImage(track);
        VBox trackCardTextpane = createTrackCardTextpane(track);
        HBox trackCardContent = createTrackCardContent(track, color);
        trackCardContent.getChildren().addAll(trackCardImage, trackCardTextpane);
        trackCard.getChildren().add(trackCardContent);
        return trackCard;
    }

    /**
     * Helper function of {@link #createTrackCard(Track, String)}
     * . Creates the HBox that stores all the Content of the Review card
     * @param track the Review the new Review card is of
     * @param color the background color of the content HBox
     * @return an HBox which will contain all the content of the Review Card
     */
    private HBox createTrackCardContent(Track track, String color) {
        HBox trackCardContent = new HBox();
        trackCardContent.getStyleClass().add("review-card__content");
        trackCardContent.setStyle("-fx-background-color: " + color + ";");
        HBox.setHgrow(trackCardContent, Priority.ALWAYS);
        return trackCardContent;
    }

    /**
     * Helper function of {@link #createTrackCard(Track, String)}
     * Creates the image of the Track Card, pulling the image from the most liked review on that track and using the
     * correctImageRotation method to rotate the image so that it is displayed upright (the group ensures the image is
     * not rotated out of its parent HBox)
     *
     * @param track the Track the new Track card is of
     * @return an HBox with the correct background imag
     */
    private HBox createTrackCardImage(Track track) {
        HBox trackCardImage = new HBox();
        trackCardImage.getStyleClass().add("review-card__content__image");

        ImageView trackImageView = new ImageView();
        trackImageView.setPreserveRatio(true);

        Group imageGroup = new Group(trackImageView);
        trackCardImage.getChildren().add(imageGroup);

        String mostLikedImage = sm.getTrackService().getMostLikedReviewImage(track.getId());

        SupabaseBuckets.correctImageRotation(mostLikedImage, trackImageView, false);

        return trackCardImage;
    }

    /**
     * Helper function of {@link #createTrackCard(Track, String)}.
     * Creates the Track Card "textpane" a VBox which stores the text components of the track Card. If the user is
     * searching by species then the number of matches is also included in the resulting track cards
     * @param track the Track the new Track card is of
     * @return a VBox with all the text content of the Track Card
     */
    private VBox createTrackCardTextpane(Track track) {
        // main VBox
        VBox trackCardTextpane = new VBox();
        HBox.setHgrow(trackCardTextpane, Priority.ALWAYS);
        VBox.setVgrow(trackCardTextpane, Priority.ALWAYS);
        trackCardTextpane.getStyleClass().add("review-card__content__textpane");

        Text name = new Text(track.getName());
        name.setWrappingWidth(600);
        Text description = new Text(track.getDescription());
        description.setWrappingWidth(600);
        description.getStyleClass().add("track-description");
        Label difficulty = new Label("Uauatanga | Difficulty: " + track.getDifficulty());
        Label duration = new Label("Roanga | Duration: " + sm.getTrackService().getFormattedDuration(track));
        duration.setPadding(new Insets(0, 0, 10, 0));

        Label matches = new Label("");
        if (searchBySpeciesRadioButton.isSelected() && !(searchBarAllTracks.getText().isBlank())) {
            matches.setText("Matches: " + track.getMatches());
        }

        VBox scrollableContainer = new VBox();
        if (matches.getText().isBlank()) {
            scrollableContainer.getChildren().addAll(difficulty, duration, description);
        } else {
            scrollableContainer.getChildren().addAll(difficulty, duration, matches, description);
        }
        scrollableContainer.getStyleClass().add("review-card__content__textpane__text");

        ScrollPane contentScrollPane = createTrackCardTextScrollPane();
        contentScrollPane.setContent(scrollableContainer);
        contentScrollPane.setMaxHeight(250);

        trackCardTextpane.getChildren().addAll(name, contentScrollPane);

        return trackCardTextpane;
    }

    /**
     * Helper function of {@link #createTrackCardTextpane(Track)}
     * Creates a Scroll Pane where the Main Body of the Track Text is Stored
     * @return a ScrollPane to put the main track text in
     */
    private ScrollPane createTrackCardTextScrollPane() {
        ScrollPane trackCardTextpaneScrollPane = new ScrollPane();
        trackCardTextpaneScrollPane.setFitToHeight(false);
        trackCardTextpaneScrollPane.setFitToWidth(true);
        trackCardTextpaneScrollPane.setPannable(true);
        // disable the sidebars
        trackCardTextpaneScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        trackCardTextpaneScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return trackCardTextpaneScrollPane;
    }

}
