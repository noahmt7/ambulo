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

    public void init(Stage stage) {
        System.out.println("Initializing AllTracksController");

        allTracks = new ArrayList<>();
        allTracks.addAll(List.of(track1, track2, track3, track4));
        navigationButtons();

    }

    @Override
    public void onDisplay() {
        allTracksVBox.getChildren().clear();
        System.out.println("Displaying AllTracksController");
        displayTracks(allTracks);
        allTracksVBox.setVisible(true);
    }

    private void displayTracks(List<Track> tracks) {
        for (Track track : tracks) {
            // create a new container
            VBox newTrack = createTrack(track);
            allTracksVBox.getChildren().add(newTrack);
            VBox.setVgrow(allTracksVBox, Priority.ALWAYS);
        }

    }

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
        allTracksContainerImage.setStyle("-fx-background-image: url(" + track.getImageURL() +");");

        allTracksContainerText.getStyleClass().add("all-tracks-container__text");

        // assign children
        allTracksContainerText.getChildren().addAll(trackNameLabel, trackRatingLabel, trackWildlifeLabel, trackLengthLabel);
        // set HGrow property
        HBox.setHgrow(allTracksContainerText, Priority.ALWAYS);
        allTracksContainer.getChildren().addAll(allTracksContainerImage, allTracksContainerText);
        allTracksContainerContainer.getChildren().add(allTracksContainer);
        return allTracksContainerContainer;
    }

    private void onTrackClicked(Track track) {
        SystemManager.setSelectedTrack(track);
        SystemManager.getNavigator().launchTrackPage();
    }

    @FXML
    public void navigationButtons() {
        homeButton.setOnAction(e -> {onHomeClick();});
        viewTracksButton.setOnAction(e -> {onViewTracksClick();});
        signUpInButton.setOnAction(e -> {onSignupLoginClick();});
    }

    @FXML
    public void onHomeClick() {
        SystemManager.getNavigator().launchLandingPage();
    }
    @FXML
    public void onViewTracksClick() {
        SystemManager.getNavigator().launchAllTracksPage();
    }

    @FXML
    public void onSignupLoginClick() {
        SystemManager.getNavigator().launchSignupLoginPage();
    }



}
