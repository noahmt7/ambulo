package org.example.gui;

import javafx.stage.Stage;

public class AllTracksController extends ScreenControl {

    public String getFxml() {
        return "/FXML/all_track_view.fxml";
    }

    public void init(Stage stage) {
        System.out.println("Initializing AllTracksController");
    }

}
