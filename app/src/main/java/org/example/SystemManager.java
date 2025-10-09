package org.example;

import org.example.gui.ScreenNavigator;
import org.example.models.Track;
import org.example.models.User;
import org.example.services.*;
import org.example.services.LandingService;
import org.example.services.ProfileService;
import org.example.services.ReviewService;
import org.example.services.TrackService;


public class SystemManager {
    private static ScreenNavigator navigator;
    private static SystemManager managerInstance;

    private final ReviewService reviewService;
    private final TrackService trackService;
    private final ProfileService profileService;
    private final LandingService landingService;
    private final LoginService loginService;
    private final SignupService signupService;
    private final SightingService sightingService;
    private final ModerationService moderationService;

    private static Boolean signedIn;

    private static Track selectedTrack;
    private User user;

    /**
     * Constructor of SystemManager to be used for testing
     */
    public SystemManager() {
        managerInstance = this;
        this.reviewService = new ReviewService();
        this.trackService = new TrackService();
        this.profileService = new ProfileService();
        this.loginService = new LoginService();
        this.signupService = new SignupService();
        this.landingService = new LandingService();
        this.moderationService = new ModerationService();
        this.sightingService = new SightingService();
        signedIn = false;
    }

    public SystemManager(ScreenNavigator navigator) {
        this.navigator = navigator;
        managerInstance = this;
        this.reviewService = new ReviewService();
        this.trackService = new TrackService();
        this.profileService = new ProfileService();
        this.landingService = new LandingService();
        this.loginService = new LoginService();
        this.signupService = new SignupService();
        this.moderationService = new ModerationService();
        this.sightingService = new SightingService();
        signedIn = false;
        navigator.launchLandingPage();
    }

    public static SystemManager getInstance() {
        return managerInstance;
    }

    public static ScreenNavigator getNavigator() {
        return navigator;
    }

//    public static Track getSelectedTrack() { return selectedTrack; }
//
//    public static void setSelectedTrack(Track newSelectedTrack) { selectedTrack = newSelectedTrack; }

    public ReviewService getReviewService() {return this.reviewService;}
    public TrackService getTrackService() {return this.trackService;}
    public ProfileService getProfileService() {return this.profileService;}
    public LandingService getLandingService() {return this.landingService;}
    public LoginService getLoginService() {return this.loginService;}
    public SignupService getSignupService() {return this.signupService;}
    public ModerationService getModerationService() {return this.moderationService;}
    public SightingService getSightingService() {return this.sightingService;}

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
