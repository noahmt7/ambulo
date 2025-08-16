package org.example.gui;

import javafx.stage.Stage;

/**
 * This class is used for defining the shared structure of all controller classes in our application
 **/
public abstract class ScreenControl {

    /**
     * This method is used in controllers for defining the filepath to their respective FXML file
     * @return A string with the file path of the FXML file
     **/
    public abstract String getFxml();

    /**
     * A initialisation method which is called when loading a new FXML controller in the screenNavigator class
     **/
    public abstract void init(Stage stage);

    //TODO: Write JavaDoc here once I understand its use
    public abstract void onDisplay();
}
