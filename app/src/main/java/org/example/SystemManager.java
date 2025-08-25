package org.example;

import io.github.cdimascio.dotenv.Dotenv;
import org.example.database.DatabaseConnection;
import org.example.gui.ScreenNavigator;
import org.example.services.ValidationService;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import org.example.models.Track;

import static java.nio.file.Files.exists;

public class SystemManager {
    private static DatabaseConnection databaseConnection;
    private static ScreenNavigator navigator;
    private static SystemManager managerInstance;
    private ValidationService validationService;
    Map<String, String> usersMap;

    private static Track selectedTrack;

    public SystemManager(ScreenNavigator navigator) {
        this.navigator = navigator;
        managerInstance = this;
        this.validationService = new ValidationService(this);
        usersMap = new HashMap<>();
        // TODO: CHANGE BACK TO LAUNCH LANDING PAGE. TESTING ONLY
        selectedTrack = new Track("Routeburn", 2.5, "Kea, Blue Penguin, Worm", "Easy", "Nice walk located in the South Island of New Zealand with great alpine scenery", "2:00", "Images/routeburn.jpg", "https://maps.app.goo.gl/96VcBkXB3cKk7vzq8");
        navigator.launchTrackPage();

        establishConnection();
    }


    /**
     * Loads Ambulo's Database Credentials from our project's .env file
     * Creates and stores a new instance of a {@link DatabaseConnection} object
     */
    private void establishConnection() {
        // checks weather the src/main/resources directory exists
        // sets the directory path to our .env file correctly
        // allowing the program to work by running it in the terminal or when packaged as a JAR
        // TODO: Confirm if this is the best way to do this
        File file = new File("./src/main/resources/");
        String path;
        if (file.exists()) {
            path = "./src/main/resources/";
        } else {
            path = "./";
        }
        // load Ambulo's database credentials
        Dotenv dotenv = Dotenv.configure().directory(path).load();
        String url = dotenv.get("DB_URL");
        String username = dotenv.get("DB_USERNAME");
        String password = dotenv.get("DB_PASSWORD");

        databaseConnection = new DatabaseConnection(url, username, password);
    }

    public static SystemManager getInstance() {
        return managerInstance;
    }

    public static ScreenNavigator getNavigator() {
        return navigator;
    }

    public static Track getSelectedTrack() { return selectedTrack; }

    public static void setSelectedTrack(Track newSelectedTrack) { selectedTrack = newSelectedTrack; }

    public ValidationService getValidationService() {
        return this.validationService;
    }

    public Map<String, String> getUsersMap() {
        return this.usersMap;
    }
}
