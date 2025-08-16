package org.example;

import io.github.cdimascio.dotenv.Dotenv;
import org.example.database.DatabaseConnection;
import org.example.gui.ScreenNavigator;
import org.example.services.ValidationService;

import java.util.HashMap;
import java.util.Map;
import org.example.models.Track;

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
        navigator.launchLandingPage();

        establishConnection();
    }


    /**
     * Loads Ambulo's Database Credentials from our project's .env file
     * Creates and stores a new instance of a {@link DatabaseConnection} object
     */
    private void establishConnection() {
        Dotenv dotenv = Dotenv.load();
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
