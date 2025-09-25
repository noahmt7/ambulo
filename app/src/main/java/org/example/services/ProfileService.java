package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Review;

import java.util.ArrayList;

/**
 * This class is the service for profile related logic
 */
public class ProfileService {

    private final SystemManager sm;
    private ArrayList<Review> userReviews;

    /**
     * Constructor creates new ReviewService with the given SystemManager
     * @param systemManager is used by this service
     */
    public ProfileService(SystemManager systemManager) {
        this.sm = SystemManager.getInstance();
    }

    /**
     * Method to retrieve all reviews made by a user stored in the database
     * @return Arraylist of all users reviews
     */
    public void storeUserReviews() {
        String sessionUsersId = sm.getUser().getId();

        String result = SupabaseAuthHelper.javaGetUserReviews(sessionUsersId);

        this.userReviews = sm.getReviewService().parseReviewsFromJson(result);
    }

    public ArrayList<Review> getUserReviews() {
//        System.out.println(userReviews);
        return this.userReviews;
    }

    /**
     * Method to retrieve the current users' username
     * @return String of the username
     */
    public String getUserName() {
        return sm.getUser().getUsername();
    }
}
