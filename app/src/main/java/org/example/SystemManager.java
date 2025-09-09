package org.example;
import org.example.gui.ScreenNavigator;
import org.example.models.User;
import org.example.services.ValidationService;
import java.util.HashMap;
import java.util.Map;
import org.example.models.Track;


public class SystemManager {
    private static ScreenNavigator navigator;
    private static SystemManager managerInstance;
    private ValidationService validationService;
    Map<String, String> usersMap;

    private static Track selectedTrack;
    private User user;

    public SystemManager(ScreenNavigator navigator) {
        this.navigator = navigator;
        managerInstance = this;
        this.validationService = new ValidationService(this);
        usersMap = new HashMap<>();
        navigator.launchLandingPage();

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

    public User getUser() { return user; }

    public void setUser(User user) { this.user = user; }

    public Map<String, String> getUsersMap() { return usersMap; }
}
