package org.example;
import javafx.scene.layout.BorderPane;
import org.example.gui.ScreenNavigator;
import org.example.models.Track;
import org.example.models.User;
import org.example.services.*;

import java.util.HashMap;
import java.util.Map;


public class SystemManager {
    private static ScreenNavigator navigator;
    private static SystemManager managerInstance;
    private final ReviewService reviewService;
    private final TrackService trackService;
    private final ProfileService profileService;
    private final LoginService loginService;
    private final SignupService signupService;
    private static Boolean signedIn;

    private static Track selectedTrack;
    private User user;

    /**
     * Constructor of SystemManager to be used for testing
     */
    public SystemManager() {
        managerInstance = this;
        this.reviewService = new ReviewService(this);
        this.trackService = new TrackService(this);
        this.profileService = new ProfileService(this);
        this.loginService = new LoginService(this);
        this.signupService = new SignupService(this);
        signedIn = false;
    }

    public SystemManager(ScreenNavigator navigator) {
        this.navigator = navigator;
        managerInstance = this;
        this.reviewService = new ReviewService(this);
        this.trackService = new TrackService(this);
        this.profileService = new ProfileService(this);
        this.loginService = new LoginService(this);
        this.signupService = new SignupService(this);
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

    public ReviewService getReviewService() {return this.reviewService;}
    public TrackService getTrackService() {return this.trackService;}
    public ProfileService getProfileService() {return this.profileService;}
    public LoginService getLoginService() {return this.loginService;}
    public SignupService getSignupService() {return this.signupService;}

    /**
     * Method that returns the current user
     * @return User - the current logged-in user
     */
    public User getUser() {
        return user;
    }

    /**
     * Method that sets the current stored user to be a user
     * @param user - the new current user
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * A method that returns whether the end user is logged in or not
     * @return Boolean of whether the user is logged in
     */
    public static Boolean getSignedIn() {
        return signedIn;
    }

    /**
     * Method that updates whether the end user is logged in
     * @param value Boolean value of whether the end user is logged in
     */
    public static void updateSignedIn(Boolean value) {
        signedIn = value;
    }

}
