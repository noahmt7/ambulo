package org.example.gui;
import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import org.example.models.Track;

import java.util.List;

public class AllTracksController extends ScreenControl {

    public String getFxml() {
        return "/FXML/all_track_view.fxml";
    }

    // FXML Variables
    @FXML
    private VBox allTracksVBox;

    public void init(Stage stage) {
        System.out.println("Initializing AllTracksController");
    }

    @Override
    public void onDisplay() {
        allTracksVBox.getChildren().clear();
        System.out.println("Displaying AllTracksController");
        displayTracks(3);
        allTracksVBox.setVisible(true);
    }

    private void displayTracks(int numTracks) {
        for (int i = 0; i < numTracks; i++) {
            // create a new container
            VBox newTrack = createTrack();
            allTracksVBox.getChildren().add(newTrack);
            VBox.setVgrow(allTracksVBox, Priority.ALWAYS);
        }

    }

    private VBox createTrack() {
        VBox allTracksContainerContainer = new VBox();
        HBox allTracksContainer = new HBox();
        HBox allTracksContainerImage = new HBox();
        VBox allTracksContainerText = new VBox();



        allTracksContainerContainer.getStyleClass().add("all-tracks-container-container");
        allTracksContainer.getStyleClass().add("all-tracks-container");
        allTracksContainerImage.getStyleClass().add("all-tracks-container__image");
        allTracksContainerText.getStyleClass().add("all-tracks-container__text");
        allTracksContainer.getChildren().addAll(allTracksContainerImage, allTracksContainerText);
        allTracksContainerContainer.getChildren().add(allTracksContainer);
        return allTracksContainerContainer;
    }

}
