package org.example;
import javafx.scene.layout.BorderPane;
import org.example.gui.ScreenNavigator;
import org.example.models.Track;
import org.example.models.User;
import org.example.services.ProfileService;
import org.example.services.ReviewService;
import org.example.services.TrackService;
import org.example.services.ValidationService;
import java.util.HashMap;
import java.util.Map;


public class SystemManager {
    private static ScreenNavigator navigator;
    private static SystemManager managerInstance;
    private final ValidationService validationService;
    private final ReviewService reviewService;
    private final TrackService trackService;
    private final ProfileService profileService;
    Map<String, String> usersMap;
    private static Boolean signedIn;

    private static Track selectedTrack;
    private User user;

    /**
     * Constructor of SystemManager to be used for testing
     */
    public SystemManager() {
        managerInstance = this;
        this.validationService = new ValidationService(this);
        this.reviewService = new ReviewService(this);
        this.trackService = new TrackService(this);
        this.profileService = new ProfileService(this);
        usersMap = new HashMap<>(); //TODO: delete this
        signedIn = false;
    }

    public SystemManager(ScreenNavigator navigator) {
        this.navigator = navigator;
        managerInstance = this;
        this.validationService = new ValidationService(this);
        this.reviewService = new ReviewService(this);
        this.trackService = new TrackService(this);
        this.profileService = new ProfileService(this);
        usersMap = new HashMap<>();
        signedIn = false;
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
    public ReviewService getReviewService() {return this.reviewService;}
    public TrackService getTrackService() {return this.trackService;}
    public ProfileService getProfileService() {return this.profileService;}

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        System.out.println("USERRRR" + user);
        this.user = user;
    }

    public Map<String, String> getUsersMap() { return usersMap; }

    public static Boolean getSignedIn() {
        return signedIn;
    }

    public static void updateSignedIn(Boolean value) {
        signedIn = value;
    }
}
