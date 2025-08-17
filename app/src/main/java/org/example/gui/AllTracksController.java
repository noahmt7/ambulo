package org.example.gui;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import org.example.SystemManager;
import org.example.models.Track;

import java.util.ArrayList;
import java.util.List;

public class AllTracksController extends ScreenControl {

    public String getFxml() {
        return "/FXML/all_track_view.fxml";
    }

    // FXML Variables
    @FXML
    private VBox allTracksVBox;
    @FXML
    private Button homeButton, viewTracksButton, signUpInButton;

    // other variables
    private List<Track> allTracks;
    private Track track1 = new Track("Routeburn", 2.5, "Kea, Blue Penguin, Worm", "Easy", "Nice walk located in the South Island of New Zealand with great alpine scenery", "2:00", "Images/routeburn.jpg", "https://maps.app.goo.gl/96VcBkXB3cKk7vzq8");
    private Track track2 = new Track("Powell Holdsworth", 4.2, "Kiwi, Tuatara, Gecko", "Medium",  "Great hike located in Taraua Forest Park with amazing views over the Taraua Range","1:30", "Images/powell-holdsworth.jpg", "https://maps.app.goo.gl/pNQiJnaZjYExdWnK6");
    private Track track3 = new Track("Tongariro Circuit", 5.0, "Mosquito, Takahe, Sheep", "Advanced",  "Amazing loop in Tongariro National Park with wonderful volcano views","9:00", "Images/tongarirocircuit.jpg", "https://maps.app.goo.gl/AcQbSgi88GPc8sMAA");
    private Track track4 = new Track("Traverse Sabine", 3.7, "Duck, Seal, Weka", "easy",  "Great walk through Nelson Lakes with breathtaking views","2:00", "Images/traverse-sabine.jpg", "https://maps.app.goo.gl/ugbPNo9ezcr6HUvG6");

    /**
     * Initialising the All Tracks page; creating a list of tracks to be displayed to the user and defining the events
     * for the buttons on this page.
     **/
    public void init(Stage stage) {
        System.out.println("Initializing AllTracksController");

        allTracks = new ArrayList<>();
        allTracks.addAll(List.of(track1, track2, track3, track4));
        navigationButtons();

    }

    //TODO: Write JavaDoc for this method. I'm sorry but I could not understand its functionality (Archie)
    @Override
    public void onDisplay() {
        allTracksVBox.getChildren().clear();
        System.out.println("Displaying AllTracksController");
        displayTracks(allTracks);
        allTracksVBox.setVisible(true);
    }

    /**
     * Iterates through every track in the view and creates a Vbox which contains the trails details. Created Vboxes
     * are set to grow to create a responsive UI
     * @param tracks is a list of hardcoded track types which contains the information we want to display per track
     **/
    private void displayTracks(List<Track> tracks) {
        for (Track track : tracks) {
            // create a new container
            VBox newTrack = createTrack(track);
            allTracksVBox.getChildren().add(newTrack);
            VBox.setVgrow(allTracksVBox, Priority.ALWAYS);
        }

    }

    /**
     * This method is responsible for building the individual track views. Because there can be any number of tracks
     * displayed on the page depending on the users search criteria, this method was needed rather than hard-coding structure
     * into SceneBuilder through the FXML file itself. This method also handles the use of custom stylesheets for use
     * @param track This method only creates a Vbox for a single track and as such this track object is passed in
     * @return Vbox with the correct FXML hierarchy, components and stylesheets attached
     **/
    private VBox createTrack(Track track) {
        // create the containers
        VBox allTracksContainerContainer = new VBox();
        HBox allTracksContainer = new HBox();
        // set on mouse click
        allTracksContainer.setOnMouseClicked(event -> {onTrackClicked(track);});
        HBox allTracksContainerImage = new HBox();
        VBox allTracksContainerText = new VBox();

        // create the labels based on track information
        Label trackNameLabel = new Label(track.getTrackName());
        trackNameLabel.setStyle("-fx-font-weight: bold");
        Label trackRatingLabel = new Label("Rating: " + track.getRating() + "\n");
        Label trackWildlifeLabel = new Label("Wildlife: " + track.getWildlife());
        Label trackLengthLabel = new Label("Length: " + track.getLength() + "Hours");

        // add the style classes
        allTracksContainerContainer.getStyleClass().add("all-tracks-container-container");
        allTracksContainer.getStyleClass().add("all-tracks-container");
        allTracksContainerImage.getStyleClass().add("all-tracks-container__image");
        allTracksContainerImage.setStyle("-fx-background-image: url('" + track.getImageURL() + "');");

        allTracksContainerText.getStyleClass().add("all-tracks-container__text");

        // assign children
        allTracksContainerText.getChildren().addAll(trackNameLabel, trackRatingLabel, trackWildlifeLabel, trackLengthLabel);
        // set HGrow property
        HBox.setHgrow(allTracksContainerText, Priority.ALWAYS);
        allTracksContainer.getChildren().addAll(allTracksContainerImage, allTracksContainerText);
        allTracksContainerContainer.getChildren().add(allTracksContainer);
        return allTracksContainerContainer;
    }

    /**
     * This method handles the case where the user selects a track for more information. This re-directs them to our
     * individual track page.
     * @param track Used to set the SystemManager selected track variable which keeps tabs on which track the user is looking
     *              at
     **/
    private void onTrackClicked(Track track) {
        SystemManager.setSelectedTrack(track);
        SystemManager.getNavigator().launchTrackPage();
    }

    /**
     * Defining the button events for this page
     **/
    @FXML
    public void navigationButtons() {
        homeButton.setOnAction(e -> {onHomeClick();});
        viewTracksButton.setOnAction(e -> {onViewTracksClick();});
        signUpInButton.setOnAction(e -> {onSignupLoginClick();});
    }

    /**
     * This method triggers when the user selects the home button from the nav bar. This re-directs them to our home
     * page.
     **/
    @FXML
    public void onHomeClick() {
        SystemManager.getNavigator().launchLandingPage();
    }

    //TODO: Do we need this method if the user is already on the AllTracks page?
    @FXML
    public void onViewTracksClick() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    /**
     * This method triggers when the user selects the Signup/Login button from the nav bar. This re-directs them to our
     * signup/login page.
     **/
    @FXML
    public void onSignupLoginClick() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }



}
