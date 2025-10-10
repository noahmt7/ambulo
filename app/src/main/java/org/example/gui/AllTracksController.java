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
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.database.SupabaseBuckets;
import org.example.models.Track;
import javafx.scene.input.KeyCode;
import javafx.scene.image.ImageView;

import java.util.*;

public class AllTracksController extends ScreenControl {

    public VBox trackPreviewsInnerVBox;
    public HBox trackPreviewsHBox;

    public String getFxml() {
        return "/FXML/all_track_view.fxml";
    }

    // FXML Variables
    @FXML
    private VBox trackPreviewsVBox;
    @FXML
    private HBox resultsHBox;
    @FXML
    private TextField searchBarAllTracks;
    @FXML
    private CheckMenuItem easyFilter, mediumFilter, hardFilter, expertFilter;
    @FXML
    private SplitMenuButton sortingMenu;
    @FXML
    private ComboBox<String> sortByComboBox;
    @FXML
    private ComboBox<Integer> numResultsComboBox;
    @FXML
    private ImageView arrowImage;
    @FXML
    private Button arrowButton;
    @FXML
    private RadioButton searchByKeywordRadioButton, searchBySpeciesRadioButton;
    @FXML
    private Pagination allTracksPagination;
    @FXML
    private ScrollPane allTracksScrollPane;
    @FXML
    private Label resultsLabel;
    @FXML
    private Region horizontalResultsInfoSpace;

    private final SystemManager sm = SystemManager.getInstance();

    List<String> selectedFilters = new ArrayList<>();
    String currentSearch = " ";

    private int currentTrackIndex;
    private int maxTrackIndex;
    private int numTracks;
    private int numTracksPerPage = 25;
//    private boolean paginationUpdating = false;
    private boolean settingPageCount = false;

    /**
     * Initialising the All Tracks page; creating a list of tracks to be displayed to the user and defining the events
     * for the buttons on this page.
     **/
    public void init(Stage stage) {
        System.out.println("Initializing AllTracksController");
        sm.getTrackService().getAllTracks();

        // create a toggle group and add search radio buttons
        ToggleGroup searchToggleGroup = new ToggleGroup();
        searchByKeywordRadioButton.setToggleGroup(searchToggleGroup);
        searchBySpeciesRadioButton.setToggleGroup(searchToggleGroup);
        // set keyword search as the default
        searchByKeywordRadioButton.setSelected(true);

        setPagination();
        displayTracks();
        setResultsInfo();
        System.out.println("1st: " + settingPageCount);
    }

    /**
     * AllTracksController onDisplay Method
     * This method is called when the All Tracks Page is opened
     * Prevents NullPointerException errors caused by code being in init
     */
    @Override
    public void onDisplay() {
        setSortBy();

        VBox.setVgrow(trackPreviewsVBox, Priority.ALWAYS);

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
     * This method searches calls to the database for tracks containing what the user is searching for. Then using these
     * returned tracks, it displays the tracks in the search page.
     * @param searchRequest The string containing the search input which the user has made
     */
    private void searchTracks(String searchRequest) {
       if (searchByKeywordRadioButton.isSelected()) {
           sm.getTrackService().getTracksWithName(searchRequest, selectedFilters);
       } else if (searchBySpeciesRadioButton.isSelected()) {
           sm.getTrackService().getTracksWithSpecies(searchRequest, selectedFilters);
       }


        String selected = sortByComboBox.getSelectionModel().getSelectedItem();
        sortingTracks(selected);
        refreshResultsUI();
    }

    /**
     * This method handles the case where the user selects a track for more information. This re-directs them to our
     * individual track page.
     * @param track Used to set the SystemManager selected track variable which keeps tabs on which track the user is looking at
     **/
    private void onTrackPreviewClicked(Track track) {
        sm.getTrackService().setCurrentTrack(track);
        SystemManager.getNavigator().launchTrackPage();
    }

    /**
     * This method is for how the user chooses to sort the displayed tracks. If the user selects duration, the method
     * sorts the current tracks shown by duration. If the user chooses name, the tracks are displayed alphabetically by name.
     * The user can also change between ascending and descending by clicking the arrow button
     * (which reverses the tracks list).
     * @param selected the selected sorting method by the user
     */
    private void sortingTracks(String selected) {
        if (selected != null) {
            ArrayList<Track> currentTracks = sm.getTrackService().getReturnedTracks();
            switch (selected) {
                case "Duration" -> {
                    currentTracks.sort(Comparator.comparing(Track::getDuration));
                    sm.getTrackService().setReturnedTracks(currentTracks);
                    if (arrowImage.getRotate() != 90) {
                        ArrayList<Track> before = sm.getTrackService().getReturnedTracks();
                        Collections.reverse(before);
                        sm.getTrackService().setReturnedTracks(before);
                    }
//                    trackPreviewsVBox.getChildren().clear();
//                    displayTracks();
                }
                case "Name" -> {
                    // sorts alphabetically by name
                    sm.getTrackService().getReturnedTracks().sort(Comparator.comparing(Track::getName));

                    if (arrowImage.getRotate() != 90) {
                        ArrayList<Track> before = sm.getTrackService().getReturnedTracks();
                        Collections.reverse(before);
                        sm.getTrackService().setReturnedTracks(before);
                    }
//                    trackPreviewsVBox.getChildren().clear();
//                    displayTracks();
                }
                case "Arrow" -> {
                    arrowImage.setRotate((arrowImage.getRotate() + 180) % 360);
                    sm.getTrackService().setReturnedTracks(sm.getTrackService().getReturnedTracks().reversed());
//                    trackPreviewsVBox.getChildren().clear();
//                    displayTracks();
                }
            }
        }
    }

    /**
     * Make the cards for each of the Tracks
     * Alternates through the given colours for the background
     */
    private void displayTracks() {
//        trackPreviewsVBox.getChildren().clear();
        if (sm.getTrackService().getReturnedTracks().size() == 0) {
            Label noTracksLabel = new Label("No Tracks Found.");
            noTracksLabel.setStyle("-fx-font-size: 50");
            trackPreviewsVBox.setAlignment(Pos.CENTER);

            trackPreviewsVBox.getChildren().setAll(noTracksLabel);
        }
        List<String> trackCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));

        populateTracks(trackCardColors);
    }

    private void populateTracks(List<String> trackCardColors) {
        int colorIndex = 0;
        currentTrackIndex = allTracksPagination.getCurrentPageIndex()*numTracksPerPage;
        maxTrackIndex = Math.min(currentTrackIndex+numTracksPerPage, sm.getTrackService().getReturnedTracks().size());

        for (int i = currentTrackIndex; i < maxTrackIndex; i++) {
            Track track = sm.getTrackService().getReturnedTracks().get(i);
            VBox newTrack = createTrackCard(track, trackCardColors.get(colorIndex));
            trackPreviewsInnerVBox.getChildren().add(newTrack);
            colorIndex = (colorIndex + 1) % trackCardColors.size();
        }
    }

    private void refreshResultsUI() {
        System.out.println("REFRESHING");

        clearTracks();
        System.out.println("tracks cleared");
        updatePageCount();
        System.out.println("page count updated");
        displayTracks();
        System.out.println("tracks displayed");
        updateNumResultsLabel();
        System.out.println("results label updated");

        System.out.println("REFRESH COMPLETE");

//        setPagination();
//        displayTracks();
//        setResultsInfo();

    }

    private void updateNumResultsLabel() {
        int currentPageIndex = allTracksPagination.getCurrentPageIndex() + 1;
        int maxPageIndex = allTracksPagination.getPageCount();
        resultsLabel.setText("Page " + currentPageIndex + "/" + maxPageIndex + ": Showing results " + (currentTrackIndex+1) + "-" + maxTrackIndex + "/" + numTracks);
    }

//    private void addResultsInfo() {
//        resultsHBox.getChildren().addAll(resultsLabel, horizontalResultsInfoSpace, numResultsComboBox);
//    }

    private void setResultsInfo() {
        this.horizontalResultsInfoSpace = new Region();
        HBox.setHgrow(horizontalResultsInfoSpace, Priority.ALWAYS);

        this.resultsLabel = new Label();
        updateNumResultsLabel();
        setNumResultsComboBox();

        this.resultsHBox.getChildren().addAll(resultsLabel, horizontalResultsInfoSpace, numResultsComboBox);
    }

//    private void addPagination() {
//        trackPreviewsInnerVBox.getChildren().add(allTracksPagination);
//    }

    private void clearTracks() {
        trackPreviewsInnerVBox.getChildren().clear();
    }

    private void updatePageCount() {
//        paginationUpdating = true;
        numTracks = sm.getTrackService().getReturnedTracks().size();
        int numPages = numTracks/numTracksPerPage;
        if (numTracks % numTracksPerPage != 0) {
            numPages += 1;
        }
        settingPageCount = true;
        allTracksPagination.setPageCount(numPages);
        settingPageCount = false;
    }

    /**
     * Creates a single review card by calling helper methods
     * @param track the Review the new Review card is of
     * @param color the background color of the text component
     * @return the created Review Card object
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
     * Creates the HBox that stores all the Content of the Review card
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
     * Creates the image of the Track Card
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
     * Helper function of {@link #createTrackCard(Track, String)}
     * Creates the Track Card "textpane" a VBox which stores the text components of the track Card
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

    private void setSortBy() {
        sortByComboBox.setItems(FXCollections.observableArrayList("Name", "Duration"));
        sortByComboBox.setValue(sortByComboBox.getItems().getFirst());
        sortByComboBox.setOnAction(e -> {
            String selected = sortByComboBox.getSelectionModel().getSelectedItem();
            sortingTracks(selected);
        });
    }

    private void setPagination() {
        this.allTracksPagination = new Pagination();
        System.out.println(settingPageCount);
        updatePageCount();
        System.out.println(settingPageCount);
        allTracksPagination.currentPageIndexProperty().addListener((obs, currentIndex, newIndex) -> {
            System.out.println("PAGINATION CLICKED");
            if (!settingPageCount) {
                refreshResultsUI();
            } else {
                settingPageCount = false;
            }

            System.out.println("PAGINATION UPDATED");
            allTracksScrollPane.setVvalue(allTracksScrollPane.getVmin());
        });
        trackPreviewsVBox.getChildren().add(allTracksPagination);
    }

    private void setNumResultsComboBox() {
        this.numResultsComboBox = new ComboBox<>();
        numResultsComboBox.setItems(FXCollections.observableArrayList(25, 50, 100));
        numResultsComboBox.setValue(numResultsComboBox.getItems().getFirst());
        numTracksPerPage = numResultsComboBox.getValue();
        numResultsComboBox.setOnAction(e -> {
            System.out.println("#################################");
            numTracksPerPage = numResultsComboBox.getValue();
            refreshResultsUI();
        });
    }
}
