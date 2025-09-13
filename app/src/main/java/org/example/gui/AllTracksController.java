package org.example.gui;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import org.example.SystemManager;
import org.example.models.Review;
import org.example.models.Track;
import org.example.models.Track1;
import org.example.services.TrackService;

import java.util.ArrayList;
import java.util.List;

public class AllTracksController extends ScreenControl {

    public String getFxml() {
        return "/FXML/all_track_view.fxml";
    }

    // FXML Variables
    @FXML
    private VBox trackPreviewsVBox;

    private TrackService trackService;

    List<Track1> tracksList = new ArrayList<>();

    // other variables
    // TODO: DELETE ME !!!
    private List<Track> allTracks;
    private Track track1 = new Track("Routeburn", 2.5, "Kea, Blue Penguin, Worm", "Easy", "Nice walk located in the South Island of New Zealand with great alpine scenery", "2:00", "Images/routeburn.jpg", "https://maps.app.goo.gl/96VcBkXB3cKk7vzq8");
    private Track track2 = new Track("Powell Holdsworth", 4.2, "Kiwi, Tuatara, Gecko", "Medium",  "Great hike located in Taraua Forest Park with amazing views over the Taraua Range","1:30", "Images/powell-holdsworth.jpg", "https://maps.app.goo.gl/pNQiJnaZjYExdWnK6");
    private Track track3 = new Track("Tongariro Circuit", 5.0, "Mosquito, Takahe, Sheep", "Advanced",  "Amazing loop in Tongariro National Park with wonderful volcano views","9:00", "Images/tongarirocircuit.jpg", "https://maps.app.goo.gl/AcQbSgi88GPc8sMAA");
    private Track track4 = new Track("Traverse Sabine", 3.7, "Duck, Seal, Weka", "easy",  "Great walk through Nelson Lakes with breathtaking views","2:00", "Images/traverse-sabine.jpg", "https://maps.app.goo.gl/ugbPNo9ezcr6HUvG6");


    // TODO: Match this Javadoc to what the init will make once the database is connected
    /**
     * Initialising the All Tracks page; creating a list of tracks to be displayed to the user and defining the events
     * for the buttons on this page.
     **/
    public void init(Stage stage) {
        System.out.println("Initializing AllTracksController");

        trackService = new TrackService(SystemManager.getInstance());
        tracksList = trackService.getTracks();

        allTracks = new ArrayList<>();
        allTracks.addAll(List.of(track1, track2, track3, track4));
    }

    /**
     * AllTracksController onDisplay Method
     * This method is called when the All Tracks Page is opened
     * Prevents NullPointerException errors caused by code being in init
     */
    @Override
    public void onDisplay() {
        trackPreviewsVBox.getChildren().clear();
        System.out.println("Displaying AllTracksController");
        displayTracks(allTracks);
        trackPreviewsVBox.setVisible(true);
    }

    /**
     * Iterates through every track in the view and creates a Vbox which contains the trails details. Created Vboxes
     * are set to grow to create a responsive UI
     * @param tracks is a list of hardcoded track types which contains the information we want to display per track
     **/
    private void displayTracks(List<Track> tracks) {
        for (Track track : tracks) {
            // create a new container
            VBox newTrack = createTrackPreview(track);
            trackPreviewsVBox.getChildren().add(newTrack);
            VBox.setVgrow(trackPreviewsVBox, Priority.ALWAYS);
        }
    }

    /**
     * This method is responsible for building the individual track views. Because there can be any number of tracks
     * displayed on the page depending on the users search criteria, this method was needed rather than hard-coding structure
     * into SceneBuilder through the FXML file itself. This method also handles the use of custom stylesheets
     * @param track This method only creates a Vbox for a single track and as such this track object is passed in
     * @return Vbox with the correct FXML hierarchy, components and stylesheets attached
     **/
    private VBox createTrackPreview(Track track) {
        // create the image of the track preview
        HBox trackPreviewImage = createTrackPreviewImage(track);
        // create the labels based on track information
        VBox trackPreviewText = createTrackPreviewText(track);
        // Create the track preview content
        HBox trackPreviewContent = createTrackPreviewContent(trackPreviewImage, trackPreviewText, track);
        // Create and set the children of the track preview object
        VBox trackPreview = new VBox();
        trackPreview.getStyleClass().add("track-preview");
        trackPreview.getChildren().add(trackPreviewContent);

        return trackPreview;
    }

    /**
     * Helper Function for {@link #createTrackPreview(Track)}
     * Creates an HBOx. Adds the given track preview image and text containers as children,
     * sets on click property
     * @param trackPreviewImage the image of this track preview
     * @param trackPreviewText the container which holds all information for this track review
     * @param track the Track we are creating a track preview of
     * @return an HBox with the associated track's image, text and on mouse click method
     */
    private HBox createTrackPreviewContent(HBox trackPreviewImage, VBox trackPreviewText, Track track) {
        HBox trackPreviewContent = new HBox();
        trackPreviewContent.setOnMouseClicked(event -> {
            onTrackPreviewClicked(track);});
        trackPreviewContent.getStyleClass().add("track-preview__content");
        trackPreviewContent.getChildren().addAll(trackPreviewImage, trackPreviewText);
        return trackPreviewContent;
    }

    /**
     * Helper Function for {@link #createTrackPreview(Track)}
     * Creates a HBox with the image associated with the given Track object
     * @param track the Track we are creating a track preview of
     * @return an HBox with a background image associated with the given Track
     */
    private HBox createTrackPreviewImage(Track track) {
        HBox allTracksContainerImage = new HBox();
        allTracksContainerImage.getStyleClass().add("track-preview__content__image");
        allTracksContainerImage.setStyle("-fx-background-image: url('" + track.getImageURL() + "');");
        return allTracksContainerImage;
    }

    /**
     * Helper Function for {@link #createTrackPreview(Track)}
     * Creates labels describing the associated Track object, placing them inside a parent VBOX
     * @param track the Track we are creating a track preview of
     * @return a VBOX with labels describing the given Track object
     */
    private VBox createTrackPreviewText(Track track) {
        // create the parent vbox  for the track labels to go in
        VBox trackPreviewText = new VBox();
        trackPreviewText.getStyleClass().add("track-preview__content__text");
        // get the track information from the given Track object
        Label trackNameLabel = new Label(track.getTrackName());
        trackNameLabel.setStyle("-fx-font-weight: bold");
        Label trackRatingLabel = new Label("Rating: " + track.getRating() + "\n");
        Label trackWildlifeLabel = new Label("Wildlife: " + track.getWildlife());
        Label trackLengthLabel = new Label("Length: " + track.getLength() + "Hours");
        // set HGrow property
        HBox.setHgrow(trackPreviewText, Priority.ALWAYS);
        // assign children
        trackPreviewText.getChildren().addAll(trackNameLabel, trackRatingLabel, trackWildlifeLabel, trackLengthLabel);
        return trackPreviewText;
    }

    /**
     * This method handles the case where the user selects a track for more information. This re-directs them to our
     * individual track page.
     * @param track Used to set the SystemManager selected track variable which keeps tabs on which track the user is looking at
     **/
    private void onTrackPreviewClicked(Track track) {
        SystemManager.setSelectedTrack(track);
        SystemManager.getNavigator().launchTrackPage();
    }


    private void displayTracks(List<Track1> tracks, VBox tracksVBox) {
        List<String> trackCardColors = new ArrayList<>(List.of("#FEC133", "#FA8148", "#B5DE70"));
        int colorIndex = 0;
        for (Track1 track : tracks) {
            VBox newReview = createTrackCard(track, trackCardColors.get(colorIndex));
            tracksVBox.getChildren().add(newReview);
            colorIndex = (colorIndex + 1) % trackCardColors.size();
        }
    }

    /**
     * Creates a single review card by calling helper methods
     * @param track the Review the new Review card is of
     * @param color the background color of the text component
     * @return the created Review Card object
     */
    protected VBox createTrackCard(Track1 track, String color) {
        VBox trackCard = new VBox();
        trackCard.getStyleClass().add("track-card");
        HBox trackCardImage = createTrackCardImage(track);
        VBox trackCardTextpane = createTrackCardTextpane(track);
        HBox trackCardContent = createTrackCardContent(track, color);
        trackCardContent.getChildren().addAll(trackCardImage, trackCardTextpane);
        trackCard.getChildren().add(trackCardContent);
        return trackCard;
    }

    /**
     * Helper function of {@link #createTrackCard(Track1, String)}
     * Creates the Hbox that stores all the Content of the Review card
     * @param track the Review the new Review card is of
     * @param color the background color of the content HBox
     * @return an HBox which will contain all the content of the Review Card
     */
    protected HBox createTrackCardContent(Track1 track, String color) {
        HBox trackCardContent = new HBox();
        trackCardContent.getStyleClass().add("track-card__content");
        trackCardContent.setStyle("-fx-background-color: " + color + ";");
        HBox.setHgrow(trackCardContent, Priority.ALWAYS);
        return trackCardContent;
    }

    /**
     * Helper function of {@link #createTrackCard(Track1, String)}
     * Creates the image of the Track Card
     * @param track the Track the new Track card is of
     * @return an HBox with the correct background imag
     */
    protected HBox createTrackCardImage(Track1 track) {
        HBox trackCardImage = new HBox();
        trackCardImage.getStyleClass().add("track-card__content__image");
        trackCardImage.setStyle("-fx-background-image: url('" + track.getImageURL() + "');");
        return trackCardImage;
    }

    /**
     * Helper function of {@link #createTrackCard(Track1, String)}
     * Creates the Track Card "textpane" a VBox which stores the text components of the track Card
     * @param track the Track the new Track card is of
     * @return a VBox with all the text content of the Track Card
     */
    protected VBox createTrackCardTextpane(Track1 track) {
        // main VBox
        VBox trackCardTextpane = new VBox();
        HBox.setHgrow(trackCardTextpane, Priority.ALWAYS);
        VBox.setVgrow(trackCardTextpane, Priority.ALWAYS);
        trackCardTextpane.getStyleClass().add("track-card__content__textpane");

        Label name = new Label(track.getName());
        Text description = new Text(track.getDescription());
        description.setWrappingWidth(500);
        Label difficulty = new Label(track.getDifficulty());
        Label duration = new Label(""+track.getDuration());

        // Vbox which holds the main Text
        VBox descriptionContainer = new VBox();
        VBox.setVgrow(descriptionContainer, Priority.ALWAYS);
        descriptionContainer.getStyleClass().add("track-card__content__textpane__text");
        descriptionContainer.getChildren().add(description);

        // Scroll Pane which stores the trackCardTextpaneTextContainer
        ScrollPane trackCardTextpaneScrollPane = createTrackCardTextScrollPane();
        trackCardTextpaneScrollPane.setContent(descriptionContainer);

        trackCardTextpane.getChildren().addAll(name, description, difficulty, duration);

        return trackCardTextpane;
    }

    /**
     * Helper function of {@link #createTrackCardTextpane(Track1)}
     * Creates a Scroll Pane where the Main Body of the Track Text is Stored
     * @return a ScrollPane to put the main track text in
     */
    protected ScrollPane createTrackCardTextScrollPane() {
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
